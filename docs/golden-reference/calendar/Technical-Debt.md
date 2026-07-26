# Technical Debt — Deferred Improvements

---

## 1. Overview

This document records all architectural and implementation improvements intentionally deferred during the freezing of the `Calendar` Golden Reference Module.

These items do NOT violate the core Golden Reference architecture or impede current functionality. They are documented here to prevent accidental premature refactoring.

---

## 2. Deferred Technical Debt Registry

### Item 1: Model / DTO Coupling (`RaceListInfo`)
- **Category**: Domain Model Layer
- **Description**: `RaceListInfo` currently serves as both the internal domain business model and the wire data transfer object (DTO).
- **Why Deferred**: Explicitly authorized by `Development_Plan_V2.md` layer definitions (`Model == DTO`). Introducing separate DTO objects and DTO mappers at this stage would violate YAGNI principles before the Spring Boot backend service is connected.
- **Risk**: Low for desktop crawling phase. Medium when backend API schemas diverge from internal crawler representations.
- **Suggested Milestone**: M3.0 (Backend Integration Phase).

---

### Item 2: Exception Context Parameter Propagation
- **Category**: Error Handling
- **Description**: `CalendarCrawlerException` inherits from `ParseException` (which supports `url` and `entityType` context attributes), but `CalendarCrawlerException` constructors currently pass `null` for these fields.
- **Why Deferred**: `CalendarParser` throws `CalendarCrawlerException` when table elements or HTML content are invalid. The calling `CalendarCrawlTask` already captures and logs target URL context at the application orchestrator level.
- **Risk**: Low. Minor omission in granular log metadata.
- **Suggested Milestone**: M2.0 (Race & Horse Module Expansion).

---

### Item 3: Documentation Cross-Reference Filename Standardisation
- **Category**: Foundation Documentation
- **Description**: Foundation documents `Module_Guidelines.md` and `Testing_Guidelines.md` reference `Architecture_Principles.md` (with an underscore), whereas the actual file name is `Architecture-Principles.md` (with a hyphen).
- **Why Deferred**: Renaming foundation documents or editing core foundation history requires project-wide document maintenance and was kept outside the scope of the Calendar module freeze.
- **Risk**: Low. All relative links within `docs/golden-reference/calendar/` are valid.
- **Suggested Milestone**: Documentation Maintenance Sprint.
