# Package Structure Specification

---

## 1. Directory Layout

Every crawler module must conform to the following directory layout:

```
src/
├── main/java/com/trung/
│   ├── crawler/<domain>/
│   │   ├── <Domain>Selectors.java     # CSS selector constants
│   │   ├── <Domain>LinkNode.java      # Intermediate DOM node (or sealed interface)
│   │   ├── <Domain>Parser.java        # HTML -> DOM Node parser (implements Parser<D>)
│   │   ├── <Domain>Mapper.java        # DOM Node -> Model mapper (implements Mapper<D, M>)
│   │   ├── <Domain>UrlBuilder.java    # Parameterised URL constructor
│   │   └── <Domain>Crawler.java       # Pipeline orchestrator (extends BaseListCrawler/BaseDetailCrawler)
│   ├── factory/
│   │   └── <Domain>CrawlerFactory.java# Composition Root for dependency graph assembly
│   └── task/
│       └── <Domain>CrawlTask.java     # Application task orchestrator (Runnable)
│
├── test/java/com/trung/
│   ├── crawler/<domain>/
│   │   ├── <Domain>ParserTest.java    # Fixture-based parser tests
│   │   ├── <Domain>MapperTest.java    # Behavior-based mapper tests
│   │   ├── <Domain>UrlBuilderTest.java# Pure unit tests
│   │   └── <Domain>CrawlerTest.java   # Crawler pipeline integration tests
│   └── task/
│       └── <Domain>CrawlTaskTest.java # Pure application task tests
│
└── test/resources/com/trung/crawler/<domain>/
    ├── <domain>_valid.html            # Valid HTML fixture snapshot
    ├── <domain>_missing_table.html   # Missing structure fixture snapshot
    └── <domain>_empty_table.html     # Empty data table fixture snapshot

docs/assets/html/<domain>/
├── <domain>-<id>-full.html            # Captured raw HTML fixture
├── <domain>-<id>-full.manifest.json   # Lifecycle & schema metadata
├── <domain>-<id>-full.notes.md        # Fixture structure documentation
└── INDEX.md                           # Directory fixture index
```

---

## 2. Naming Conventions

- **`<Domain>`**: PascalCase domain entity name (e.g. `Horse`, `Trainer`, `Race`).
- **`<domain>`**: lowercase domain package name (e.g. `horse`, `trainer`, `race`).
- **`<domain>-<id>-<state>`**: kebab-case fixture asset naming (e.g. `horse-2024103830-full.html`).
