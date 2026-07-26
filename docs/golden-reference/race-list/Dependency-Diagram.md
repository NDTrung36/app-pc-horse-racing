# Race List Module — Dependency Diagram

---

## 1. Module Structural Dependency Diagram

```mermaid
graph TD
    classDef model fill:#e1f5fe,stroke:#0288d1,stroke-width:2px;
    classDef factory fill:#fff3e0,stroke:#f57c00,stroke-width:2px;
    classDef core fill:#e8f5e9,stroke:#388e3c,stroke-width:2px;
    classDef domain fill:#fbe9e7,stroke:#d84315,stroke-width:2px;
    classDef common fill:#fffde7,stroke:#fbc02d,stroke-width:2px;

    Factory[RaceListCrawlerFactory]:::factory -->|creates| Crawler[RaceListCrawler]:::domain
    Factory:::factory -->|instantiates| Provider[SeleniumHtmlProvider]:::core

    Crawler:::domain -->|extends| BaseListCrawler[BaseListCrawler]:::core
    Crawler:::domain -->|uses| UrlBuilder[RaceListUrlBuilder]:::domain
    Crawler:::domain -->|uses| Parser[RaceListParser]:::domain
    Crawler:::domain -->|uses| Mapper[RaceListMapper]:::domain

    Parser:::domain -->|implements| ParserInterface[Parser]:::core
    Parser:::domain -->|uses| Selectors[RaceListSelectors]:::domain
    Parser:::domain -->|creates| Node[RaceLinkNode]:::domain

    Mapper:::domain -->|implements| MapperInterface[Mapper]:::core
    Mapper:::domain -->|uses| UrlResolver[UrlResolver]:::common
    Mapper:::domain -->|uses| UrlPathExtractor[UrlPathExtractor]:::common
    Mapper:::domain -->|creates| Model[RaceInfo]:::model
```

---

## 2. Dependency Direction Rules

- **Unidirectional**: Higher-level orchestration (`RaceListCrawler`, `RaceListCrawlerFactory`) depends on lower-level abstractions (`BaseListCrawler`, `HtmlProvider`, `Parser`, `Mapper`).
- **Core Isolation**: `com.trung.crawler.core` remains completely independent of `com.trung.crawler.racelist`.
- **UI Decoupling**: Race List crawler components contain zero imports from `javafx.*` or UI packages.
