# Horse Racing Manager — Working Rules V2

**Status:** Official development standard. Applies to all contributors, all modules, from this point forward.

---

## Architecture Rules

- `crawler.core` (`HtmlProvider`, `Parser<T>`, `Mapper<T,R>`, `BaseCrawler`, `BaseListCrawler`, `BaseDetailCrawler`) is **frozen**. No new methods, no signature changes, no new abstract hooks — without an explicit architecture-review discussion first (see "When Framework Modification Is Allowed").
- Every crawler module (`horse`, `trainer`, `owner`, `jockey`, `breeder`, ...) mirrors the internal shape of `calendar`: `XSelectors`, `XParser`, `XMapper`, `XUrlBuilder`, `XCrawler`. Don't invent a different shape for a "simpler" or "more complex" entity — use the composite pattern (§ Parser Rules) instead of a bespoke structure.
- No layer skips another. UI never calls Crawler Engine directly — always through Task Manager. Crawler Engine never calls Retrofit directly for anything other than the final save — the pipeline stays fetch → parse → map → build.
- Backend follows Controller → Service → Mapper → Repository strictly. **No business logic or DTO/entity conversion in Controllers.** No repository calls from Controllers.

## Coding Rules / Java Rules / SOLID Rules

- One class, one responsibility. If you're about to add a second reason for a class to change, that's a new class.
- Constructor injection everywhere — never field injection, never setter injection, in both crawler and backend code. It makes dependencies visible, makes classes constructible in tests without a framework, and lets you mark fields `final`.
- Prefer immutable value objects (`final` fields, no setters) for DOM nodes, models, and DTOs. `CalendarLinkNode` is the reference example.
- Use `java.net.URI` for URL resolution and parsing — never hand-roll string manipulation for URLs, ever, in any mapper. Use the shared `crawler.common.UrlResolver` / `UrlPathExtractor`.
- Any model class that will pass through a `BaseListCrawler` pipeline **must** implement `equals()`/`hashCode()` on its natural business key — the dedup step silently does nothing without it.
- Sealed interfaces + pattern-matching `switch` for any DOM node type that represents "one of several structurally different sections" (see Parser Rules — composite pages).
- Avoid utility classes that accumulate unrelated methods. If a utility class (e.g. `SeleniumUtil`) grows past ~10 methods spanning more than one concern, split it by concern before adding more.

## Selenium Rules

- One `WebDriver` per thread, always. Never share a driver instance across threads, never store one in a static field.
- No Jsoup calls inside anything in the `selenium` package. No Selenium `By`/`WebElement` types inside anything in `crawler.core` or any `Parser`/`Mapper`.
- `elementLocatorsToWait` passed to `SeleniumHtmlProvider` must target elements that are **guaranteed present regardless of whether the page has data** (e.g. the table container), never an element that only exists when there's a result to show — otherwise a legitimately empty page (e.g. no races that day) will be misclassified as a fetch failure.
- Redirect handling: normalize both the requested and actual URL (scheme, trailing slash, query-param order) before comparing. A raw string-equality check is not acceptable as the sole redirect-detection mechanism.
- Retry policy lives in a decorator around `HtmlProvider` (`RetryingHtmlProvider`), never inlined into `BrowserManager` or `SeleniumHtmlProvider`.

## JavaFX Rules

- The FX Application Thread never performs I/O, never blocks. All crawl work is wrapped in `javafx.concurrent.Task`/`Service`; UI updates only happen via the Task's own progress/message properties or `Platform.runLater`.
- No business logic in Controllers — a Controller wires UI events to Task Manager calls and renders results. It does not parse, map, or decide retry/error policy.

## Parser Rules

- A Parser only turns HTML into `List<D>`. No network calls, no URL resolution, no business validation.
- Throw a domain-specific exception (extending the shared `ParseException`) when the page's fundamental structure is missing (e.g. the expected table isn't there) — that's a signal the site changed and a human needs to know.
- Return an empty list when the structure is present but there's legitimately no data (e.g. no races on that date). Don't conflate "structurally broken" with "empty."
- **Composite/multi-section pages** (horse, trainer, owner, jockey detail pages): use a single `Parser<D>` where `D` is a sealed interface with one `permits` variant per section type (profile, pedigree, race-history row, ...). One `parse()` call produces the full heterogeneous list in one pass over the page.

