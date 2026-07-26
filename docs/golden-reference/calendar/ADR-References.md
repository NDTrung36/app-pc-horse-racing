# ADR References — Applied Architecture Decision Records

---

## 1. Overview

This document lists every Architecture Decision Record (ADR) applied in the design and implementation of the `Calendar` module, detailing where and how each ADR influences the code.

---

## 2. ADR Mapping Matrix

| ADR ID | Decision Title | Applied Location in Calendar Module | Implementation Impact |
|---|---|---|---|
| **ADR-001** | Parser / Mapper Separation | `CalendarParser` & `CalendarMapper` | DOM extraction (`CalendarParser` -> `CalendarLinkNode`) is strictly separated from domain transformation (`CalendarMapper` -> `RaceListInfo`). |
| **ADR-002** | Model == DTO | `RaceListInfo` | The domain model `RaceListInfo` serves as the value object passed from the crawler pipeline to task listeners. |
| **ADR-004** | Utility Classes | `UrlResolver` & `UrlPathExtractor` | Stateless helper classes are `final` with `private` constructors, static pure methods, and zero external library dependencies. |
| **ADR-005** | Frozen Core | `BaseListCrawler`, `Parser`, `Mapper`, `HtmlProvider` | `CalendarCrawler` extends frozen contract `BaseListCrawler` in `com.trung.crawler.core` without modifying framework base classes. |
| **ADR-006** | Crawler Pipeline | `CalendarCrawler.crawl()` | Enforces the standardized single-section pipeline: `URL -> Fetch -> Parse -> Map -> Deduplicate`. |
| **ADR-007** | Exception Hierarchy | `CalendarCrawlerException`, `ParseException` | Domain failures throw specific exceptions extending `CrawlerException` rather than generic runtime exceptions. |
| **ADR-008** | Thread Ownership | `CalendarCrawlTask` | `CalendarCrawlTask` implements `Runnable` and is managed asynchronously by `TaskExecutionService`. The task thread never mutates UI components directly. |
| **ADR-009** | Module Boundaries | `CalendarCrawlerFactory` & `CrawlTaskListener` | `CalendarCrawlTask` communicates through application interface `CrawlTaskListener`. UI (`MainController`) is strictly isolated from task internals. |
| **ADR-010** | Standard Library First | `UrlResolver`, `UrlPathExtractor`, `CalendarCrawlTask` | Utility logic and concurrency controls rely on standard Java packages (`java.net.URI`, `java.util.concurrent.atomic`) rather than unnecessary third-party libraries. |
