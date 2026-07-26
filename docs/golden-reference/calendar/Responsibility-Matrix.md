# Responsibility Matrix — Calendar Module

---

## 1. Class Responsibility Definition

This matrix defines the exact boundaries, forbidden responsibilities, dependencies, and architectural rules for every class involved in the `Calendar` module.

---

## 2. Matrix Table

| Class / Interface | Responsibility | Forbidden Responsibilities | Dependencies | Architectural Notes |
|---|---|---|---|---|
| **`MainController`** | Receives user UI interactions, manages JavaFX view state, implements `CrawlTaskListener` to display progress/logs. | Cannot contain crawler logic, URL building, DOM parsing, or direct threading. | `CrawlManager`, JavaFX controls | Isolated in UI layer. Methods use `Platform.runLater()`. |
| **`CrawlTaskListener`** *(Interface)* | Defines callback contract for task progress, status, logging, and completion. | Must not contain method implementations or UI framework imports. | None | Application abstraction layer. Enables headless testing. |
| **`CrawlManager`** | Coordinates lifecycle of crawl tasks. Bridges UI and task execution service. | Cannot contain Selenium setup, HTML parsing, or business rules. | `MainController`, `TaskExecutionService`, `CalendarCrawlerFactory` | Application manager. Delegates graph creation to factory. |
| **`CalendarCrawlerFactory`** | Composition Root for assembling `CalendarCrawler` dependency graph and `WebDriver`. | Cannot execute crawls, store state, or update UI. | `DriverFactory`, `SeleniumConfig`, `BrowserManager`, `WaitUtil`, `SeleniumHtmlProvider`, `CalendarUrlBuilder`, `CalendarParser`, `CalendarMapper`, `CalendarCrawler` | Dedicated composition root. Centralizes object creation. |
| **`CalendarCrawlTask`** | Application orchestrator. Manages thread execution, input parsing, progress, cancellation, and driver cleanup. | Cannot instantiate Selenium objects, parsers, mappers, or depend on JavaFX. | `CalendarCrawler`, `WebDriver`, `CrawlTaskListener` | Uses `AtomicBoolean` for idempotent, single-owner driver shutdown. |
| **`CalendarCrawler`** | Coordinates the calendar crawl pipeline (`Fetch -> Parse -> Map -> Deduplicate`). | Cannot manage threads, interact with UI, or contain network/Selenium logic directly. | `HtmlProvider`, `CalendarUrlBuilder`, `Parser<CalendarLinkNode>`, `Mapper<CalendarLinkNode, RaceListInfo>` | Extends `BaseListCrawler<D, M>`. Business crawler engine. |
| **`CalendarUrlBuilder`** | Builds valid, parameterised NAR calendar URLs (`?year=X&month=Y`). | Cannot fetch HTML, parse DOM, or validate network connectivity. | None | Pure utility helper inside calendar module. |
| **`CalendarSelectors`** | Declares CSS selectors used for calendar HTML parsing. | Cannot contain methods, state, or execution logic. | None | Package-private constant class. |
| **`CalendarParser`** | Converts raw HTML string into `List<CalendarLinkNode>`. | Cannot map to domain models, resolve absolute URLs, fetch HTML, or retry. | Jsoup, `CalendarSelectors`, `CalendarLinkNode`, `CalendarCrawlerException` | Implements `Parser<CalendarLinkNode>`. Pure DOM parser. |
| **`CalendarMapper`** | Converts `CalendarLinkNode` into `RaceListInfo` business model. | Cannot use Jsoup, touch network, parse HTML, or retry. | `UrlResolver`, `UrlPathExtractor`, `CalendarLinkNode`, `RaceListInfo` | Implements `Mapper<CalendarLinkNode, RaceListInfo>`. |
| **`CalendarLinkNode`** | Intermediate DOM parsing node holding raw `href` and `jyoName`. | Cannot contain methods other than getters/setters, `equals`, `hashCode`, `toString`. | None | Pure immutable value object. |
| **`RaceListInfo`** | Domain business model representing a discovered race list URL, kaisai ID, and racetrack name. | Cannot contain business logic, persistence, or network methods. | None | Core domain value model. |
| **`UrlResolver`** | Stateless utility for resolving relative paths and normalizing URLs. | Cannot instantiate state, validate domain logic, or call network. | Standard `java.net.URI` | `com.trung.crawler.common` static utility. |
| **`UrlPathExtractor`** | Stateless utility for extracting query parameters and path segments. | Cannot resolve base URLs, parse HTML, or hold state. | Standard `java.net.URI` | `com.trung.crawler.common` static utility. |
| **`SeleniumHtmlProvider`**| Acquires raw HTML from live browser using Selenium WebDriver. | Cannot parse DOM, map models, or handle retries. | `WebDriver`, `BrowserManager`, `WaitUtil` | Implements `HtmlProvider`. Infrastructure provider. |
