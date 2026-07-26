# breeder-012345-full

---

# Purpose

This fixture represents a full-state snapshot of the Netkeiba breeder detail page for breeder ID `012345`.

Its purpose is to provide a stable, deterministic HTML input for `BreederParser` unit and regression tests.

According to `Development_Plan_V2.md` §6, breeder uses the standard single-section pipeline (not composite).

---

# Source

Expected page: Netkeiba breeder detail page for the breeder identified by the path segment `012345`.

The breeder ID is discovered from horse detail pages during the crawl pipeline.

Capture must occur via the production Selenium crawler path.

---

# Parser

`com.trung.crawler.breeder.BreederParser`

Responsible for converting the breeder detail HTML into a list of breeder DOM nodes.

---

# Related Tests

| Class | Type |
|---|---|
| `com.trung.crawler.breeder.BreederParserTest` | Fixture test |

---

# Expected Data

A full-state breeder detail page is expected to contain:

- A profile section with breeder name and farm registration details.
- A section listing horses bred by this breeder.

The exact structure and selectors are owned by the breeder module.

---

# Capture Checklist

- [ ] Obtain the breeder detail URL from a horse detail page.
- [ ] Open the URL using the production `SeleniumHtmlProvider`.
- [ ] Wait until `document.readyState` equals `complete`.
- [ ] Verify that the expected breeder profile section is present before capturing.
- [ ] Call `driver.getPageSource()` to obtain raw HTML.
- [ ] Save output as UTF-8 without any modification.
- [ ] Replace this placeholder HTML with the captured source.
- [ ] Update `capturedAt` and `browser` fields in the manifest.

---

# Edge Cases

Future fixtures that should be captured separately:

- `breeder-012345-partial.html` — Profile present but horse listing section is absent.
- `breeder-012345-maintenance.html` — Site returns maintenance page.
- `breeder-012345-missing-table.html` — Page loads but a required section table is absent.

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
