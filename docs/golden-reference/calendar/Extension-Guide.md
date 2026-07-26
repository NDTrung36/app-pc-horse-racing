# Extension Guide — Building New Crawler Modules

---

## 1. Purpose

This document provides step-by-step guidance for implementing new crawler modules (`Horse`, `Trainer`, `Owner`, `Breeder`, `Race`, `Race List`, `Jockey`) using `Calendar` as the Golden Reference template.

---

## 2. Standard Package Structure

Every new domain crawler package under `com.trung.crawler.<domain>` must mirror the exact internal shape of `calendar`:

```
com.trung.crawler.<domain>
├── <Domain>Selectors.java     # Constants for CSS / HTML selectors
├── <Domain>LinkNode.java      # Intermediate DOM node (or sealed interface for composite pages)
├── <Domain>Parser.java        # HTML -> List<D> DOM nodes (implements Parser<D>)
├── <Domain>Mapper.java        # D -> M domain model (implements Mapper<D, M>)
├── <Domain>UrlBuilder.java    # Parameterised URL constructor
└── <Domain>Crawler.java       # Pipeline orchestrator (extends BaseListCrawler or BaseDetailCrawler)
```

In addition, each module requires:
- `com.trung.factory.<Domain>CrawlerFactory`: Composition root for assembling the module's dependency graph.
- `com.trung.task.<Domain>CrawlTask`: Application task for orchestrating execution, progress, and lifecycle.

---

## 3. Pipeline Choices: Standard vs Composite

Refer to `Development_Plan_V2.md` §6 to determine the appropriate pipeline:

### Standard (Single-Section) Pipeline
- **Target Modules**: `Calendar`, `Race List`, `Race`, `Breeder`
- **Pipeline**:
  `URL -> HtmlProvider -> Parser.parse() -> List<D> -> Mapper.map() -> List<M> -> buildResult()`
- **Implementation**: Extend `BaseListCrawler<D, M>` or `BaseDetailCrawler<D, M>`.

### Composite (Multi-Section) Pipeline
- **Target Modules**: `Horse`, `Trainer`, `Owner`, `Jockey`
- **Pipeline**: Pages contain multiple structurally different sections (e.g. profile table, pedigree table, race history rows).
  - Single fetch via `HtmlProvider`.
  - `Parser<HorseSectionNode>.parse()` returns a heterogeneous list of section nodes.
  - `HorseSectionNode` is a sealed interface: `ProfileNode | PedigreeNode | RaceHistoryRowNode`.
  - `Mapper<HorseSectionNode, HorsePartial>` pattern-matches on node type and maps to partial models.
  - `buildResult(List<HorsePartial>)` folds partials into a single composite entity model (`Horse`).

---

## 4. Step-by-Step Implementation Recipe

When implementing a new module (e.g., `Race`):

### Step 1: Define Selectors
Create `RaceSelectors.java` containing static final CSS selector strings:
```java
package com.trung.crawler.race;

public final class RaceSelectors {
    private RaceSelectors() {}
    public static final String TABLE = "table.RaceTable01";
    public static final String ROW = "tr.HorseList";
}
```

### Step 2: Define Intermediate DOM Node
Create immutable `RaceNode.java` holding raw strings extracted from the DOM.

### Step 3: Implement Parser
Create `RaceParser.java` implementing `Parser<RaceNode>`:
- Parse raw HTML using Jsoup.
- Use `RaceSelectors` to navigate DOM.
- Throw `ParseException` subclass if table is missing or HTML is blank.
- Return `List<RaceNode>`.

### Step 4: Implement Mapper
Create `RaceMapper.java` implementing `Mapper<RaceNode, RaceInfo>`:
- Convert raw node strings to domain model fields.
- Use `UrlResolver` for URL normalization.
- Use `UrlPathExtractor` to extract path IDs (e.g. `horse_id`, `jockey_id`).
- Return `RaceInfo` (or `null` to skip invalid rows).

### Step 5: Implement UrlBuilder
Create `RaceUrlBuilder.java` to format target URLs from parameters.

### Step 6: Implement Crawler
Create `RaceCrawler.java` extending `BaseListCrawler` or `BaseDetailCrawler`.

### Step 7: Create Composition Root & Task
Create `RaceCrawlerFactory.java` and `RaceCrawlTask.java` following the exact injection and single-ownership driver shutdown pattern established in `CalendarCrawlerFactory` and `CalendarCrawlTask`.

### Step 8: Create HTML Fixture Package
Create `docs/assets/html/race/` fixtures containing HTML snapshot, `.manifest.json`, `.notes.md`, and `INDEX.md`. Write fixture-based parser tests in `src/test/java/com/trung/crawler/race/RaceParserTest.java`.
