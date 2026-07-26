# Reference Architecture — Calendar Module

---

## 1. Architectural Layers

The Horse Racing PC App enforces a strict 5-tier layered architecture. The `Calendar` module exemplifies this structure:

```
┌─────────────────────────────────────────────────────────┐
│                    1. UI Layer                          │
│               MainController (JavaFX)                   │
└──────────────────────────┬──────────────────────────────┘
                           │ implements CrawlTaskListener
                           ▼
┌─────────────────────────────────────────────────────────┐
│              2. Application Task Layer                  │
│       CrawlManager ──> CalendarCrawlTask                │
└──────────────────────────┬──────────────────────────────┘
                           │ uses Composition Root
                           ▼
┌─────────────────────────────────────────────────────────┐
│              3. Composition Root Layer                  │
│                CalendarCrawlerFactory                   │
└──────────────────────────┬──────────────────────────────┘
                           │ instantiates dependency graph
                           ▼
┌─────────────────────────────────────────────────────────┐
│              4. Crawler Engine Layer                    │
│      CalendarCrawler (extends BaseListCrawler)          │
│   ├── CalendarUrlBuilder                                │
│   ├── CalendarParser (implements Parser)                │
│   └── CalendarMapper (implements Mapper)                │
└──────────────────────────┬──────────────────────────────┘
                           │ relies on infrastructure
                           ▼
┌─────────────────────────────────────────────────────────┐
│         5. Infrastructure & Utilities Layer             │
│   SeleniumHtmlProvider (implements HtmlProvider)        │
│   UrlResolver & UrlPathExtractor (Stateless Helpers)    │
└─────────────────────────────────────────────────────────┘
```

---

## 2. Layer Responsibilities

### UI Layer (`com.trung.controller`)
- Displays user inputs, status labels, progress bars, and log messages.
- Implements application abstractions (`CrawlTaskListener`) to receive thread-safe updates via `Platform.runLater()`.
- **Rule**: Contains ZERO business, crawling, URL resolving, or HTML parsing logic.

### Application Task Layer (`com.trung.task`, `com.trung.manager`)
- Manages asynchronous execution (`Runnable`, `TaskExecutionService`).
- Handles task state, input validation, progress notification, and cancellation flags.
- Enforces single-ownership resource cleanup (e.g., quitting `WebDriver` via atomic guards).
- **Rule**: Communicates exclusively through interfaces (`CrawlTaskListener`). Has no dependency on JavaFX or concrete UI classes.

### Composition Root Layer (`com.trung.factory`)
- Assembles the complete dependency graph for crawler modules.
- Creates `WebDriver` instances using `DriverFactory` and `SeleniumConfig`.
- Constructs `SeleniumHtmlProvider`, `CalendarUrlBuilder`, `CalendarParser`, `CalendarMapper`, and `CalendarCrawler`.
- **Rule**: Isolates complex graph assembly out of task and crawler classes.

### Crawler Engine Layer (`com.trung.crawler.calendar`, `com.trung.crawler.core`)
- Defines framework contracts (`BaseCrawler`, `BaseListCrawler`, `Parser`, `Mapper`, `HtmlProvider`).
- `CalendarCrawler` orchestrates the pipeline: `Fetch HTML -> Parse Nodes -> Map Models -> Build Result`.
- `CalendarParser` converts raw HTML strings into DOM nodes (`List<CalendarLinkNode>`).
- `CalendarMapper` converts DOM nodes into business models (`RaceListInfo`).
- **Rule**: Core framework (`crawler.core`) is frozen. Domain parsers and mappers are pure, stateless, single-responsibility components.

### Infrastructure & Utilities Layer (`com.trung.selenium`, `com.trung.crawler.common`)
- `SeleniumHtmlProvider` handles live browser operations (waiting for `document.readyState == 'complete'`).
- `UrlResolver` and `UrlPathExtractor` are stateless utility classes providing pure functions for URL normalization and parameter extraction.
- **Rule**: Utilities are immutable, static, and have zero external library dependencies.

---

## 3. Core Dependency Rules

1. **Unidirectional Dependencies**: High-level modules must not depend on low-level implementation details. Dependencies flow downward toward abstractions.
2. **UI Isolation**: The Application and Crawler layers must never import `javafx.*` or concrete UI controllers. Communication flows upward via callback interfaces (`CrawlTaskListener`).
3. **Frozen Core**: Framework classes in `com.trung.crawler.core` (`BaseCrawler`, `Parser`, `Mapper`, `HtmlProvider`) must remain frozen. New entity crawlers extend or implement these contracts without modification.
4. **Constructor Injection**: All dependencies are provided explicitly via constructors. Service locators and static global singletons are forbidden.
