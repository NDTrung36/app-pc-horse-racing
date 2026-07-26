# horse — Fixture Index

---

# Module

`com.trung.crawler.horse`

---

# Purpose

This directory contains HTML fixtures for the Netkeiba horse detail page.

A horse detail page is a composite page containing multiple structurally different sections: profile, pedigree, and race history.

The parser follows the composite pipeline defined in `Development_Plan_V2.md` §6.

Horse IDs are discovered from race entry rows during the race detail crawl phase.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `horse-2024103830-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `horse-2024103830-partial` | partial | Profile present but pedigree or race history section is missing |
| `horse-2024103830-maintenance` | maintenance | Site returns maintenance page |
| `horse-2024103830-missing-table` | missing-table | Page loads but a required section table is absent |
| `horse-2024103830-redirect` | redirect | Request redirects before page content loads |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.horse.HorseParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.horse.HorseParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
