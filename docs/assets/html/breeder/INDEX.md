# breeder — Fixture Index

---

# Module

`com.trung.crawler.breeder`

---

# Purpose

This directory contains HTML fixtures for the Netkeiba breeder detail page.

A breeder detail page uses the standard single-section pipeline (not composite), as defined in `Development_Plan_V2.md` §6.

Breeder IDs are discovered from horse detail pages during the crawl pipeline.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `breeder-012345-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `breeder-012345-partial` | partial | Profile present but horse listing section is absent |
| `breeder-012345-maintenance` | maintenance | Site returns maintenance page |
| `breeder-012345-missing-table` | missing-table | Page loads but a required section table is absent |
| `breeder-012345-redirect` | redirect | Request redirects before page content loads |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.breeder.BreederParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.breeder.BreederParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
