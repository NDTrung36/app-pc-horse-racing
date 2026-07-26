# Crawler Pipeline Roadmap

---

## Table of Contents
1. [Executive Summary](#1-executive-summary)
2. [Overall Project Phases](#2-overall-project-phases)
3. [Milestone Breakdown](#3-milestone-breakdown)
4. [Phase Dependencies](#4-phase-dependencies)
5. [End-to-End Pipeline Mermaid Diagram](#5-end-to-end-pipeline-mermaid-diagram)

---

## 1. Executive Summary

This document defines the complete development roadmap for the Horse Racing PC App crawler pipeline. It establishes the sequential progression of project milestones, deliverables, freeze criteria, and inter-phase dependencies from initial foundation hardening to production release.

---

## 2. Overall Project Phases

The project is structured into 5 sequential phases:

```
┌─────────────────────────────────────────────────────────────┐
│                    Phase 1: Foundation                      │
│   Core Contracts, Utilities, Golden Reference (Calendar)    │
└──────────────────────────────┬──────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                 Phase 2: Race Discovery                     │
│               Calendar ──> Race List ──> Race               │
└──────────────────────────────┬──────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                Phase 3: Entity Crawlers                     │
│      Horse ──> Trainer ──> Owner ──> Breeder ──> Jockey     │
└──────────────────────────────┬──────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│               Phase 4: Backend Pipeline                     │
│    Retrofit DTO Wire Contracts ──> Upsert & Stub Persistence│
└──────────────────────────────┬──────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│             Phase 5: Production Hardening                   │
│   WebDriver Pool, Queue Execution, UI/UX Dashboards         │
└─────────────────────────────────────────────────────────────┘
```

### Phase 1: Foundation (M0 - M1)
- **Objective**: Freeze core architectural contracts, common utilities, exception hierarchy, fixture infrastructure, and the `Calendar` Golden Reference Module.
- **Deliverables**: Frozen `crawler.core`, `UrlResolver`, `UrlPathExtractor`, `Calendar` module (v1.0), and Canonical Module Template.
- **Freeze Criteria**: Zero modifications allowed to `crawler.core`, `Calendar`, or `crawler.common`.

### Phase 2: Race Discovery (M2.1 - M2.2)
- **Objective**: Implement race discovery modules (`Race List` and `Race Detail`) to discover scheduled races and entry rows.
- **Deliverables**: `RaceListCrawler`, `RaceDetailCrawler`, fixture packages, unit test suites.
- **Freeze Criteria**: Module freeze reports and green offline test suites.

### Phase 3: Entity Crawlers (M3 - M5)
- **Objective**: Implement detail crawlers for domain entities embedded in race entry rows and horse profiles.
- **Deliverables**: `HorseCrawler` (composite pipeline), `TrainerCrawler`, `OwnerCrawler`, `BreederCrawler`, `JockeyCrawler`.
- **Freeze Criteria**: Composite and single-section pipeline implementations verified against fixture tests.

### Phase 4: Backend Pipeline (M6)
- **Objective**: Connect crawler outputs to Spring Boot REST endpoints via Retrofit API interfaces.
- **Deliverables**: Retrofit interfaces, interceptors, error handling, backend stub-then-enrich upsert persistence.
- **Freeze Criteria**: Idempotency verified via Testcontainers tests.

### Phase 5: Production Hardening (M7)
- **Objective**: Scale execution via multi-threaded WebDriver pooling, task queue management, and JavaFX UI dashboards.
- **Deliverables**: `WebDriverPool`, `CrawlQueue`, job cancellation controls, progress dashboards.
- **Freeze Criteria**: Clean multi-threaded execution without thread leaks or race conditions.

---

## 3. Milestone Breakdown

| Milestone | Objective | Deliverables | Freeze Point | Dependencies |
|---|---|---|---|---|
| **M0** | Core Framework & Utilities | `crawler.core`, `UrlResolver`, `UrlPathExtractor`, `CrawlerException` | M0 Freeze | None |
| **M1** | Calendar Golden Reference | `Calendar` module (v1.0), fixture assets, docs, module template | M1.5 Freeze | M0 |
| **M2.1** | Race List Crawler | `RaceListCrawler`, `RaceListParser`, `RaceListMapper`, fixtures | M2.1 Freeze | M1 |
| **M2.2** | Race Detail Crawler | `RaceCrawler`, `RaceParser`, `RaceMapper`, fixtures | M2.2 Freeze | M2.1 |
| **M3** | Horse Detail Crawler | `HorseCrawler` (composite pipeline: profile, pedigree, history) | M3 Freeze | M2.2 |
| **M4** | Trainer / Owner / Jockey | `TrainerCrawler`, `OwnerCrawler`, `JockeyCrawler` | M4 Freeze | M3 |
| **M5** | Breeder Crawler | `BreederCrawler` (single-section profile) | M5 Freeze | M3 |
| **M6** | Backend & Retrofit | Retrofit interfaces, REST client, backend stub-upsert persistence | M6 Freeze | M1–M5 |
| **M7** | Production Hardening & UI | `WebDriverPool`, `CrawlQueue`, JavaFX batch controls | Production Release | M6 |

---

## 4. Phase Dependencies

```
[M0: Core/Common] ──> [M1: Calendar Reference]
                              │
                              ▼
                      [M2.1: Race List]
                              │
                              ▼
                      [M2.2: Race Detail]
                              │
                              ▼
                      [M3: Horse Detail]
                              │
             ┌────────────────┼────────────────┐
             ▼                ▼                ▼
     [M4: Trainer]     [M4: Owner/Jockey]   [M5: Breeder]
             │                │                │
             └────────────────┼────────────────┘
                              ▼
                      [M6: Backend & Retrofit]
                              │
                              ▼
                      [M7: Production Hardening]
```

---

## 5. End-to-End Pipeline Mermaid Diagram

```mermaid
flowchart TD
    subgraph DiscoveryPhase["Phase 2: Race Discovery"]
        Calendar["Calendar Module (M1)"] -->|Discovers Race List URLs| RaceList["Race List Module (M2.1)"]
        RaceList -->|Discovers Race Detail URLs| Race["Race Detail Module (M2.2)"]
    end

    subgraph EntityPhase["Phase 3: Entity Crawlers"]
        Race -->|Extracts Horse IDs| Horse["Horse Module (M3)"]
        Race -->|Extracts Jockey IDs| Jockey["Jockey Module (M4)"]
        Race -->|Extracts Trainer IDs| Trainer["Trainer Module (M4)"]
        Horse -->|Extracts Owner IDs| Owner["Owner Module (M4)"]
        Horse -->|Extracts Breeder IDs| Breeder["Breeder Module (M5)"]
    end

    subgraph IntegrationPhase["Phase 4 & 5: Backend & Hardening"]
        Horse -->|Domain Models| Retrofit["Retrofit API Client (M6)"]
        Jockey -->|Domain Models| Retrofit
        Trainer -->|Domain Models| Retrofit
        Owner -->|Domain Models| Retrofit
        Breeder -->|Domain Models| Retrofit
        Race -->|Domain Models| Retrofit
        
        Retrofit -->|HTTP REST| Backend["Spring Boot Backend"]
        Backend -->|Stub-Then-Enrich Upsert| Database[(MySQL DB)]
    end
```
