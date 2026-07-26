# jockey — Fixture Index

---

# Module

`com.trung.crawler.jockey`

---

# Purpose

This directory contains HTML fixtures for the Netkeiba jockey detail page.

A jockey detail page is a composite page containing multiple sections: profile and race history.

The parser follows the composite pipeline defined in `Development_Plan_V2.md` §6.

Jockey IDs are discovered from race entry rows during the race detail crawl phase.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `jockey-05534-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `jockey-05534-partial` | partial | Profile present but race history section is absent |
| `jockey-05534-maintenance` | maintenance | Site returns maintenance page |
| `jockey-05534-missing-table` | missing-table | Page loads but a required section table is absent |
| `jockey-05534-redirect` | redirect | Request redirects before page content loads |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.jockey.JockeyParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.jockey.JockeyParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