## Mapper Rules

- A Mapper only turns one `D` into one `M` (or `null`). No Jsoup, no Selenium, no network calls.
- Return `null` + a `WARN` log to skip a malformed or incomplete individual record. Throw only when the failure indicates something unrecoverable about the whole crawl, not a bad single row.
- For composite pages: each Mapper invocation produces a **partial** contribution to the final entity (dispatched via pattern-matching `switch` on the sealed `D` type); the concrete crawler's `buildResult(List<M>)` is where partials are folded into the final entity — this is the intended use of that seam, not a workaround.
- Any ID extraction from a URL (query param or path segment) goes through `crawler.common.UrlPathExtractor` / `UrlResolver`. Never re-implement query-string or path parsing inline in a Mapper.

## DTO Rules

- Model and DTO are the same class for now, by deliberate choice, not oversight — see Development Plan §8. Keep `retrofit.api` importing only from `model`, never the reverse, so a future split doesn't require touching crawler packages.
- DTOs sent to the backend must never contain raw DOM types, Selenium types, or Jsoup types.

## Retrofit Rules

- One Retrofit interface per App API entity group (`HorseApi`, `TrainerApi`, `OwnerApi`, `JockeyApi`, `RaceApi`, `RaceDetailApi`, `BreederApi`), matching the endpoints defined in TASK06.
- Non-2xx responses become `BackendApiException`; network failures become `BackendUnavailableException`. Only the latter is retried, and only for 5xx/network — never retry a 4xx.
- Auth headers (once App API auth exists) are added via a single shared interceptor, not per-call.

## Backend Communication Rules

- The crawler POSTs data in whatever order it discovers it. The backend Service layer, not the crawler, is responsible for satisfying FK dependency order (stub-then-enrich upsert — see Development Plan §7).
- `save()` endpoints must be idempotent: calling with the same natural key twice results in exactly one row, updated in place. This is a hard requirement from TASK06 and must have a corresponding Testcontainers regression test before a save endpoint is considered done.

## Database Rules

- Every entity with a natural business key (`horse_id`, `trainer_id`, `owner_id`, `jockey_id`, `breeder_id`, `race_id`) gets a real `UNIQUE KEY` constraint, not just a plain index. Application-level "check then insert" is not sufficient on its own — it's a race condition without the DB-level constraint backing it.
- Any new lookup-style column (e.g. `level_id`) must either reference an actual table or be documented as intentionally denormalized — don't leave FK-shaped columns pointing at nothing without a comment explaining why.
- Numeric quantities used in aggregation or sorting (e.g. `prize_money`) get a numeric column, even if a formatted display string is also kept.
- Sex/category-style columns must have enough states for the domain — verify against the real domain (Japanese racing horse sex has three categories) before choosing `bit(1)` vs `tinyint`/enum.

## Logging Rules

- SLF4J only, never `System.out`/`System.err`, in either crawler or backend code.
- Tag logs with job/entity context via MDC once the Task Manager exists, so concurrent jobs remain distinguishable in the log stream.
- DEBUG for fetch/wait attempts, INFO for job lifecycle and counts, WARN for skipped records, ERROR only for aborted jobs.

## Exception Rules

- All custom exceptions are unchecked and carry context (`url`, `entityType` at minimum).
- Domain-specific structural exceptions (`CalendarCrawlerException` and future siblings) extend the shared `ParseException` base, so upstream code can catch by category rather than by every concrete type.
- Never catch `Exception` broadly and swallow it silently. Catch specifically, log with context, and either skip-and-continue (data problem) or propagate (structural problem) per the Parser/Mapper rules above.

## Testing Rules

- Every Parser ships with fixture-based unit tests using real captured HTML, not hand-approximated markup.
- Every Mapper ships with unit tests covering both the happy path and the null-skip path.
- No test hits the live netkeiba site. Integration tests against a local fixture server only.
- Every new `save()` backend endpoint ships with a Testcontainers-backed idempotency test before merge.

