# trainer — Fixture Index

---

# Module

`com.trung.crawler.trainer`

---

# Purpose

This directory contains HTML fixtures for the Netkeiba trainer detail page.

A trainer detail page is a composite page containing multiple sections: profile and race history.

The parser follows the composite pipeline defined in `Development_Plan_V2.md` §6.

Trainer IDs are discovered from race entry rows or horse detail pages during the crawl pipeline.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `trainer-05723-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `trainer-05723-partial` | partial | Profile present but race history section is absent |
| `trainer-05723-maintenance` | maintenance | Site returns maintenance page |
| `trainer-05723-missing-table` | missing-table | Page loads but a required section table is absent |
| `trainer-05723-redirect` | redirect | Request redirects before page content loads |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.trainer.TrainerParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.trainer.TrainerParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
