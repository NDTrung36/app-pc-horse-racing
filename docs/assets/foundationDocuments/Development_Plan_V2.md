# Horse Racing Manager — Development Plan V2

**Status:** Official roadmap, supersedes all prior plans.
**Baseline branch:** `hotfix/base-crawler-contract` (frozen — see Working Rules §"Framework Modification").

---

## 1. Architecture Overview

```
JavaFX UI  →  Task Manager  →  Crawler Engine  →  Model/DTO  →  Retrofit  →  Spring Boot Backend  →  MySQL
```

Two independently evolvable halves:

- **Crawler side (desktop, Java 17 + JavaFX + Selenium):** discovers and extracts racing data.
- **Backend side (Spring Boot + MySQL):** owns persistence correctness, upsert semantics, and referential integrity.

The crawler never talks to MySQL directly — it only ever knows Retrofit interfaces. This means the backend can change its persistence strategy (add caching, change DB, add validation) without the crawler knowing or caring, and the crawler can be rate-limited, retried, or run on a different machine entirely without the backend knowing or caring. This boundary is the single most important thing to protect as the project grows.

## 2. Development Philosophy

- **Optimize for months of growth, not this sprint.** Every abstraction added should be justified by a *second* concrete use case, not a hypothetical one (YAGNI), but the *seams* for future abstraction should be visible even when not yet built.
- **The frozen contract is a foundation, not a constraint to work around.** New crawler modules are built *with* `Parser`/`Mapper`/`HtmlProvider`/`BaseCrawler`, never by bypassing them.
- **Fail loud on structural problems, fail soft on data problems.** A missing HTML table means the site changed and a human needs to know now. A malformed single row means skip it, log it, and keep going — don't let one bad horse abort a night's crawl.
- **Crawl order and persistence order are different concerns**, owned by different layers (see §7 Data Flow).

## 3. Project Layers

| Layer | Responsibility | Owns |
|---|---|---|
| UI (JavaFX) | Display, user input, progress/cancel controls | Nothing about *how* crawling happens |
| Task Manager | Threading, scheduling, cancellation, progress marshaling to FX thread | `ExecutorService`, `WebDriver` pool, `javafx.concurrent.Task` wrapping |
| Crawler Engine | Fetch → Parse → Map → Build, per entity type | `core`, per-domain crawler packages |
| Model | Internal business representation of a crawled entity | Immutable value objects |
| DTO / Retrofit | Wire contract with backend | Retrofit interfaces, request/response shapes |
| Backend (Controller → Service → Mapper → Repository) | Validation, upsert idempotency, referential integrity, aggregation | MySQL |

## 4. Folder Structure

```
com.trung
├── crawler
│   ├── core/              # FROZEN — HtmlProvider, Parser, Mapper, BaseCrawler, BaseListCrawler, BaseDetailCrawler
│   ├── common/            # NEW — UrlResolver, UrlPathExtractor, shared parsing helpers (build this FIRST, milestone M0)
│   ├── calendar/          # done — reference implementation for every crawler that follows
│   ├── race/              # RaceListCrawler
│   ├── racedetail/        # RaceDetailCrawler
│   ├── horse/             # HorseDetailCrawler (composite — see §6)
│   ├── trainer/
│   ├── owner/
│   ├── jockey/
│   └── breeder/
├── selenium/               # BrowserManager, SeleniumUtil, WaitUtil, SeleniumHtmlProvider
│   └── pool/               # NEW — WebDriverPool, one driver per worker thread
├── model/                  # Domain objects (RaceListInfo, HorseInfo, ...) — doubles as DTO for now, see §8
├── retrofit/
│   ├── api/                # Retrofit interfaces mirroring the App API surface
│   └── client/             # Retrofit builder, interceptors (auth header, logging, retry)
├── task/                   # NEW — CrawlJob, CrawlTaskFactory, CrawlQueue
├── ui/                     # JavaFX controllers/views — no business logic, ever
├── config/                 # NEW — timeouts, retry counts, politeness delay, pool size
└── exception/              # CrawlerException hierarchy (see §16)
```

