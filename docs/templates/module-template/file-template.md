# File Template Specification

---

## 1. Placeholder Substitution Rules

When creating a new module from the code templates in `src/template/`, replace the placeholders as follows:

| Placeholder | Meaning | Example for `Horse` |
|---|---|---|
| `__DOMAIN__` | Lowercase domain name | `horse` |
| `__CLASS_DOMAIN__` | PascalCase domain name | `Horse` |
| `__MODEL__` | Domain model class | `HorseInfo` |
| `__NODE__` | DOM node class | `HorseNode` |

---

## 2. Template Mapping Overview

The source skeletons in `src/template/` map to the following destination files:

| Template File | Destination File | Description |
|---|---|---|
| `TemplateSelectors.java.template` | `com.trung.crawler.<domain>.<Domain>Selectors.java` | CSS selector constant definitions |
| `TemplateNode.java.template` | `com.trung.crawler.<domain>.<Domain>Node.java` | Immutable DOM node value object |
| `TemplateParser.java.template` | `com.trung.crawler.<domain>.<Domain>Parser.java` | Jsoup HTML parser implementation |
| `TemplateMapper.java.template` | `com.trung.crawler.<domain>.<Domain>Mapper.java` | DOM node to domain model mapper |
| `TemplateUrlBuilder.java.template` | `com.trung.crawler.<domain>.<Domain>UrlBuilder.java` | Target URL constructor |
| `TemplateCrawler.java.template` | `com.trung.crawler.<domain>.<Domain>Crawler.java` | Pipeline crawler engine |
| `TemplateCrawlerFactory.java.template` | `com.trung.factory.<Domain>CrawlerFactory.java` | Composition Root factory |
| `TemplateCrawlTask.java.template` | `com.trung.task.<Domain>CrawlTask.java` | Application task orchestrator |
