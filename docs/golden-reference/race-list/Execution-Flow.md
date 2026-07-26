# Race List Module — Execution Flow

---

## 1. Overview

This document specifies the step-by-step execution flow for the `Race List` module during race day discovery.

---

## 2. Pipeline Execution Sequence

```mermaid
sequenceDiagram
    autonumber
    participant App as Application Component
    participant Factory as RaceListCrawlerFactory
    participant Crawler as RaceListCrawler
    participant UrlBuilder as RaceListUrlBuilder
    participant Provider as SeleniumHtmlProvider
    participant Parser as RaceListParser
    participant Mapper as RaceListMapper

    App->>Factory: createRaceListCrawler(driver)
    Factory-->>App: RaceListCrawler instance
    App->>Crawler: crawlByKaisaiId("2026300701")
    Crawler->>UrlBuilder: buildUrl("2026300701")
    UrlBuilder-->>Crawler: "https://nar.netkeiba.com/top/race_list.html?kaisai_id=2026300701"
    Crawler->>Provider: getHtml(url)
    Provider-->>Crawler: Raw HTML string
    Crawler->>Parser: parse(html)
    Parser-->>Crawler: List<RaceLinkNode>
    loop Per RaceLinkNode
        Crawler->>Mapper: map(node)
        Mapper-->>Crawler: RaceInfo (or null if invalid)
    end
    Crawler-->>App: List<RaceInfo> (deduplicated)
```

---

## 3. Detailed Step Description

1. **URL Construction**: `RaceListCrawler.crawlByKaisaiId(kaisaiId)` calls `RaceListUrlBuilder.buildUrl(kaisaiId)`, validating that `kaisaiId` is non-null and non-blank before forming the query URL.
2. **HTML Fetching**: `SeleniumHtmlProvider` navigates Chrome to the target URL, waits for `document.readyState == 'complete'`, and waits for `div.RaceList_Data` to be present before extracting `driver.getPageSource()`.
3. **DOM Parsing**: `RaceListParser` parses the raw HTML string using Jsoup. It selects `div.RaceList_Data` and finds all matching `a[href*='race_id']` elements. For each element, it constructs a `RaceLinkNode(rawHref, raceName)`.
4. **Model Mapping**: `RaceListMapper` maps each `RaceLinkNode` to a `RaceInfo`. It resolves `rawHref` into an absolute URL using `UrlResolver.resolve(...)` and extracts the `race_id` parameter using `UrlPathExtractor.extractQueryParam(...)`. If `race_id` is missing or invalid, it returns `null`.
5. **Deduplication & Output**: `BaseListCrawler` filters out `null` mapped results, deduplicates `RaceInfo` objects using `RaceInfo.equals()` (keyed on `raceId`), and returns the final `List<RaceInfo>`.

---

## 4. Failure Handling

- **Invalid `kaisaiId`**: `RaceListUrlBuilder` throws `ParseException`.
- **Missing Container Table**: `RaceListParser` throws `ParseException` when `div.RaceList_Data` is missing.
- **Malformed Rows**: `RaceListMapper` logs a warning and returns `null` for individual invalid links without aborting the batch crawl.
