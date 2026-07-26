# Pull Request Review Template — New Crawler Module

---

## PR Summary
- **Module Name**: `<Domain>`
- **Pipeline Type**: Standard Single-Section / Composite Multi-Section

---

## Architectural Compliance Audit

- [ ] **UI Isolation**: `<Domain>CrawlTask` has zero dependencies on `javafx.*` or UI controllers. It communicates via `CrawlTaskListener`.
- [ ] **Composition Root**: `<Domain>CrawlerFactory` under `com.trung.factory` owns all dependency graph assembly and `WebDriver` creation.
- [ ] **Single Driver Teardown**: `<Domain>CrawlTask` uses an idempotent `closeDriver()` helper with an `AtomicBoolean` to prevent duplicate `driver.quit()` calls.
- [ ] **Parser/Mapper Separation**: DOM selection is encapsulated in `<Domain>Parser`. Object mapping is encapsulated in `<Domain>Mapper`.
- [ ] **Stateless Utilities**: `<Domain>Mapper` uses `UrlResolver` and `UrlPathExtractor` for URL and parameter handling.
- [ ] **Frozen Core Protection**: `com.trung.crawler.core` classes remain 100% untouched.

---

## Test Verification

- [ ] `<Domain>ParserTest` uses HTML fixtures loaded from test resources.
- [ ] `<Domain>MapperTest` asserts public model properties without coupling to implementation details.
- [ ] `<Domain>CrawlTaskTest` tests task orchestration using fakes/stubs without launching browser processes.
- [ ] `mvn clean test` succeeds 100% offline.
