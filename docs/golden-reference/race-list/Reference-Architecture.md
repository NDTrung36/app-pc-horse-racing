# Race List Module — Reference Architecture

---

## 1. Overview

The `Race List` module (`com.trung.crawler.racelist`) is the discovery module responsible for parsing race day listing pages (`kaisai_id`) and extracting individual race entry links (`RaceInfo`).

It strictly mirrors the `Calendar` Golden Reference architecture, enforcing the project's 5-tier architecture, dependency isolation, parser/mapper separation, and Composition Root patterns.

---

## 2. Core Architectural Principles

1. **Parser / Mapper Separation (ADR-001)**:
   - `RaceListParser` converts HTML into intermediate value objects (`RaceLinkNode`). It is a pure function operating on a Jsoup DOM without network access or URL resolution.
   - `RaceListMapper` converts `RaceLinkNode` objects into domain value models (`RaceInfo`). It resolves absolute URLs and extracts query parameters without touching HTML or Jsoup.

2. **Stateless Common Utilities (ADR-004)**:
   - `UrlResolver.resolve(...)` handles all relative and root-relative URL resolution.
   - `UrlPathExtractor.extractQueryParam(...)` handles parameter extraction (`race_id`).

3. **Composition Root Assembly (ADR-009)**:
   - `RaceListCrawlerFactory` centralizes driver creation, `SeleniumHtmlProvider` setup, and crawler component instantiation.

4. **Pipeline Orchestration**:
   - `RaceListCrawler` extends `BaseListCrawler<RaceLinkNode, RaceInfo>` to execute the standard single-section pipeline:
     `URL -> HtmlProvider -> Parser -> List<RaceLinkNode> -> Mapper -> List<RaceInfo> -> Deduplicated List`.

---

## 3. Class Structure & Package Layout

```
com.trung.
├── model.RaceInfo                    # Output value model (raceUrl, raceId, raceName)
├── crawler.racelist.
│   ├── RaceListSelectors             # CSS selector constants (div.RaceList_Data, a[href*='race_id'], span.RaceName)
│   ├── RaceLinkNode                  # Intermediate immutable DOM node (rawHref, raceName)
│   ├── RaceListParser                # Jsoup HTML parser implementing Parser<RaceLinkNode>
│   ├── RaceListMapper                # Model mapper implementing Mapper<RaceLinkNode, RaceInfo>
│   ├── RaceListUrlBuilder            # Target URL constructor (https://nar.netkeiba.com/top/race_list.html?kaisai_id=...)
│   └── RaceListCrawler               # Pipeline engine extending BaseListCrawler<RaceLinkNode, RaceInfo>
└── factory.RaceListCrawlerFactory    # Composition Root factory
```