Every new crawler module (horse, trainer, owner, jockey, breeder) follows the exact same internal shape as `calendar`: `XSelectors`, `XParser`, `XMapper`, `XUrlBuilder`, `XCrawler`. This uniformity is a feature — a new engineer should be able to open `horse/` after reading `calendar/` and know where everything is without asking.

## 5. Module Responsibilities

- **Parser** — HTML in, `List<D>` DOM nodes out. Never touches Selenium. Never resolves URLs. Never talks to the network. Pure function of a string.
- **Mapper** — `D` in, `M` (or `null` to skip) out. Never touches Jsoup or Selenium. May use `crawler.common` utilities (URL resolution, ID extraction).
- **Crawler** — orchestrates one entity type's pipeline; knows its own URL-building; knows nothing about Selenium internals or backend persistence.
- **HtmlProvider** — knows how to get raw HTML for a URL. Nothing else.
- **Retrofit API interfaces** — pure wire contracts. No business logic.
- **Task Manager** — owns concurrency, cancellation, and UI-thread marshaling. Contains zero parsing or mapping logic.

## 6. Crawler Pipeline

Standard (single-section) pipeline — used by Calendar, Race, RaceDetail, Breeder:

```
URL → HtmlProvider.getHtml() → Parser.parse() → List<D> → Mapper.map() per node → List<M> → buildResult()
```

**Composite pipeline** — used by Horse, Trainer, Owner, Jockey, whose detail pages contain multiple structurally different sections (profile table, pedigree table, race-history rows):

```
URL → HtmlProvider.getHtml() (ONE fetch)
    → Parser<HorseSectionNode>.parse()   # single parser, returns a heterogeneous list
       → List<HorseSectionNode>          # sealed interface: ProfileNode | PedigreeNode | RaceHistoryRowNode
    → Mapper<HorseSectionNode, HorsePartial>.map() per node   # pattern-matches on node type
       → List<HorsePartial>              # each partial fills in a subset of fields
    → buildResult(List<HorsePartial>)    # folds partials into one final Horse entity
```

This uses the *existing* `BaseDetailCrawler<D,M>` contract unmodified — `buildResult` was always the seam for this. Sealed interfaces (Java 17) plus pattern-matching `switch` make the dispatch in the Mapper exhaustive and compiler-checked, so adding a new section later is a compile error everywhere it isn't handled, not a runtime surprise.

## 7. Data Flow

1. **Discovery order** (crawler-side, dictated by site navigation): Calendar → Race List → Race Detail → (Horse / Jockey / Trainer IDs discovered from race rows) → Horse Detail (discovers Breeder/Owner/Trainer IDs embedded in the page) → Trainer/Owner/Jockey Detail → Breeder.
2. **Persistence order** (backend-side, dictated by FK dependency): Breeder → Owner → Trainer → Horse → Jockey → Race → Race Detail.
3. These are reconciled by the backend Service layer, not the crawler: any `save()` that references another entity by natural key (e.g. `HorseService.save()` referencing `breeder_id`) upserts a minimal **stub row** for the dependency first (inside the same transaction) if it doesn't exist, then writes the entity itself. The crawler is free to POST data in whatever order it discovers it.

## 8. Integration Flow

`Model` and `DTO` are intentionally the **same class** for now (e.g. `HorseInfo` is both what `HorseMapper` produces and what `HorseApi.save()` sends). Introducing a separate DTO-conversion layer today would be an unjustified abstraction — there's no second consumer of the model yet, and no evidence the backend's wire shape will diverge from the crawler's natural representation. The seam is preserved by keeping Retrofit interfaces in their own `retrofit.api` package that only imports from `model`, never the reverse — if backend contracts diverge later, a dedicated `dto` package + converter can be introduced without touching any `crawler.*` package.

Retrofit error handling contract:
- Non-2xx response → `BackendApiException` (status code + body attached, not retried for 4xx).
- `IOException` (network failure) → `BackendUnavailableException` (retried with backoff for 5xx/network only).

## 9. Implementation Order

