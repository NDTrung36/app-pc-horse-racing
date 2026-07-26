# owner-099031-full

---

# Purpose

This fixture represents a full-state snapshot of the Netkeiba owner detail page for owner ID `099031`.

Its purpose is to provide a stable, deterministic HTML input for `OwnerParser` unit and regression tests.

The owner detail page is a composite page following the same pipeline pattern as horse and trainer detail pages (see `Development_Plan_V2.md` §6).

---

# Source

Expected page: Netkeiba owner detail page for the owner identified by the path segment `099031`.

The owner ID is discovered from horse detail pages during the crawl pipeline.

Capture must occur via the production Selenium crawler path.

---

# Parser

`com.trung.crawler.owner.OwnerParser`

Responsible for converting the owner detail HTML into a list of section nodes representing owner profile information and associated horses.

---

# Related Tests

| Class | Type |
|---|---|
| `com.trung.crawler.owner.OwnerParserTest` | Fixture test |

---

# Expected Data

A full-state owner detail page is expected to contain:

- A profile section with owner name and registration details.
- A section listing horses associated with this owner.

The exact structure and selectors are owned by the owner module.

---

# Capture Checklist

- [ ] Obtain the owner detail URL from a horse detail page.
- [ ] Open the URL using the production `SeleniumHtmlProvider`.
- [ ] Wait until `document.readyState` equals `complete`.
- [ ] Verify that the expected owner profile section is present before capturing.
- [ ] Call `driver.getPageSource()` to obtain raw HTML.
- [ ] Save output as UTF-8 without any modification.
- [ ] Replace this placeholder HTML with the captured source.
- [ ] Update `capturedAt` and `browser` fields in the manifest.

---

# Edge Cases

Future fixtures that should be captured separately:

- `owner-099031-partial.html` — Profile present but horse listing section is absent.
- `owner-099031-maintenance.html` — Site returns maintenance page.
- `owner-099031-missing-table.html` — Page loads but a required section table is absent.

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
