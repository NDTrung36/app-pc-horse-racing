# Migration Guide — Refactoring Legacy Modules

---

## 1. Overview

This document outlines the steps required to migrate existing ad-hoc or legacy crawler code into the canonical Golden Reference architecture.

---

## 2. Refactoring Steps

### Step 1: Separate Parser and Mapper (ADR-001)
- **Problem**: Legacy code mixes DOM parsing (Jsoup) with domain model instantiation and URL resolution in a single monolithic class.
- **Solution**:
  - Extract DOM selection into `<Domain>Parser` returning `<Domain>Node`.
  - Extract mapping logic into `<Domain>Mapper` converting `<Domain>Node` into domain models.

### Step 2: Extract Utilities (ADR-004)
- **Problem**: Legacy code uses inline string manipulation or custom regex for URL parsing.
- **Solution**: Delegate all URL normalization to `UrlResolver.resolve(...)` and parameter extraction to `UrlPathExtractor.extractQueryParam(...)`.

### Step 3: Introduce Composition Root (ADR-009)
- **Problem**: Legacy `Task` or `Crawler` classes instantiate `new ChromeDriver()`, `new SeleniumConfig()`, or `new Parser()` internally.
- **Solution**: Move graph assembly into `<Domain>CrawlerFactory`. Pass dependencies into `<Domain>CrawlTask` via constructor injection.

### Step 4: Isolate UI Dependencies (ADR-008)
- **Problem**: Legacy `Task` classes directly call JavaFX controllers or UI methods.
- **Solution**: Make UI controllers implement `CrawlTaskListener`. Inject `CrawlTaskListener` into `<Domain>CrawlTask`.

### Step 5: Unify Driver Teardown
- **Problem**: `driver.quit()` is invoked in multiple places (e.g. `cancel()` and `finally`), creating duplicate cleanup risks.
- **Solution**: Enforce single-ownership shutdown via a thread-safe `closeDriver()` helper guarded by an `AtomicBoolean`.