**M0 — Framework hardening** (do this before any new crawler): `crawler.common.UrlResolver` (based on `java.net.URI.resolve`, not hand-rolled), `crawler.common.UrlPathExtractor` (supports both query-param and path-segment ID extraction, since horse/trainer/owner/jockey IDs are path segments while `kaisai_id` was a query param), `CrawlerException` hierarchy, `RetryingHtmlProvider` decorator, `WebDriverPool` skeleton, `task.CrawlTaskFactory` skeleton. Refactor `CalendarMapper` to use the new `UrlResolver`/`UrlPathExtractor` as a proof that the refactor is safe (regression tests must still pass).

**M1 — RaceListCrawler**: crawl `race_list.html?kaisai_date=...&kaisai_id=...`, extract horse/jockey/trainer references per race.

**M2 — RaceDetailCrawler**: crawl per-race result rows, persist via `/race/save`, `/race-detail/save`.

**M3 — HorseDetailCrawler** (composite pattern from §6). Discovers breeder/owner/trainer IDs.

**M4 — TrainerDetailCrawler, OwnerDetailCrawler, JockeyDetailCrawler** (composite or single-section, depending on actual page structure — inspect before assuming).

**M5 — BreederCrawler** (simplest — name + location).

**M6 — Backend hardening**: add `UNIQUE` constraints on all natural keys, stub-then-enrich upsert logic, App API auth, numeric `prize_money` column, resolve `horse.sex` 2-vs-3-state gap.

**M7 — UI/UX polish**: batch scheduling, progress dashboards, failure reporting.

## 10. Feature Branch Strategy

- `hotfix/base-crawler-contract` remains protected/frozen — no direct commits.
- One feature branch per crawler module: `feature/horse-crawler`, `feature/trainer-crawler`, etc. — never a shared "crawlers" branch, to keep review scope tight and avoid the drift that caused prior rework.
- `feature/framework-common` for M0, merged and tagged before any entity-crawler branch is opened, so every subsequent crawler is built on the shared utilities from day one instead of retrofitting them in later.
- Backend changes (DB migrations, new endpoints) live on their own branches, reviewed independently of crawler branches even when delivered together.

## 11. Milestones

See §9 for the ordered list — each item above (M0–M7) is a milestone.

## 12. Definition of Done per Milestone

- All Parser/Mapper unit tests pass against saved HTML fixtures (real captured pages, not hand-written approximations).
- No modification to `crawler.core` package.
- New model classes implement `equals()`/`hashCode()` on natural business key if used in a `BaseListCrawler` pipeline.
- Retry-safe: transient failures (timeout, stale element) don't abort the whole batch.
- Backend: idempotency verified with a Testcontainers test — "save the same entity twice → exactly one row exists."
- Logging present at INFO (job start/complete + counts), WARN (skipped records), ERROR (aborted jobs).
- Code review checklist (Working Rules) signed off.

## 13. Testing Strategy

- **Parser**: pure unit tests against saved HTML fixture files. Fast, deterministic, no browser, no network. This is the payoff of keeping Selenium out of Parser.
- **Mapper**: unit tests with hand-built `D` instances, asserting field mapping and the null-skip path for malformed input.
- **BaseCrawler pipeline**: tests with Mockito-mocked `HtmlProvider`/`Parser`/`Mapper` verifying orchestration (null-skip behavior, exception propagation) without touching Selenium at all.
- **SeleniumHtmlProvider / BrowserManager**: a small number of integration tests against a local fixture HTML server (e.g. embedded Jetty or WireMock) — never against the live site in CI, to avoid flaky and rate-limited runs.
- **Backend**: `@WebMvcTest` for Controllers (mocked Service), `@DataJpaTest` for Repositories, plain Mockito unit tests for Services/Mappers, Testcontainers (MySQL) for real-DB integration tests — especially the upsert-idempotency regression test called out in §12.

## 14. Logging Strategy

SLF4J + Logback. Use MDC to tag every log line with a `jobId` and `entityType` so that once concurrent crawling exists, logs from different jobs can be told apart. Levels: DEBUG for fetch attempts/selector waits, INFO for job lifecycle + record counts, WARN for skipped records, ERROR for aborted jobs. Rolling file logs per day for post-hoc debugging.

