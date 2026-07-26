# Canonical Module Template

Version: 1.0  
Status: Official Project Module Template  

---

## Purpose

The **Canonical Module Template** is the standardized blueprint for creating new crawler modules (`Horse`, `Trainer`, `Owner`, `Breeder`, `Race`, `Race List`, `Jockey`) in the Horse Racing PC App.

It is derived directly from the frozen `Calendar` Golden Reference Module. Its objective is to **eliminate architectural redesign** by providing ready-to-use code skeletons, documentation templates, fixture patterns, and testing strategies.

---

## Directory Overview

This template package contains 8 documentation guides:

| Document | Purpose |
|---|---|
| [README.md](README.md) | Entry point, overview, and quick-start guide |
| [package-structure.md](package-structure.md) | Standard Java packages, test resources, and fixture paths |
| [implementation-checklist.md](implementation-checklist.md) | Step-by-step checklist from module creation to completion |
| [migration-guide.md](migration-guide.md) | Guide for refactoring legacy/ad-hoc crawlers into the canonical structure |
| [file-template.md](file-template.md) | Explanation of code skeleton files and variable substitution rules |
| [fixture-template.md](fixture-template.md) | Templates for HTML snapshots, manifests, notes, and index files |
| [test-template.md](test-template.md) | Templates for unit, fixture, behavior, and task tests |
| [review-template.md](review-template.md) | Pull request code review audit checklist |

---

## Code Skeletons

Source code templates are located in [`src/template/`](../../../src/template/):

- `TemplateSelectors.java.template`
- `TemplateNode.java.template`
- `TemplateParser.java.template`
- `TemplateMapper.java.template`
- `TemplateUrlBuilder.java.template`
- `TemplateCrawler.java.template`
- `TemplateCrawlerFactory.java.template`
- `TemplateCrawlTask.java.template`

---

## Quick Start Recipe

To create a new crawler module (e.g. `Horse`):

1. **Copy Skeletons**: Copy files from `src/template/*.template` into `com.trung.crawler.horse`, `com.trung.factory`, and `com.trung.task`.
2. **Rename Placeholders**: Replace `Template` / `__DOMAIN__` with `Horse` / `horse`.
3. **Define Selectors & DOM Node**: Add CSS selectors in `HorseSelectors` and fields in `HorseNode`.
4. **Implement Parser & Mapper**: Parse DOM in `HorseParser` and map models in `HorseMapper`.
5. **Create Fixture Assets**: Add HTML fixtures and manifest in `docs/assets/html/horse/`.
6. **Implement Tests**: Create `HorseParserTest`, `HorseMapperTest`, and `HorseCrawlTaskTest`.
