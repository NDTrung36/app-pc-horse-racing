# Race List Module — ADR References

---

## 1. Overview

This document maps Architecture Decision Records (ADRs) to their implementation in the `Race List` module.

---

## 2. ADR Compliance Matrix

| ADR | Title | Implementation in Race List Module |
|---|---|---|
| **ADR-001** | Parser/Mapper Separation | `RaceListParser` produces `RaceLinkNode`. `RaceListMapper` maps `RaceLinkNode` to `RaceInfo`. |
| **ADR-002** | Base Crawler Framework | `RaceListCrawler` extends `BaseListCrawler<RaceLinkNode, RaceInfo>` without modifying `crawler.core`. |
| **ADR-003** | Standard Exception Hierarchy | `RaceListParser` and `RaceListUrlBuilder` throw `ParseException` (extending `CrawlerException`). |
| **ADR-004** | Common Crawler Utilities | `RaceListMapper` relies on `UrlResolver.resolve(...)` and `UrlPathExtractor.extractQueryParam(...)`. |
| **ADR-005** | Intermediate Node Representation | `RaceLinkNode` holds raw DOM attributes (`rawHref`, `raceName`). |
| **ADR-006** | Natural Key Model Identity | `RaceInfo.equals()` and `hashCode()` use `raceId` for deduplication. |
| **ADR-007** | Selector Ownership Isolation | `RaceListSelectors` centralizes CSS selectors (`TABLE`, `RACE_LINK`, `RACE_NAME`). |
| **ADR-008** | Application Task Isolation | Race List crawlers have zero UI or JavaFX imports. |
| **ADR-009** | Composition Root Factory | `RaceListCrawlerFactory` encapsulates graph assembly and driver setup. |
| **ADR-010** | Fixture-Based Test Strategy | `RaceListParserTest` uses static HTML fixtures loaded from test resources. |
