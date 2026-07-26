# Race List Module

> **Status:** Discovery Approved
>
> **Module Version:** 1.0
>
> **Implementation State:** Ready for Implementation

---

# Purpose

The Race List module is responsible for discovering all races belonging to a race day provided by the Calendar module.

This module is part of the crawler pipeline.

```
Calendar
        │
        ▼
Race List
        │
        ▼
Race
```

Its responsibility is limited to:

- parsing the Race List page
- discovering Race URLs
- producing `RaceInfo` objects

This module does **NOT**:

- crawl race detail pages
- crawl horse pages
- communicate with Backend
- perform Retrofit requests

---

# Read Before Coding

Every implementation must read the following documents **in this exact order**.

## Project Rules

1. `Development_Plan_V2.md`
2. `Working_Rules_V2.md`
3. `Architecture-Principles.md`
4. `Module_Guidelines.md`
5. `Testing_Guidelines.md`
6. `Naming_Convention.md`

---

## Architecture References

Read the Calendar Golden Reference.

```
docs/golden-reference/calendar/
```

Calendar is the canonical implementation.

Race List must mirror Calendar.

No architecture redesign is permitted.

---

## Discovery Design

Read

```
RaceList-Discovery-Design.md
```

This document is:

- Approved
- Reviewed
- Frozen

Implementation must follow it exactly.

If implementation conflicts with the Discovery Design:

Stop immediately.

Do not redesign.

Report the conflict.

---

# Implementation Workflow

Every module follows the same workflow.

```
Discovery
        │
        ▼
Discovery Review
        │
        ▼
Discovery Freeze
        │
        ▼
Implementation
        │
        ▼
Review
        │
        ▼
Refactor
        │
        ▼
Freeze
        │
        ▼
Module Completed
```

Only proceed to the next stage after the current stage has been approved.

---

# Current Module Status

| Stage | Status |
|--------|--------|
| Discovery | ✅ Completed |
| Discovery Review | ✅ Approved |
| Discovery Freeze | ✅ Frozen |
| Implementation | ⏳ Not Started |
| Review | ⏳ Pending |
| Refactor | ⏳ Pending |
| Freeze | ⏳ Pending |

---

# Expected Deliverables

Implementation should produce:

- RaceListSelectors
- RaceLinkNode
- RaceListParser
- RaceListMapper
- RaceListUrlBuilder (if required)
- RaceListCrawler
- RaceListFactory (if required)
- Parser Tests
- Mapper Tests
- Crawler Tests

No additional architecture should be introduced.

---

# Architecture Constraints

Mirror the Calendar module.

Responsibilities:

Parser

- HTML → Node only

Mapper

- Node → Model only

Crawler

- orchestration only

Selectors

- selector ownership only

Factory

- composition root only

Forbidden:

- modifying `crawler.core`
- modifying `crawler.common`
- bypassing Parser
- bypassing Mapper
- introducing new architecture
- leaking Selenium outside infrastructure
- backend communication

---

# References

## Discovery

```
RaceList-Discovery-Design.md
```

## Golden Reference

```
docs/golden-reference/calendar/
```

## Templates

```
docs/templates/module-template/
```

## Roadmap

```
docs/roadmap/
```

## ADR

```
ADR/
```

---

# Definition of Done

The module is considered complete only when:

- Discovery Design is fully implemented.
- All tests pass.
- Architecture Review passes.
- Refactor (if required) is complete.
- Module Freeze is approved.
- Documentation is synchronized with implementation.

Only then may development continue to the next module.
