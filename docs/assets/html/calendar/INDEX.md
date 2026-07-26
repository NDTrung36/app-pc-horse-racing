# calendar — Fixture Index

---

# Module

`com.trung.crawler.calendar`

---

# Purpose

This directory contains HTML fixtures for the NAR Netkeiba calendar page.

The calendar page is the entry point of the crawl pipeline.

It lists race days per month, with links to race list pages for each track.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `calendar-2026-07-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

The following fixture states should be captured in future iterations.

| Fixture Name | State | Description |
|---|---|---|
| `calendar-2026-07-empty` | empty | Calendar page for a month with no races scheduled |
| `calendar-2026-07-maintenance` | maintenance | Site returns maintenance page instead of calendar |
| `calendar-2026-07-redirect` | redirect | Request redirects before content loads |
| `calendar-2026-07-missing-table` | missing-table | Page loads but calendar table element is absent |

Do NOT create these fixtures until a real capture is available.

---

# Parser

`com.trung.crawler.calendar.CalendarParser`

---

# Related Tests

| Class | Type | Status |
|---|---|---|
| `com.trung.crawler.calendar.CalendarParserTest` | Fixture test | Future — requires real capture |

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
