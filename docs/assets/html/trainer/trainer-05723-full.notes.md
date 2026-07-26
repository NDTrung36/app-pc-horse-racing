# trainer-05723-full

---

# Purpose

This fixture represents a full-state snapshot of the Netkeiba trainer detail page for trainer ID `05723`.

Its purpose is to provide a stable, deterministic HTML input for `TrainerParser` unit and regression tests.

The trainer detail page is a composite page following the same pipeline pattern as horse detail pages (see `Development_Plan_V2.md` §6).

---

# Source

Expected page: Netkeiba trainer detail page for the trainer identified by the path segment `05723`.

The trainer ID is discovered from race entry rows or horse detail pages during the crawl pipeline.

Capture must occur via the production Selenium crawler path.

---

# Parser

`com.trung.crawler.trainer.TrainerParser`

Responsible for converting the trainer detail HTML into a list of section nodes representing trainer profile information and race history.

---

# Related Tests

| Class | Type |
|---|---|
| `com.trung.crawler.trainer.TrainerParserTest` | Fixture test |

---

# Expected Data

A full-state trainer detail page is expected to contain:

- A profile section with trainer name, registration number, stable affiliation.
- A race history section with results per race.

The exact structure and selectors are owned by the trainer module.

---

# Capture Checklist

- [ ] Obtain the trainer detail URL from a race entry row or horse detail page.
- [ ] Open the URL using the production `SeleniumHtmlProvider`.
- [ ] Wait until `document.readyState` equals `complete`.
- [ ] Verify that the expected trainer profile section is present before capturing.
- [ ] Call `driver.getPageSource()` to obtain raw HTML.
- [ ] Save output as UTF-8 without any modification.
- [ ] Replace this placeholder HTML with the captured source.
- [ ] Update `capturedAt` and `browser` fields in the manifest.

---

# Edge Cases

Future fixtures that should be captured separately:

- `trainer-05723-partial.html` — Profile present but race history section is absent.
- `trainer-05723-maintenance.html` — Site returns maintenance page.
- `trainer-05723-missing-table.html` — Page loads but a required section table is absent.

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
