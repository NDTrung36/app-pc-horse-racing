# calendar-2026-07-full

---

# Purpose

This fixture represents a full-state snapshot of the NAR Netkeiba calendar page for July 2026.

Its purpose is to provide a stable, deterministic HTML input for `CalendarParser` unit and regression tests.

When captured, the fixture will confirm that the page contains race-day links for all active tracks in the target month.

---

# Source

Expected page: NAR Netkeiba calendar page filtered to year=2026, month=7.

The URL is parameterised. The business identifier embedded in the fixture name encodes year and month: `2026-07`.

Capture must occur via the production Selenium crawler path, not via browser "View Source".

---

# Parser

`com.trung.crawler.calendar.CalendarParser`

Responsible for converting the calendar HTML into a `List<CalendarLinkNode>`.

---

# Related Tests

| Class | Type |
|---|---|
| `com.trung.crawler.calendar.CalendarParserTest` | Fixture test |

Future regression tests will also consume this fixture once parser coverage is expanded.

---

# Expected Data

A full-state calendar page is expected to contain:

- A table matching the selector documented in `CalendarSelectors`.
- One or more race-day links (`<a>` elements) for tracks with scheduled races.
- Racetrack name labels associated with each link.

The exact structure and selectors are defined by `CalendarSelectors` and must not be documented here to avoid duplicating authoritative information.

---

# Capture Checklist

- [ ] Open the calendar URL using the production `SeleniumHtmlProvider`.
- [ ] Wait until `document.readyState` equals `complete`.
- [ ] Verify that the expected calendar table element is present before capturing.
- [ ] Call `driver.getPageSource()` to obtain raw HTML.
- [ ] Save output as UTF-8 without any modification.
- [ ] Replace this placeholder HTML with the captured source.
- [ ] Update `capturedAt` and `browser` fields in the manifest.

---

# Edge Cases

Future fixtures that should be captured separately:

- `calendar-2026-07-empty.html` — Calendar page for a month with no races scheduled.
- `calendar-2026-07-maintenance.html` — Site returns maintenance page instead of calendar.
- `calendar-2026-07-redirect.html` — Request is redirected to a different URL before content loads.
- `calendar-2026-07-missing-table.html` — Page loads but the calendar table element is absent.

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
