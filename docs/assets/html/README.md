# HTML Fixture Assets

Version: 1.0

---

# Purpose

This directory contains all HTML fixtures used by the Horse Racing PC App.

Fixtures are permanent snapshots of real pages captured from Netkeiba.

Their primary purpose is to support deterministic parser testing and regression testing.

This directory does NOT define how fixtures are captured.

Capture procedures are documented in:

collection-guideline.md

---

# Directory Structure

```text
docs/assets/html/

calendar/
race-list/
race/
horse/
trainer/
owner/
breeder/
jockey/
```

Each folder contains fixtures for exactly one page type.

Never mix different page types in the same folder.

---

# Ownership

| Folder | Owned By | Consumed By |
|----------|------------|----------------|
| calendar | Calendar module | CalendarParser |
| race-list | Race List module | RaceListParser |
| race | Race module | RaceParser |
| horse | Horse module | HorseParser |
| trainer | Trainer module | TrainerParser |
| owner | Owner module | OwnerParser |
| breeder | Breeder module | BreederParser |
| jockey | Jockey module | JockeyParser |

---

# Fixture Lifecycle

```text
Live Website

↓

Selenium

↓

HTML Snapshot

↓

Fixture

↓

Parser Test

↓

Regression Test
```

Fixtures are immutable.

Never edit captured HTML.

If a page changes,

capture a new fixture instead.

---

# Naming Convention

```
<entity>-<business-id>-<state>.html
```

Examples

```
calendar-2026-07-full.html

horse-2024103830-full.html

trainer-05723-maintenance.html
```

State values

- full
- partial
- empty
- redirect
- maintenance
- missing-table
- malformed-row

---

# Relationship With Other Documents

Capture process

↓

collection-guideline.md

Fixture metadata

↓

manifest.schema.json

Testing strategy

↓

Testing_Guidelines.md

Parser ownership

↓

Module_Guidelines.md

Architecture

↓

Architecture_Principles.md

---

# Rules

Never

- modify captured HTML
- prettify HTML
- remove whitespace
- change encoding
- rename referenced fixtures

Always

- keep original browser output
- preserve UTF-8 encoding
- preserve final resolved URL
- capture one state per file