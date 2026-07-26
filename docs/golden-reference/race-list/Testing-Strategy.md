# Race List Module — Testing Strategy

---

## 1. Overview

This document specifies the testing strategy for the `Race List` module.

All tests are 100% **deterministic**, **browser-free**, and **offline**.

---

## 2. Test Pyramid & Categories

```
┌─────────────────────────────────────────────────────────────┐
│             Pipeline Tests (RaceListCrawlerTest)             │
│            Deduplication, Empty Results, Error Flow         │
├─────────────────────────────────────────────────────────────┤
│             Behavior Tests (RaceListMapperTest)             │
│       Relative/Absolute URL Resolution, Query Extraction    │
├─────────────────────────────────────────────────────────────┤
│             Fixture Tests (RaceListParserTest)              │
│       HTML Fixtures, Missing Container, Empty Links         │
├─────────────────────────────────────────────────────────────┤
│            Pure Unit Tests (RaceListUrlBuilderTest)          │
│            Parameter Validation & String Assembly           │
└─────────────────────────────────────────────────────────────┘
```

---

## 3. Detailed Category Specification

### 1. Pure Unit Tests (`RaceListUrlBuilderTest`)
- Validates query string parameter concatenation (`kaisai_id=2026300701`).
- Asserts `ParseException` on `null` or blank input.

### 2. Fixture-Based Parser Tests (`RaceListParserTest`)
- Loads HTML snapshots from `src/test/resources/com/trung/crawler/racelist/`.
- Verifies extraction of `RaceLinkNode` list from valid DOM structures.
- Verifies `ParseException` when `div.RaceList_Data` container is missing.

### 3. Behavior-Based Mapper Tests (`RaceListMapperTest`)
- Tests `RaceListMapper.map(node)` output.
- Verifies relative URL resolution (`result.html?race_id=...`, `../result.html`, `/result.html`).
- Verifies parameter extraction for `race_id`. Returns `null` if missing.

### 4. Pipeline Integration Tests (`RaceListCrawlerTest`)
- Mocks `HtmlProvider` with lambda functions (`url -> html`).
- Verifies `BaseListCrawler` filtering of `null` mapped results and deduplication keyed on `RaceInfo.raceId`.
