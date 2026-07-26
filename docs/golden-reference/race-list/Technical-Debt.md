# Race List Module — Technical Debt

---

## 1. Overview

This document records technical debt and deferred improvements for the `Race List` module.

---

## 2. Technical Debt Registry

### Item 1: Factory Composition Boilerplate
- **Category**: Infrastructure / Factory Layer
- **Description**: `RaceListCrawlerFactory` and `CalendarCrawlerFactory` share structural setup logic when initializing `BrowserManager`, `WaitUtil`, and `SeleniumHtmlProvider`.
- **Why Deferred**: Architectural rules prohibit introducing abstract factories or a `BaseFactory` hierarchy to maintain simple, explicit composition roots.
- **Risk**: Low. Minor code repetition across factory classes.
- **Suggested Milestone**: Infrastructure Refactoring (if factory count exceeds 8).

---

### Item 2: HTML Fixture Live Capture Replacement
- **Category**: Test Assets
- **Description**: `docs/assets/html/race-list/race-list-20260701-full.html` is currently a placeholder HTML file to be replaced when live browser captures are performed.
- **Why Deferred**: Unit tests currently run against `src/test/resources/com/trung/crawler/racelist/` offline fixtures. Live Selenium fixture capture will be executed during final integration testing.
- **Risk**: Low. Offline unit tests provide full coverage of DOM parsing logic.
- **Suggested Milestone**: Integration Phase.
