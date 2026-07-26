# Race List Module — Responsibility Matrix

---

## 1. Component Responsibilities

| Component | Class Name | Allowed Responsibilities | Forbidden Responsibilities |
|---|---|---|---|
| **Selectors** | `RaceListSelectors` | Define CSS selector strings (`TABLE`, `RACE_LINK`, `RACE_NAME`) | Element selection, DOM parsing, logic |
| **Intermediate Node** | `RaceLinkNode` | Hold raw DOM attributes (`rawHref`, `raceName`), `equals()`, `hashCode()` | URL resolution, parameter extraction, Jsoup dependency |
| **Parser** | `RaceListParser` | HTML to `List<RaceLinkNode>` parsing, Jsoup selection, throw `ParseException` when container missing | URL resolution, Selenium calls, parameter extraction |
| **Mapper** | `RaceListMapper` | Convert `RaceLinkNode` to `RaceInfo`, URL resolution via `UrlResolver`, ID extraction via `UrlPathExtractor` | Jsoup DOM manipulation, Selenium calls, network I/O |
| **URL Builder** | `RaceListUrlBuilder` | Parameterised URL construction (`kaisai_id`), validation | Network calls, HTML parsing |
| **Crawler Engine** | `RaceListCrawler` | Orchestrate pipeline (`crawlByKaisaiId`), deduplication via `BaseListCrawler` | Direct Selenium driver creation, Jsoup manipulation |
| **Composition Root** | `RaceListCrawlerFactory` | Assemble dependency graph, instantiate `SeleniumHtmlProvider`, create `WebDriver` | Business logic, HTML parsing |
| **Domain Model** | `RaceInfo` | Value model holding `raceUrl`, `raceId`, `raceName`, equality by `raceId` | Parsing, URL resolution, persistence |
