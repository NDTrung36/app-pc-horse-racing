# Module Guidelines

Version: 1.0

---

# 1. Purpose

This document defines the responsibility, boundary and dependency of every module in the Horse Racing PC App.

It answers one question:

> "What is this module allowed to do?"

If a responsibility is not listed here, the module must not implement it.

This document complements:

- Development_Plan.md
- Working_Rules.md
- Architecture_Principles.md

---

# 2. General Rules

Every module must have exactly one responsibility.

Modules communicate only through public contracts.

Never bypass another module's responsibility.

When in doubt:

> stop and ask.

---

# 3. crawler.common

## Responsibility

Provide reusable stateless helper utilities.

Examples

- UrlResolver
- UrlPathExtractor

---

## Allowed

- String utilities
- URL utilities
- ID extraction
- Pure functions

---

## Forbidden

- Selenium
- Jsoup
- Logging business events
- Network
- Backend API
- Database
- Retry
- Thread
- JavaFX

---

## Input

Primitive values

String

Number

Collections

---

## Output

Primitive values

Collections

String

---

# 4. crawler.core

## Responsibility

Define framework contracts.

Examples

- BaseCrawler
- BaseListCrawler
- BaseDetailCrawler
- Parser
- Mapper
- HtmlProvider

---

## Allowed

Abstract workflow.

Common pipeline.

Generic contracts.

---

## Forbidden

Business logic.

Horse.

Trainer.

Calendar.

Race.

Retrofit.

JavaFX.

Database.

---

## Rule

crawler.core is frozen.

Never modify unless architecture changes.

---

# 5. crawler.calendar

## Responsibility

Discover Race List URLs.

Nothing else.

---

Pipeline

Calendar URL

↓

HtmlProvider

↓

CalendarParser

↓

CalendarMapper

↓

RaceListInfo

---

## Allowed

Calendar HTML parsing.

Calendar mapping.

Calendar URL building.

---

## Forbidden

Horse parsing.

Race parsing.

Retry.

Retrofit.

Database.

JavaFX.

---

# 6. CalendarParser

## Responsibility

Convert HTML into

List<CalendarLinkNode>

---

## Allowed

Jsoup.

DOM traversal.

Selectors.

---

## Forbidden

Mapping.

Validation.

Retry.

URL resolving.

Backend.

Logging business decisions.

---

Input

HTML String

Output

List<CalendarLinkNode>

---

# 7. CalendarMapper

## Responsibility

Convert

CalendarLinkNode

↓

RaceListInfo

---

## Allowed

Use

UrlResolver

UrlPathExtractor

Null skip.

Simple field mapping.

---

## Forbidden

Jsoup.

Selenium.

Retry.

URL parsing.

Query parsing.

Network.

Backend.

Validation of page structure.

---

Input

CalendarLinkNode

Output

RaceListInfo

or null

---

# 8. HtmlProvider

## Responsibility

Provide raw HTML.

---

## Allowed

Selenium.

HTTP.

Browser.

Document Ready.

---

## Forbidden

Parsing.

Mapping.

Business.

Retry (implemented by decorator only).

---

Output

HTML String

---

# 9. Parser

## Responsibility

HTML

↓

List<D>

---

## Allowed

DOM parsing.

Selectors.

HTML traversal.

---

## Forbidden

Mapper.

Retrofit.

Network.

URL resolve.

Thread.

Validation outside page structure.

---

# 10. Mapper

## Responsibility

D

↓

M

---

## Allowed

Simple conversion.

Field mapping.

Use crawler.common.

Return null.

---

## Forbidden

Selenium.

Jsoup.

Retry.

Backend.

Thread.

JavaFX.

Database.

---

# 11. Retrofit

## Responsibility

Communicate with Backend.

---

## Allowed

HTTP.

Serialization.

Authentication.

Interceptors.

---

## Forbidden

Business logic.

Retry decision.

Parsing HTML.

Mapping HTML.

---

# 12. Task

## Responsibility

Manage asynchronous crawling.

---

## Allowed

ExecutorService.

Future.

Cancellation.

Progress.

---

## Forbidden

Parsing.

Mapping.

Retrofit.

Business.

---

# 13. UI

## Responsibility

Display information.

Receive user actions.

---

## Allowed

Button.

TableView.

ProgressBar.

Dialog.

---

## Forbidden

Crawler.

Parser.

Mapper.

Business.

Retry.

Database.

Retrofit.

---

# 14. Model

## Responsibility

Represent domain data.

---

## Allowed

Fields.

Getter.

Setter.

equals().

hashCode().

toString().

---

## Forbidden

Business logic.

Network.

Parsing.

Mapping.

---

# 15. Exception

## Responsibility

Represent domain failures.

---

## Allowed

Failure context.

Cause.

Error metadata.

---

## Forbidden

Logging.

Recovery.

Retry.

UI.

---

# 16. Dependency Rules

Allowed

UI

↓

Task

↓

Crawler

↓

Parser

↓

Mapper

↓

Model

↓

Retrofit

↓

Backend

---

Forbidden

Parser

↓

Selenium

Mapper

↓

Jsoup

Crawler

↓

JavaFX

Model

↓

Retrofit

UI

↓

Database

---

# 17. Responsibility Matrix

| Module | Owns |
|---------|------|
| HtmlProvider | HTML acquisition |
| Parser | DOM parsing |
| Mapper | Object mapping |
| Crawler | Pipeline orchestration |
| Task | Thread management |
| Retrofit | Backend communication |
| UI | Presentation |
| Model | Data |
| Common | Shared utilities |
| Core | Framework contracts |

---

# 18. Before Writing Code

Ask:

1. Which module owns this responsibility?

2. Can an existing module do it?

3. Am I crossing module boundaries?

4. Does this belong to another layer?

5. If I move this code into another module,
   does the architecture become cleaner?

If unsure:

STOP.

Ask before coding.
