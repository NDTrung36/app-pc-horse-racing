# Race List Module — Extension Guide

---

## 1. Overview

This document provides guidelines for extending or creating discovery crawlers based on the `Race List` Golden Reference module.

---

## 2. Step-by-Step Implementation Recipe

When implementing a new single-section discovery crawler (e.g. `RaceDetailCrawler` discovering horse/jockey links):

1. **Define Value Model**: Create immutable domain model (e.g. `RaceDetailInfo`) implementing `equals()` and `hashCode()` on the natural business key (`raceId`).
2. **Define Selectors**: Create `<Domain>Selectors` constant class with private constructor.
3. **Define DOM Node**: Create immutable `<Domain>LinkNode` object holding raw href and text strings.
4. **Implement Parser**: Create `<Domain>Parser implements Parser<<Domain>LinkNode>`. Select table/container, extract links, throw `ParseException` if container missing.
5. **Implement Mapper**: Create `<Domain>Mapper implements Mapper<<Domain>LinkNode, <Domain>Model>`. Resolve URLs with `UrlResolver.resolve(...)` and extract query/path IDs with `UrlPathExtractor`.
6. **Implement URL Builder**: Create `<Domain>UrlBuilder` with input parameter validation.
7. **Implement Crawler Engine**: Extend `BaseListCrawler<<Domain>LinkNode, <Domain>Model>`.
8. **Implement Composition Root**: Create `<Domain>CrawlerFactory` providing `create<Domain>Crawler(WebDriver driver)`.
