# Race List Discovery Design

**Status:** APPROVED (Discovery Frozen)

---

# 1. Purpose

## Objective

Implement the Race List crawler module that extends the Calendar Golden Reference architecture.

The Race List module is responsible for:

- Crawling a Race List page discovered from the Calendar module.
- Extracting every race held on that race day.
- Producing a collection of Race entries for downstream modules.
- Serving as the discovery stage before Race Detail crawling.

This module performs **discovery only**.

It does **not** crawl race details.

It does **not** crawl horse pages.

It does **not** communicate with the backend.

---

# 2. Source URLs

## Input

Calendar module produces:

```
https://nar.netkeiba.com/top/race_list.html?kaisai_date=20260701&kaisai_id=2026300701
```

## Output

Race URLs discovered from the Race List page, for example:

```
https://nar.netkeiba.com/race/result.html?race_id=202630070101
```

Each Race URL becomes one input for the Race module.

---

# 3. Business Analysis

## Responsibility

Race List is a discovery module.

Its responsibility is limited to:

Race List Page

↓

Discover Race URLs

↓

Build RaceInfo objects

↓

Return list

No business validation.

No persistence.

No Retrofit.

No backend communication.

---

## Input

RaceListInfo

Provided by Calendar module.

Contains:

- kaisaiId
- raceListUrl
- racetrackName

---

## Output

List<RaceInfo>

Each RaceInfo represents one race on the race day.

---

## Dependency

Previous module:

Calendar

Next module:

Race

---

# 4. DOM Analysis

The DOM structure is defined by the approved Discovery Review.

Implementation must follow the frozen selector definitions.

No selector invention is permitted during implementation.

If the actual HTML differs from the frozen discovery, implementation must stop and request a Discovery update.

---

# 5. Data Contract

RaceInfo is the output model.

Business key:

```
raceId
```

Expected fields:

- raceId
- raceUrl

Additional fields may be introduced only through an approved Discovery revision.

No backend DTOs are introduced in this module.

---

# 6. Parser Strategy

Pipeline:

```
HTML
    ↓
RaceListParser
    ↓
List<RaceLinkNode>
    ↓
RaceListMapper
    ↓
List<RaceInfo>
```

Responsibilities:

Parser

- Parse HTML only.
- Extract DOM information.
- Produce RaceLinkNode.

Mapper

- Resolve URLs.
- Extract raceId.
- Create RaceInfo.

Crawler

- Orchestrate pipeline.
- Perform deduplication.
- Return final list.

---

# 7. Testing Strategy

The module follows the Calendar Golden Reference testing strategy.

Required tests:

## Parser

Fixture-based tests.

Must include:

- valid page
- empty page
- missing container
- malformed HTML

## Mapper

Behavior tests.

Must include:

- absolute URL
- relative URL
- missing raceId
- invalid href
- null href
- blank href

## Crawler

Pipeline tests.

Must include:

- normal discovery
- duplicate races
- empty page
- parser failure

All tests must be:

- deterministic
- offline
- browser-free

---

# 8. Architecture Decision

This module SHALL mirror the Calendar Golden Reference.

The following architecture is mandatory:

```
RaceListSelectors

↓

RaceListParser

↓

RaceListMapper

↓

RaceListCrawler

↓

BaseListCrawler
```

The following are prohibited:

- modifying crawler.core
- modifying crawler.common
- bypassing Parser
- bypassing Mapper
- Selenium usage inside Parser
- Jsoup usage inside Mapper
- backend communication
- Retrofit integration

No architecture deviation is permitted without an Architecture Review.

---

# References

## Golden Reference

```
docs/golden-reference/calendar/
```

## Working Rules

```
Working_Rules_V2.md
```

## Development Plan

```
Development_Plan_V2.md
```

## Canonical Template

```
docs/templates/module-template/
```

---

# Freeze Status

Discovery Review

✅ Approved

Business Analysis

✅ Approved

Architecture

✅ Approved

Testing Strategy

✅ Approved

Ready for Implementation

✅ Yes

Discovery Version

```
1.0
```
