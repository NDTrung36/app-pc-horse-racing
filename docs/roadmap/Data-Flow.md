# System Data Flow Specification

---

## Table of Contents
1. [Overview](#1-overview)
2. [Business Data Flow Sequence](#2-business-data-flow-sequence)
3. [Stage-by-Stage Data Flow Specification](#3-stage-by-stage-data-flow-specification)
4. [Normal Flow](#4-normal-flow)
5. [Error Handling & Boundary Propagation Flow](#5-error-handling--boundary-propagation-flow)
6. [Retry & Recovery Flow](#6-retry--recovery-flow)
7. [Future Extension Points & Seams](#7-future-extension-points--seams)

---

## 1. Overview

This document specifies how data moves through the complete Horse Racing PC App ecosystem, from discovery on external racing web pages down to MySQL persistence.

---

## 2. Business Data Flow Sequence

```
Calendar Module (NAR Calendar Page)
   │
   ▼ (Discovers kaisai_id URLs)
Race List Module (Race List Page)
   │
   ▼ (Discovers race_id URLs)
Race Detail Module (Race Starting Table Page)
   │
   ├──────> Discovers horse_id ─────> Horse Detail Module (Profile, Pedigree, History)
   │                                       │
   │                                       ├──────> Discovers owner_id ───> Owner Module
   │                                       └──────> Discovers breeder_id ──> Breeder Module
   │
   ├──────> Discovers trainer_id ───> Trainer Module
   └──────> Discovers jockey_id ────> Jockey Module
   │
   ▼ (Domain Entity Models)
DTO Wire Contracts (Model == DTO)
   │
   ▼ (Retrofit HTTP REST Client)
Spring Boot Backend API Controller
   │
   ▼ (Service Layer - Stub-Then-Enrich Upsert)
MySQL Database (Foreign Key Referential Integrity)
```

---

## 3. Stage-by-Stage Data Flow Specification

### Stage 1: Calendar Discovery
- **Input**: Year (int), Month (int).
- **Processing**: `CalendarCrawlerFactory` builds `CalendarCrawler`. `SeleniumHtmlProvider` fetches HTML. `CalendarParser` extracts `CalendarLinkNode` elements. `CalendarMapper` resolves absolute URLs and extracts `kaisai_id`.
- **Output**: `List<RaceListInfo>` (containing `raceListUrl`, `kaisaiId`, `racetrackName`).
- **Failure Handling**: Throws `CalendarCrawlerException` if table is missing or empty. Application task catches exception and notifies UI listener.
- **Owner Component**: `CalendarCrawler` (`com.trung.crawler.calendar`).
- **Data Contract**: `RaceListInfo`.

---

### Stage 2: Race List Discovery
- **Input**: `RaceListInfo.raceListUrl`.
- **Processing**: `RaceListCrawler` fetches list page, parses individual race links, and extracts `race_id` query parameters.
- **Output**: `List<RaceSummaryInfo>` (containing `raceUrl`, `raceId`, `raceNumber`, `raceName`).
- **Failure Handling**: Logged and skipped per invalid row.
- **Owner Component**: `RaceListCrawler` (`com.trung.crawler.racelist`).
- **Data Contract**: `RaceSummaryInfo`.

---

### Stage 3: Race Detail & Entity ID Discovery
- **Input**: `RaceSummaryInfo.raceUrl`.
- **Processing**: `RaceCrawler` parses starting table. Extracts race metadata and horse entry rows containing `horse_id`, `jockey_id`, and `trainer_id` path/query parameters.
- **Output**: `RaceDetailInfo` containing entry row DTOs.
- **Failure Handling**: Partial row parse errors log warnings and continue parsing remaining rows.
- **Owner Component**: `RaceCrawler` (`com.trung.crawler.race`).
- **Data Contract**: `RaceDetailInfo`.

---

### Stage 4: Composite Entity Extraction (Horse / Trainer / Owner / Jockey / Breeder)
- **Input**: Discovered Entity IDs (`horse_id`, `trainer_id`, `owner_id`, `breeder_id`, `jockey_id`).
- **Processing**: Composite crawlers (`HorseCrawler`, `TrainerCrawler`, `OwnerCrawler`, `JockeyCrawler`) execute single fetch via `HtmlProvider`, parse heterogeneous section nodes, pattern-match partial models in Mapper, and fold partials in `buildResult()`.
- **Output**: Domain Entity Models (`HorseInfo`, `TrainerInfo`, `OwnerInfo`, `BreederInfo`, `JockeyInfo`).
- **Failure Handling**: Section parsing failures populate available partials without aborting the entire entity build.
- **Owner Component**: Domain Crawler Engines (`com.trung.crawler.<domain>`).
- **Data Contract**: Domain Value Models.

---

### Stage 5: Retrofit Serialization & Wire Transfer
- **Input**: Domain Entity Models.
- **Processing**: Retrofit API interfaces serialize models to JSON payload and send HTTP POST/PUT requests to Spring Boot REST endpoints.
- **Output**: HTTP 200 OK Response DTO or Exception.
- **Failure Handling**:
  - HTTP 4xx/5xx -> `BackendApiException` (status code + response body attached).
  - IOException -> `BackendUnavailableException` (triggers exponential backoff retry).
- **Owner Component**: `com.trung.retrofit.api` / `RetrofitClient`.
- **Data Contract**: Retrofit API Interfaces.

---

### Stage 6: Backend Persistence (Stub-Then-Enrich Upsert)
- **Input**: REST JSON Payloads.
- **Processing**:
  - Discovery order and persistence order differ.
  - If a received entity (e.g. `Horse`) references a missing foreign key dependency (e.g. `breeder_id`), the backend Service layer writes a minimal **stub row** inside the same transaction.
  - When the actual `Breeder` payload arrives later, the backend enriches the stub row.
- **Output**: Persisted MySQL records with referential integrity.
- **Failure Handling**: Transaction rollback and unique constraint violation response.
- **Owner Component**: Spring Boot Service Layer & MySQL.
- **Data Contract**: Backend Entities & MySQL Schemas.

---

## 4. Normal Flow

```mermaid
sequenceDiagram
    autonumber
    participant UI as MainController (JavaFX)
    participant Task as CalendarCrawlTask
    participant Factory as CalendarCrawlerFactory
    participant Engine as CalendarCrawler
    participant Provider as SeleniumHtmlProvider
    participant Parser as CalendarParser
    participant Mapper as CalendarMapper

    UI->>Task: startCrawling(year, month)
    Task->>Factory: createDriver() & createCalendarCrawler()
    Task->>Engine: crawl(year, month)
    Engine->>Provider: getHtml(url)
    Provider-->>Engine: raw HTML string
    Engine->>Parser: parse(html)
    Parser-->>Engine: List<CalendarLinkNode>
    Engine->>Mapper: map(node) per item
    Mapper-->>Engine: RaceListInfo
    Engine-->>Task: List<RaceListInfo>
    Task->>UI: updateProgress(1.0) & updateStatus("Completed")
```

---

## 5. Error Handling & Boundary Propagation Flow

1. **Parser Level**: Missing required DOM elements throw `ParseException` subclasses (e.g. `CalendarCrawlerException`).
2. **Crawler Level**: `BaseCrawler` catches mapper failures per node, logging errors without corrupting successfully mapped items.
3. **Task Level**: `CalendarCrawlTask` catches unhandled runtime exceptions, updates UI status to `"Error"`, logs error message, and executes `closeDriver()` in `finally`.
4. **Backend Level**: Network failures throw `BackendUnavailableException`, triggering exponential backoff retries.

---

## 6. Retry & Recovery Flow

- **Transient Page Load Failures**: Handled via `SeleniumHtmlProvider` waiting for `document.readyState == 'complete'` up to configured page load timeout (`SeleniumConfig`).
- **Network Glitches**: `RetryingHtmlProvider` decorator wraps `HtmlProvider` to retry failed HTTP requests up to max configured retries before throwing `HtmlFetchException`.

---

## 7. Future Extension Points & Seams

1. **DTO Separation Seam**: Domain models currently double as DTOs (`Model == DTO`). Retrofit API interfaces are isolated in `com.trung.retrofit.api`. If backend DTO schemas diverge in the future, a dedicated `dto` package and converter layer can be added without modifying `crawler.*` packages.
2. **Multi-Threaded Execution Seam**: `CalendarCrawlerFactory` and `DriverFactory` enable independent `WebDriver` instantiation, allowing `Task Execution Service` to pool worker threads (`WebDriverPool`) for parallel domain crawling.