## Git Rules / Branch Rules

- Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`) for every commit message.
- `hotfix/base-crawler-contract` is protected — no direct commits, no force-push, no merges without an explicit architecture sign-off.
- One feature branch per crawler module (`feature/horse-crawler`, not `feature/crawlers`). Keeps review scope matched to a single, mergeable unit of work.
- `feature/framework-common` (Development Plan M0) merges before any entity-crawler branch is opened.

## Refactoring Rules

- Refactoring inside an already-merged module is allowed anytime it doesn't change its public contract with other modules, and is covered by existing tests before and after.
- Refactoring that touches `crawler.core` requires the same sign-off as any other frozen-branch change (see below) — no exceptions for "small" changes, since small changes to the core are exactly what caused prior architecture drift.

## Naming Conventions

- Package-per-entity, lowercase, singular where it names a domain (`horse`, `trainer`), matching existing `calendar` package naming.
- `XSelectors` (constants holder, private constructor, non-instantiable) — matches `CalendarSelectors`.
- `XLinkNode` / `XSectionNode` for DOM node types; `XInfo` for mapped model/DTO types — matches `CalendarLinkNode` / `RaceListInfo`.
- Custom exceptions end in `Exception`, named for the failure category, not the class that throws them (`ParseException`, not `CalendarParserFailedException`).

## Definition of Ready (before starting a new crawler module)

- [ ] Target page's HTML structure has been manually inspected and its sections identified (single vs composite).
- [ ] URLs needed (list page + detail page) are confirmed, including how the entity's ID appears in the URL (query param vs path segment, and at which position).
- [ ] Corresponding backend App API endpoints already exist or are scheduled on a parallel branch.
- [ ] `crawler.common` utilities (M0) are already merged.

## Definition of Done (per crawler module)

- [ ] Parser/Mapper unit tests pass against real fixture HTML.
- [ ] No changes to `crawler.core`.
- [ ] Soft-skip vs hard-fail behavior verified for at least one malformed-record test case.
- [ ] Model implements `equals()`/`hashCode()` if used in a list pipeline.
- [ ] Logging present at all four levels where applicable.
- [ ] Retry-wrapped `HtmlProvider` used, not raw `SeleniumHtmlProvider`.
- [ ] Backend save endpoint has a passing idempotency test.
- [ ] Code review checklist below signed off by a second engineer.

## Code Review Checklist

- [ ] Does this class have exactly one reason to change?
- [ ] Is any Selenium/Jsoup type leaking outside its intended layer (`selenium` package, `Parser` respectively)?
- [ ] Is any URL parsing/resolution done inline instead of via `crawler.common`?
- [ ] Does a `null` return vs a thrown exception match the soft-skip/hard-fail intent, and is it consistent with sibling mappers?
- [ ] Are new model classes' `equals()`/`hashCode()` present if needed?
- [ ] Are new backend endpoints idempotent, and is there a test proving it?
- [ ] Does this change touch `crawler.core`? If yes, has it been explicitly approved per the rule below?

## When a New Feature Starts

Open a dedicated feature branch off the latest merged state of `feature/framework-common` (post-M0) or the current `main`. Confirm Definition of Ready before writing code.

## When a Feature Ends

Definition of Done checklist complete, code review checklist signed off, tests green, merged via PR (no direct pushes to `main` or the frozen branch).

## When Refactoring Is Allowed

Anytime within an already-merged, non-core module, as long as it's covered by tests before and after and doesn't change the module's public contract with other modules.

## When Framework Modification Is Allowed

Only after an explicit architecture-review discussion involving more than one engineer, with a written rationale for why the change can't be achieved by composition on top of the existing contract (e.g. via the composite Parser/Mapper pattern in §Parser Rules) instead. This is the single rule most directly aimed at preventing the architecture drift described in the project's pain points.

## When Architecture Modification Is Forbidden

Silently, informally, or under sprint-deadline pressure. If a deadline is genuinely forcing a shortcut through the core, that shortcut goes in as a clearly marked, tracked piece of technical debt with a follow-up ticket — never as a quiet permanent change to `crawler.core`.
