# Race List Module — Code Review Checklist

---

## 1. Overview

Use this checklist during pull request reviews for race discovery modules to ensure alignment with the Race List Golden Reference architecture.

---

## 2. Checklist Items

- [ ] **Package Boundaries**: Code is located under `com.trung.crawler.racelist` and `com.trung.factory`.
- [ ] **No Core Modification**: `com.trung.crawler.core` and `com.trung.crawler.common` files remain 100% untouched.
- [ ] **Parser/Mapper Decoupling**: `RaceListParser` performs Jsoup DOM parsing only; `RaceListMapper` performs model mapping and URL resolution only.
- [ ] **Stateless Utilities**: `RaceListMapper` uses `UrlResolver.resolve(...)` and `UrlPathExtractor.extractQueryParam(...)`.
- [ ] **Composition Root**: `RaceListCrawlerFactory` owns all `WebDriver` setup and dependency assembly.
- [ ] **Testing Pyramid**:
  - `RaceListParserTest` uses HTML fixtures loaded from test resources.
  - `RaceListMapperTest` tests mapper behavior across URL variations.
  - `RaceListCrawlerTest` tests pipeline deduplication and filtering.
- [ ] **Offline Execution**: 100% of unit tests pass offline without launching browsers or making network calls.
