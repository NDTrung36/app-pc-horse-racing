# Review Checklist — Crawler Module Code Audit

---

## 1. Overview

Use this checklist during code reviews to verify that any new or refactored crawler module adheres to the Golden Reference architecture established by the `Calendar` module.

---

## 2. Architecture & Layering Checklist

- [ ] **UI Isolation**: Does the Task layer depend ONLY on callback interfaces (`CrawlTaskListener`)? No `javafx.*` or concrete UI controllers imported in `task` or `crawler` packages.
- [ ] **Composition Root**: Is dependency graph construction located in a dedicated factory (`<Domain>CrawlerFactory`) under `com.trung.factory`?
- [ ] **Task Orchestration**: Is `<Domain>CrawlTask` responsible ONLY for lifecycle, progress, logging, status, cancellation, and driver cleanup?
- [ ] **Frozen Core Integrity**: Are all classes in `com.trung.crawler.core` untouched?
- [ ] **Standard Module Layout**: Does the crawler package contain `<Domain>Selectors`, `<Domain>Parser`, `<Domain>Mapper`, `<Domain>UrlBuilder`, and `<Domain>Crawler`?

---

## 3. Dependency Injection & Lifecycle Checklist

- [ ] **Constructor Injection**: Are all dependencies provided via constructors? No service locators, static singletons, or internal `new` calls for dependencies.
- [ ] **Single Driver Teardown Ownership**: Is driver shutdown owned by a single component using an idempotent guard (`AtomicBoolean driverClosed`)?
- [ ] **No Duplicated `driver.quit()`**: Is `driver.quit()` called through a single helper method without duplicate invocation risks between `cancel()` and `finally`?

---

## 4. Parser & Mapper Checklist

- [ ] **Parser Single Responsibility**: Does `<Domain>Parser` only convert raw HTML into DOM nodes (`List<D>`)? No model mapping or URL resolution in Parser.
- [ ] **Mapper Single Responsibility**: Does `<Domain>Mapper` only convert DOM nodes (`D`) to business models (`M`)? No Jsoup or DOM parsing in Mapper.
- [ ] **Stateless Utilities**: Does Mapper use `UrlResolver` and `UrlPathExtractor` for URL normalization and parameter extraction?

---

## 5. Testing & Fixtures Checklist

- [ ] **Fixture-based Parser Tests**: Are parser unit tests reading HTML snapshots from `src/test/resources/` instead of inline HTML strings?
- [ ] **Behavior-based Mapper Tests**: Do mapper unit tests assert public `Model` output only without coupling to internal logic?
- [ ] **Pure Application Task Tests**: Does `<Domain>CrawlTaskTest` test task orchestration using fakes/stubs without instantiating a real crawler, parser, or Selenium pipeline?
- [ ] **Offline Execution**: Do all unit and fixture tests execute 100% offline without live network or browser processes?
- [ ] **Fixture Assets Package**: Are HTML fixtures, `.manifest.json`, `.notes.md`, and `INDEX.md` present in `docs/assets/html/<domain>/`?
