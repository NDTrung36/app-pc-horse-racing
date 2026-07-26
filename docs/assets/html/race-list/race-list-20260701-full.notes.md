# race-list-20260701-full

---

# Purpose

This fixture represents a full-state snapshot of the NAR Netkeiba race list page for a specific kaisai day.

The business identifier `20260701` encodes the kaisai_id for the race day (July 1, 2026).

Its purpose is to provide a stable, deterministic HTML input for `RaceListParser` unit and regression tests.

---

# Source

Expected page: NAR Netkeiba race list page for a given kaisai_id.

The URL contains a `kaisai_id` query parameter discovered during the calendar crawl phase.

Capture must occur via the production Selenium crawler path after the URL is resolved from the calendar fixture.

---

# Parser

`com.trung.crawler.race.RaceListParser`

Responsible for converting the race list HTML into a list of race DOM nodes representing individual race links on the day.

---

# Related Tests

| Class | Type |
|---|---|
| `com.trung.crawler.race.RaceListParserTest` | Fixture test |

---

# Expected Data

A full-state race list page is expected to contain:

- A listing of individual races scheduled for the kaisai day.
- Links to individual race detail pages.
- Race numbers and other structural identifiers embedded in the page.

The exact selectors and structure are owned by the race list module and must not be invented here.

---

# Capture Checklist

- [ ] Obtain the race list URL from the calendar crawl result (`RaceListInfo.raceListUrl`).
- [ ] Open the URL using the production `SeleniumHtmlProvider`.
- [ ] Wait until `document.readyState` equals `complete`.
- [ ] Verify that the expected race listing element is present before capturing.
- [ ] Call `driver.getPageSource()` to obtain raw HTML.
- [ ] Save output as UTF-8 without any modification.
- [ ] Replace this placeholder HTML with the captured source.
- [ ] Update `capturedAt` and `browser` fields in the manifest.

---

# Edge Cases

Future fixtures that should be captured separately:

- `race-list-20260701-empty.html` — Page loads but contains no race entries.
- `race-list-20260701-maintenance.html` — Site returns maintenance page.
- `race-list-20260701-missing-table.html` — Page loads but the race listing element is absent.
- `race-list-20260701-malformed-row.html` — Page loads with at least one structurally invalid row.

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
