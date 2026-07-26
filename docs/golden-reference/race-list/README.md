# Race List Module — Golden Reference Documentation

Version: 1.0 (Frozen)  
Status: Official Project Golden Reference  

---

## Purpose

The `Race List` module is the official **Golden Reference Implementation** for race day discovery crawling in the Horse Racing PC App.

It extends and mirrors the `Calendar` Golden Reference architecture, demonstrating single-section list crawling for individual race day listings (`kaisai_id`). It extracts `RaceInfo` objects (containing `race_id` and `raceUrl`) for downstream `Race` detail crawlers.

---

## Directory Overview

This documentation package contains 11 authoritative reference documents:

| Document | Purpose |
|---|---|
| [README.md](README.md) | Entry point, module overview, and reading order |
| [Freeze-Report.md](Freeze-Report.md) | Official milestone freeze decision, scope, and audit results |
| [Technical-Debt.md](Technical-Debt.md) | Registry of recorded technical debt and risk analysis |
| [Reference-Architecture.md](Reference-Architecture.md) | High-level system architecture, layer boundaries, and core design principles |
| [Execution-Flow.md](Execution-Flow.md) | Detailed step-by-step normal, error, and cancellation flows |
| [Responsibility-Matrix.md](Responsibility-Matrix.md) | Class-by-class definition of allowed, forbidden, and context responsibilities |
| [Dependency-Diagram.md](Dependency-Diagram.md) | Structural dependency graph and direction rules |
| [Extension-Guide.md](Extension-Guide.md) | Step-by-step instructions for implementing discovery modules using Race List as a reference |
| [Review-Checklist.md](Review-Checklist.md) | Code review checklist for auditing race discovery pull requests |
| [Testing-Strategy.md](Testing-Strategy.md) | Testing methodology covering unit, fixture, behavior, and pipeline tests |
| [ADR-References.md](ADR-References.md) | Mapping of Architecture Decision Records (ADR-001 through ADR-010) to the implementation |

---

## Suggested Reading Order

For developers implementing subsequent discovery modules or auditing pull requests:

1. **[README.md](README.md)** — Understand the scope and structure of the Race List Golden Reference.
2. **[Freeze-Report.md](Freeze-Report.md)** — Review the official freeze report and scope limits.
3. **[Reference-Architecture.md](Reference-Architecture.md)** — Understand the project's layered architecture and boundary rules.
4. **[Execution-Flow.md](Execution-Flow.md)** — Trace how data and control flow through the Race List discovery pipeline.
5. **[Responsibility-Matrix.md](Responsibility-Matrix.md)** — Learn what each component is allowed and forbidden to do.
6. **[Dependency-Diagram.md](Dependency-Diagram.md)** — Verify allowed dependency directions.
7. **[Testing-Strategy.md](Testing-Strategy.md)** — Learn how unit, fixture, and behavior tests are constructed.
8. **[Extension-Guide.md](Extension-Guide.md)** — Follow step-by-step instructions for discovery crawlers.
9. **[Review-Checklist.md](Review-Checklist.md)** — Audit code against Golden Reference standards.
10. **[ADR-References.md](ADR-References.md)** — Understand the architectural rationale behind design decisions.
11. **[Technical-Debt.md](Technical-Debt.md)** — Check recorded technical debt.
