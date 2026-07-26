# jockey-05534-full

---

# Purpose

This fixture represents a full-state snapshot of the Netkeiba jockey detail page for jockey ID `05534`.

Its purpose is to provide a stable, deterministic HTML input for `JockeyParser` unit and regression tests.

The jockey detail page is a composite page following the same pipeline pattern as horse and trainer detail pages (see `Development_Plan_V2.md` §6).

---

# Source

Expected page: Netkeiba jockey detail page for the jockey identified by the path segment `05534`.

The jockey ID is discovered from race entry rows during the race detail crawl phase.

Capture must occur via the production Selenium crawler path.

---

# Parser

`com.trung.crawler.jockey.JockeyParser`

Responsible for converting the jockey detail HTML into a list of section nodes representing jockey profile information and race history.

---

# Related Tests

| Class | Type |
|---|---|
| `com.trung.crawler.jockey.JockeyParserTest` | Fixture test |

---

# Expected Data

A full-state jockey detail page is expected to contain:

- A profile section with jockey name, license number, and affiliated stable or freelance status.
- A race history section with results per race.

The exact structure and selectors are owned by the jockey module.

---

# Capture Checklist

- [ ] Obtain the jockey detail URL from a race entry row (jockey ID embedded in the race detail page).
- [ ] Open the URL using the production `SeleniumHtmlProvider`.
- [ ] Wait until `document.readyState` equals `complete`.
- [ ] Verify that the expected jockey profile section is present before capturing.
- [ ] Call `driver.getPageSource()` to obtain raw HTML.
- [ ] Save output as UTF-8 without any modification.
- [ ] Replace this placeholder HTML with the captured source.
- [ ] Update `capturedAt` and `browser` fields in the manifest.

---

# Edge Cases

Future fixtures that should be captured separately:

- `jockey-05534-partial.html` — Profile present but race history section is absent.
- `jockey-05534-maintenance.html` — Site returns maintenance page.
- `jockey-05534-missing-table.html` — Page loads but a required section table is absent.

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
- [Testing_Guidelines.md](../../foundationDocuments/Testing_Guidelines.md)
- [Module_Guidelines.md](../../foundationDocuments/Module_Guidelines.md)
