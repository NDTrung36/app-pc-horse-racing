# race — Fixture Index

---

# Module

`com.trung.crawler.race`

---

# Purpose

This directory contains HTML fixtures for the NAR Netkeiba race detail page.

A race detail page contains the full starting table for a single race, including horse entries, jockey references, and trainer references.

Race detail URLs are discovered from the race list crawl phase.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `race-2026070101-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `race-2026070101-empty` | empty | Race page with no horse entries |
| `race-2026070101-maintenance` | maintenance | Site returns maintenance page |
| `race-2026070101-missing-table` | missing-table | Page loads but the race entry table is absent |
| `race-2026070101-malformed-row` | malformed-row | One or more entries have invalid structure |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.race.RaceParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.race.RaceParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
