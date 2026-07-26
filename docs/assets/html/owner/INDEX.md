# owner — Fixture Index

---

# Module

`com.trung.crawler.owner`

---

# Purpose

This directory contains HTML fixtures for the Netkeiba owner detail page.

An owner detail page is a composite page containing multiple sections: profile and associated horses.

The parser follows the composite pipeline defined in `Development_Plan_V2.md` §6.

Owner IDs are discovered from horse detail pages during the crawl pipeline.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `owner-099031-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `owner-099031-partial` | partial | Profile present but horse listing section is absent |
| `owner-099031-maintenance` | maintenance | Site returns maintenance page |
| `owner-099031-missing-table` | missing-table | Page loads but a required section table is absent |
| `owner-099031-redirect` | redirect | Request redirects before page content loads |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.owner.OwnerParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.owner.OwnerParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
