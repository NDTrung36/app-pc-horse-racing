# Dependency Diagram — Calendar Module

---

## 1. Structural Dependency Graph

The diagram below illustrates the exact allowed dependency relationships within the system when executing the `Calendar` crawler module:

```mermaid
graph TD
    classDef ui fill:#e1f5fe,stroke:#0288d1,stroke-width:2px;
    classDef app fill:#f3e5f5,stroke:#7b1fa2,stroke-width:2px;
    classDef factory fill:#fff3e0,stroke:#f57c00,stroke-width:2px;
    classDef crawler fill:#e8f5e9,stroke:#388e3c,stroke-width:2px;
    classDef common fill:#fffde7,stroke:#fbc02d,stroke-width:2px;
    classDef model fill:#fbe9e7,stroke:#d84315,stroke-width:2px;

    MainController:::ui -->|implements| CrawlTaskListener:::app
    MainController:::ui -->|instantiates| CrawlManager:::app
    
    CrawlManager:::app -->|uses| CalendarCrawlerFactory:::factory
    CrawlManager:::app -->|creates| CalendarCrawlTask:::app
    
    CalendarCrawlerFactory:::factory -->|creates| CalendarCrawler:::crawler
    CalendarCrawlerFactory:::factory -->|creates| SeleniumHtmlProvider:::common
    CalendarCrawlerFactory:::factory -->|creates| CalendarParser:::crawler
    CalendarCrawlerFactory:::factory -->|creates| CalendarMapper:::crawler

    CalendarCrawlTask:::app -->|invokes| CalendarCrawler:::crawler
    CalendarCrawlTask:::app -->|reports progress to| CrawlTaskListener:::app
    
    CalendarCrawler:::crawler -->|uses| CalendarUrlBuilder:::crawler
    CalendarCrawler:::crawler -->|fetches html| SeleniumHtmlProvider:::common
    CalendarCrawler:::crawler -->|parses nodes| CalendarParser:::crawler
    CalendarCrawler:::crawler -->|maps items| CalendarMapper:::crawler

    CalendarParser:::crawler -->|selects elements via| CalendarSelectors:::crawler
    CalendarParser:::crawler -->|returns| CalendarLinkNode:::crawler

    CalendarMapper:::crawler -->|uses| UrlResolver:::common
    CalendarMapper:::crawler -->|uses| UrlPathExtractor:::common
    CalendarMapper:::crawler -->|maps node| CalendarLinkNode:::crawler
    CalendarMapper:::crawler -->|returns| RaceListInfo:::model
```

---

## 2. Dependency Rationale & Boundary Rules

### 1. `MainController -> CrawlTaskListener`
- **Why**: `MainController` implements `CrawlTaskListener`. This allows `CalendarCrawlTask` to report status, progress, and logs back to the UI without depending on JavaFX or concrete UI classes.
- **Rule**: `CalendarCrawlTask` must NEVER import `MainController` or `javafx.*`.

### 2. `CrawlManager -> CalendarCrawlerFactory`
- **Why**: `CrawlManager` delegates dependency graph construction to `CalendarCrawlerFactory` (Composition Root).
- **Rule**: `CrawlManager` must not construct `SeleniumHtmlProvider`, `WebDriver`, `CalendarParser`, or `CalendarMapper` directly.

### 3. `CalendarCrawlTask -> CalendarCrawler`
- **Why**: `CalendarCrawlTask` orchestrates thread execution and invokes `CalendarCrawler.crawl(year, month)`.
- **Rule**: `CalendarCrawlTask` receives `CalendarCrawler` via constructor injection. It does NOT assemble the crawler pipeline.

### 4. `CalendarCrawler -> BaseListCrawler`
- **Why**: `CalendarCrawler` inherits generic list-crawling lifecycle management (`fetch -> parse -> map -> deduplicate`).
- **Rule**: `BaseListCrawler` is in `com.trung.crawler.core` and is frozen.

### 5. `CalendarMapper -> UrlResolver & UrlPathExtractor`
- **Why**: `CalendarMapper` normalizes relative links and extracts `kaisai_id` query parameters using pure, stateless utility functions.
- **Rule**: `CalendarMapper` must never perform DOM traversal or network calls.

### 6. Forbidden Dependency Directions
- **`Parser -> Mapper`**: FORBIDDEN. Parsers convert HTML into DOM nodes only.
- **`Mapper -> Jsoup`**: FORBIDDEN. Mappers handle object mapping only, not DOM parsing.
- **`Crawler -> JavaFX`**: FORBIDDEN. Crawler engine must remain 100% headless and framework-agnostic.
- **`Common -> Backend/Database`**: FORBIDDEN. Utilities are pure stateless functions with zero external dependencies.
