# Testing Strategy — Calendar Module

---

## 1. Overview

Testing in the Horse Racing PC App is an architectural safeguard. The `Calendar` module establishes a 4-tier testing pyramid focusing on **Pure Unit Tests**, **Fixture-Based Tests**, **Behavior-Based Tests**, and **Application Task Tests**.

```
                ┌───────────────────────────────────┐
                │        Integration / E2E          │ (Optional / Staging)
                ├───────────────────────────────────┤
                │   Application Task Unit Tests     │ CalendarCrawlTaskTest
                ├───────────────────────────────────┤
                │   Fixture-Based Parser Tests      │ CalendarParserTest
                ├───────────────────────────────────┤
                │   Behavior Unit Tests             │ Mapper, Resolver, Extractor, Builder
                └───────────────────────────────────┘
```

---

## 2. Test Categories

### A. Pure Unit Tests
- **Target Components**: `UrlResolver`, `UrlPathExtractor`, `CalendarUrlBuilder`, `ExceptionHierarchy`.
- **Strategy**: Fast, deterministic, in-memory tests verifying pure mathematical or string processing functions.
- **Rule**: Zero network, filesystem, Selenium, or Spring dependencies.
- **Examples**:
  - `UrlResolverTest`: Tests resolution of relative, root-relative, parent directory (`../`), and absolute URLs.
  - `UrlPathExtractorTest`: Tests extraction of `kaisai_id` query parameters and path segments.

### B. Fixture-Based Parser Tests
- **Target Components**: `CalendarParser`.
- **Strategy**: Load immutable HTML snapshot files from `src/test/resources/com/trung/crawler/calendar/` and pass the raw HTML strings into `CalendarParser.parse(html)`.
- **Rule**:
  - HTML fixtures must never be modified during test runs.
  - Inline HTML strings inside test classes are forbidden.
  - Tests verify that DOM parsing produces correct `List<CalendarLinkNode>` nodes or throws `CalendarCrawlerException` when required elements (like `table.Calendar_Table`) are missing.

### C. Behavior-Based Mapper Tests
- **Target Components**: `CalendarMapper`.
- **Strategy**: Pass `CalendarLinkNode` objects into `CalendarMapper.map(node)` and assert public `RaceListInfo` object fields.
- **Rule**:
  - Tests verify behavior only (`RaceListInfo` output).
  - Tests do not inspect internal implementation details or helper calls.
  - All edge cases (`null` node, blank `href`, missing `kaisai_id`, `../`, `./`, `/`, `../../`, no-prefix, `null` racetrack name) are tested deterministically.

### D. Application Task Tests
- **Target Components**: `CalendarCrawlTask`.
- **Strategy**: Test task orchestration in complete isolation from the web crawler or browser engine.
- **Rule**:
  - Fakes `CrawlTaskListener` to verify status transitions, progress percentage reporting, log outputs, and `onTaskCompleted()` invocation.
  - Stubs `CalendarCrawler` directly without instantiating real DOM parsers, mappers, or Selenium drivers.
  - Fakes `WebDriver` using reflection dynamic proxies to verify that driver `quit()` is executed cleanly and exactly once upon task completion or cancellation.

---

## 3. Offline & Deterministic Execution Principles

1. **100% Offline Execution**: All unit, fixture, and task tests must execute without network calls, HTTP requests, or live Selenium browser launches.
2. **Fast Feedback**: The entire test suite for a module must execute in under 1 second.
3. **No Flakiness**: Tests must produce identical results across OS environments (Windows, Linux, macOS) and JDK versions.
