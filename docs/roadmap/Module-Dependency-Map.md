# Module Dependency Map

---

## Table of Contents
1. [Overview](#1-overview)
2. [Module Specifications](#2-module-specifications)
3. [Allowed & Forbidden Dependency Directions](#3-allowed--forbidden-dependency-directions)
4. [Mermaid Dependency Graph](#4-mermaid-dependency-graph)
5. [Architecture Rules](#5-architecture-rules)

---

## 1. Overview

This document specifies the exact dependency map, consumption relationships, inputs, outputs, and architectural boundaries for every module in the Horse Racing PC App.

---

## 2. Module Specifications

### 1. Calendar Module (`com.trung.crawler.calendar`)
- **Purpose**: Discovers race list URLs for a target year and month.
- **Input**: `year` (int), `month` (int).
- **Output**: `List<RaceListInfo>`.
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: `Race List` module.
- **Current Status**: **Frozen (v1.0)**.

---

### 2. Race List Module (`com.trung.crawler.racelist`)
- **Purpose**: Crawls race list pages (`kaisai_id`) to discover individual race detail URLs.
- **Input**: `raceListUrl` (String), `kaisaiId` (String).
- **Output**: `List<RaceSummaryInfo>`.
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: `Race` detail module.
- **Current Status**: Planned (M2.1).

---

### 3. Race Detail Module (`com.trung.crawler.race`)
- **Purpose**: Crawls race detail pages (`race_id`) to extract race starting tables, horse entries, jockey references, and trainer references.
- **Input**: `raceUrl` (String), `raceId` (String).
- **Output**: `RaceDetailInfo` (including entry rows with `horse_id`, `jockey_id`, `trainer_id`).
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: `Horse`, `Jockey`, `Trainer` detail crawlers.
- **Current Status**: Planned (M2.2).

---

### 4. Horse Detail Module (`com.trung.crawler.horse`)
- **Purpose**: Crawls composite horse detail pages (`horse_id`) to extract horse profile, pedigree bloodline, and race history rows. Discovers `owner_id` and `breeder_id`.
- **Input**: `horseId` (String) / `horseUrl` (String).
- **Output**: `HorseInfo` (composite entity model).
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: `Owner`, `Breeder` crawlers, Retrofit API client.
- **Current Status**: Planned (M3 - Composite Pipeline).

---

### 5. Trainer Detail Module (`com.trung.crawler.trainer`)
- **Purpose**: Crawls trainer profile pages (`trainer_id`) to extract trainer details and stable affiliation.
- **Input**: `trainerId` (String) / `trainerUrl` (String).
- **Output**: `TrainerInfo`.
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: Retrofit API client.
- **Current Status**: Planned (M4).

---

### 6. Owner Detail Module (`com.trung.crawler.owner`)
- **Purpose**: Crawls owner profile pages (`owner_id`) to extract owner details and associated horse lists.
- **Input**: `ownerId` (String) / `ownerUrl` (String).
- **Output**: `OwnerInfo`.
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: Retrofit API client.
- **Current Status**: Planned (M4).

---

### 7. Breeder Module (`com.trung.crawler.breeder`)
- **Purpose**: Crawls breeder profile pages (`breeder_id`) to extract breeder farm details.
- **Input**: `breederId` (String) / `breederUrl` (String).
- **Output**: `BreederInfo`.
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: Retrofit API client.
- **Current Status**: Planned (M5).

---

### 8. Jockey Detail Module (`com.trung.crawler.jockey`)
- **Purpose**: Crawls jockey profile pages (`jockey_id`) to extract jockey license details and performance history.
- **Input**: `jockeyId` (String) / `jockeyUrl` (String).
- **Output**: `JockeyInfo`.
- **Dependencies**: `crawler.core`, `crawler.common`, `SeleniumHtmlProvider`.
- **Consumers**: Retrofit API client.
- **Current Status**: Planned (M4).

---

## 3. Allowed & Forbidden Dependency Directions

### Allowed Dependencies
- **Domain Modules -> Core Framework**: `com.trung.crawler.<domain>` -> `com.trung.crawler.core`
- **Domain Modules -> Common Utilities**: `com.trung.crawler.<domain>` -> `com.trung.crawler.common`
- **Application Tasks -> Composition Roots**: `com.trung.task` -> `com.trung.factory`
- **Composition Roots -> Infrastructure & Crawler Engines**: `com.trung.factory` -> `com.trung.selenium`, `com.trung.crawler.<domain>`
- **UI -> Task Listener Abstractions**: `com.trung.controller` -> `com.trung.task.CrawlTaskListener`

### Forbidden Dependencies
- **Sibling Crawler -> Sibling Crawler**: `com.trung.crawler.horse` MUST NOT import `com.trung.crawler.calendar` or `com.trung.crawler.race`. Modules are completely decoupled siblings.
- **Crawler Engine -> UI / JavaFX**: Crawlers must NEVER import `javafx.*` or `com.trung.controller.*`.
- **Parser -> Mapper**: Parsers must NEVER call Mappers.
- **Mapper -> Jsoup**: Mappers must NEVER touch DOM elements or Jsoup.
- **Crawler -> Database / JDBC**: Crawlers must NEVER access MySQL or JDBC directly.

---

## 4. Mermaid Dependency Graph

```mermaid
graph TD
    classDef ui fill:#e1f5fe,stroke:#0288d1,stroke-width:2px;
    classDef task fill:#f3e5f5,stroke:#7b1fa2,stroke-width:2px;
    classDef factory fill:#fff3e0,stroke:#f57c00,stroke-width:2px;
    classDef core fill:#e8f5e9,stroke:#388e3c,stroke-width:2px;
    classDef domain fill:#fbe9e7,stroke:#d84315,stroke-width:2px;
    classDef common fill:#fffde7,stroke:#fbc02d,stroke-width:2px;

    UI[MainController]:::ui -->|implements| Listener[CrawlTaskListener]:::task
    UI:::ui -->|uses| TaskMgr[CrawlManager]:::task

    TaskMgr:::task -->|uses| Factory[CalendarCrawlerFactory / DomainFactories]:::factory
    TaskMgr:::task -->|submits| Task[CalendarCrawlTask / DomainCrawlTasks]:::task

    Task:::task -->|invokes| CrawlerEngine[CalendarCrawler / DomainCrawlers]:::domain
    Factory:::factory -->|creates| CrawlerEngine:::domain

    CrawlerEngine:::domain -->|extends| Core[crawler.core - BaseCrawler/Parser/Mapper]:::core
    CrawlerEngine:::domain -->|uses| Common[crawler.common - UrlResolver/UrlPathExtractor]:::common
```

---

## 5. Architecture Rules

What a module is **NOT allowed** to depend on:

1. **No Hardware/OS-Specific State**: Modules must rely on `SeleniumConfig` and `WebDriverManager` abstractions.
2. **No Direct Database Access**: Persistence is owned 100% by the Spring Boot backend via Retrofit APIs.
3. **No Direct Cross-Module Imports**: Crawler packages communicate solely by passing value models (`RaceListInfo`, `HorseInfo`) through application tasks or discovery queues.