## 15. Retry Strategy

Retries live in a `RetryingHtmlProvider` decorator around `HtmlProvider` — not inside `BaseCrawler` or baked into `SeleniumHtmlProvider` — so the retry policy can be swapped or disabled per-crawler without touching orchestration code. Retry only transient failures (timeouts, stale element, connection reset); never retry a `ParseException` (structural page-shape problems won't be fixed by trying again). Exponential backoff with jitter, max 3 attempts by default, configurable in `config`.

## 16. Error Handling Strategy

Exception hierarchy, all unchecked, all carrying `url` + `entityType` context:

```
CrawlerException
├── HtmlFetchException      # Selenium/network layer
├── ParseException          # structural HTML problem — existing domain exceptions (CalendarCrawlerException) should extend this
├── MappingException        # hard business-rule failure (rare — prefer null-skip where possible)
├── BackendApiException     # non-2xx from Spring Boot
└── BackendUnavailableException  # network failure calling backend
```

At the Task Manager layer: catch `CrawlerException`, log with full context, surface a friendly message to the UI, and continue to the next queued job. One bad horse should never abort a night's crawl.

## 17. Performance Strategy

- Reuse the browser instance across pages within a job — don't relaunch per page (browser startup is ~2–5s).
- Politeness delay + jitter between requests to a given host, to avoid rate-limiting/IP bans.
- Adding the `UNIQUE` constraints from M6 isn't just correctness — it also removes the need for a SELECT-before-INSERT round trip on the happy path if the backend switches to `INSERT ... ON DUPLICATE KEY UPDATE`.
- Bulk/batch save endpoints are explicitly **not** built now (YAGNI) — the App API is per-entity `save()` by design; revisit only if throughput is proven to be a bottleneck.

## 18. Threading Strategy

- The JavaFX Application Thread must never block on Selenium or network I/O. All crawl work runs on background threads via `javafx.concurrent.Task`, whose built-in `updateMessage`/`updateProgress` already marshal safely back to the FX thread — don't reinvent this.
- `WebDriver` is not thread-safe. `WebDriverPool` hands out one driver per worker thread (borrow/return, like a connection pool) and never shares an instance across threads.
- Default worker pool size = **1** (sequential crawling). This is a deliberate, conservative default given site-politeness and anti-bot risk — the pool architecture supports scaling to N later without a redesign, but concurrency is not turned on until there's a proven need for it.
- Cancellation: crawlers check an interruption/cancellation signal at loop boundaries (e.g. between races in a batch) and close their `WebDriver` cleanly on cancel to avoid leaked browser processes.

## 19. Future Extension Strategy

Adding a new crawler (say, `BreederCrawler`) means: new package, new `Selectors`/`Parser`/`Mapper`/`UrlBuilder`/`Crawler`, extending `BaseListCrawler` or `BaseDetailCrawler` — zero changes to `crawler.core`. This is only fully true once M0 lands, because without the shared `UrlResolver`/`UrlPathExtractor`, every new mapper would otherwise re-implement (and likely re-break) URL handling. That's exactly why M0 comes first.

## 20. Known Risks

- **Site structure drift** — netkeiba can change HTML/selectors without notice. Fixture-based Parser tests catch this fast (a real page snapshot suddenly failing to parse is a strong, early signal).
- **Anti-bot detection / rate limiting** — mitigated by politeness delays and a conservative default concurrency of 1; worth periodically re-checking against the site's terms of use as crawl volume grows.
- **Data duplication under concurrent writes** — until the M6 `UNIQUE` constraints land, this is a live risk, not a theoretical one.
- **No auth on App APIs** — anyone with network access to the backend can currently inject fake race data.
- **Selenium/Chromedriver version drift** over a multi-month project — recommend Selenium Manager (built into Selenium 4.6+) for automatic driver management rather than manually pinned driver binaries.
- **Redirect-detection fragility** in `SeleniumHtmlProvider` — as written, likely to produce false failures on real traffic; needs URL normalization before the exact-match comparison.

## 21. Migration Notes

See the standalone Migration Strategy discussion for how to move from the current state to this plan without breaking the working Calendar module.
