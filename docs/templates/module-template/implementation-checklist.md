# Implementation Checklist — New Crawler Module

---

## 1. Overview

Use this checklist when developing a new crawler module to ensure 100% architectural alignment with the Golden Reference implementation.

---

## 2. Step-by-Step Checklist

### Phase 1: Planning & Setup
- [ ] Determine pipeline type: Standard Single-Section vs Composite Multi-Section (see `Development_Plan_V2.md` §6).
- [ ] Create package directory `com.trung.crawler.<domain>`.
- [ ] Create test resource directory `src/test/resources/com/trung/crawler/<domain>/`.
- [ ] Create fixture asset directory `docs/assets/html/<domain>/`.

### Phase 2: Core Components
- [ ] **`<Domain>Selectors`**: Define CSS selector constants.
- [ ] **`<Domain>Node`**: Define immutable DOM node value object (or sealed interface for composite pages).
- [ ] **`<Domain>Parser`**: Implement `Parser<D>`. Parse HTML using Jsoup and CSS selectors. Throw domain exception when required container elements are missing.
- [ ] **`<Domain>Mapper`**: Implement `Mapper<D, M>`. Use `UrlResolver` for absolute URL resolution and `UrlPathExtractor` for ID extraction.
- [ ] **`<Domain>UrlBuilder`**: Implement parameterised URL construction with input validation.
- [ ] **`<Domain>Crawler`**: Extend `BaseListCrawler` or `BaseDetailCrawler`.

### Phase 3: Application Layer
- [ ] **`<Domain>CrawlerFactory`**: Implement Composition Root under `com.trung.factory`. Centralize `WebDriver`, `SeleniumHtmlProvider`, parser, mapper, and crawler assembly.
- [ ] **`<Domain>CrawlTask`**: Implement application orchestrator under `com.trung.task`. Use constructor injection, `CrawlTaskListener`, and `closeDriver()` atomic guard.

### Phase 4: Testing & Assets
- [ ] **Fixture Assets**: Place raw HTML snapshot, `.manifest.json`, `.notes.md`, and `INDEX.md` under `docs/assets/html/<domain>/`.
- [ ] **`<Domain>ParserTest`**: Implement fixture-based parser tests reading test resources.
- [ ] **`<Domain>MapperTest`**: Implement behavior-based mapper tests asserting `Model` outputs.
- [ ] **`<Domain>CrawlTaskTest`**: Implement task orchestration tests using fakes/stubs without launching browser processes.
- [ ] **Verification**: Run `mvn clean test` to confirm 100% test success offline.
