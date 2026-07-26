# race-list — Fixture Index

---

# Module

`com.trung.crawler.race` (race list sub-pipeline)

---

# Purpose

This directory contains HTML fixtures for the NAR Netkeiba race list page.

A race list page lists all individual races scheduled for a single kaisai day.

Race list URLs are discovered from the calendar crawl phase.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `race-list-20260701-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `race-list-20260701-empty` | empty | Page loads but contains no race entries |
| `race-list-20260701-maintenance` | maintenance | Site returns maintenance page |
| `race-list-20260701-missing-table` | missing-table | Page loads but the race listing element is absent |
| `race-list-20260701-malformed-row` | malformed-row | Page loads with at least one structurally invalid row |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.race.RaceListParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.race.RaceListParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
