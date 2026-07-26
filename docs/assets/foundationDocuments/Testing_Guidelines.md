# Testing Guidelines

Version: 1.0

---

# Purpose

This document defines the testing strategy for the Horse Racing PC App.

Its goals are:

- Standardize testing across all modules.
- Protect architecture through testing.
- Ensure tests verify behavior, not implementation.
- Keep tests simple, deterministic and maintainable.

This document complements:

- Review_Guide.md
- Architecture_Principles.md
- Module_Guidelines.md

---

# Testing Philosophy

Testing is part of architecture.

A test should answer one question:

> "Does this component behave correctly?"

A test should NOT verify:

- implementation details
- private methods
- internal algorithms
- temporary implementation choices

Behavior is stable.

Implementation changes.

Always test behavior.

---

# Testing Pyramid

```

                E2E
                 ▲
                 │
         Integration Tests
                 ▲
                 │
            Unit Tests

```

This project focuses primarily on:

- Unit Tests
- Small Integration Tests

Full E2E tests are optional.

---

# Test Categories

The project contains five test categories.

1.

Pure Unit Test

2.

Fixture Test

3.

Mock Test

4.

Integration Test

5.

Regression Test

---

# Pure Unit Test

Purpose

Test one class in complete isolation.

Requirements

- No network.
- No Selenium.
- No filesystem.
- No backend.
- No thread.

Examples

UrlResolverTest

UrlPathExtractorTest

ExceptionHierarchyTest

Mapper tests

---

Allowed

Real objects.

Assertions.

Edge cases.

---

Forbidden

Spring.

Retrofit.

ChromeDriver.

Database.

---

# Fixture Test

Purpose

Verify HTML parsing using fixed HTML samples.

Input

Saved HTML files.

Output

Node objects.

Examples

CalendarParserTest

HorseParserTest

RaceParserTest

---

Requirements

HTML fixtures must never be modified during tests.

Tests must be deterministic.

---

Directory

```
src/test/resources/html/
```

Example

```
calendar/
horse/
trainer/
race/
```

---

# Mock Test

Purpose

Replace external dependencies with test doubles.

Examples

HtmlProvider

Retrofit

Clock

Future services

---

Allowed

Mockito

Fake implementations

Stubs

---

Never

Mock value objects.

Mock models.

Mock collections.

---

# Integration Test

Purpose

Verify interaction between multiple project components.

Examples

Crawler

↓

Parser

↓

Mapper

Retrofit

↓

Backend API

---

Allowed

MockWebServer

Embedded server

---

Never

Depend on production services.

---

# Regression Test

Purpose

Ensure refactoring does not change public behavior.

Typical workflow

Old behavior

↓

Refactor

↓

Behavior unchanged

Examples

CalendarMapper

UrlResolver

UrlPathExtractor

---

# What To Test

Always test

Correct output.

Null handling.

Blank input.

Invalid input.

Boundary values.

Edge cases.

Regression.

Error handling.

Never test

Private methods.

Logging.

Internal collections.

Implementation order.

Temporary optimization.

---

# Module Testing Strategy

---

## crawler.common

Test Type

Pure Unit Test

Examples

UrlResolver

UrlPathExtractor

Coverage

100%

---

## crawler.core

Test Type

Contract Test

Examples

BaseCrawler

Parser

Mapper

Focus

Framework behavior.

Not business logic.

---

## Parser

Test Type

Fixture Test

Input

HTML

Output

Node

Verify

Selectors.

DOM traversal.

Missing elements.

Unicode.

---

## Mapper

Test Type

Pure Unit Test

Input

Node

Output

Model

Verify

Mapping.

Default values.

Null skip.

Utilities.

Never verify

Jsoup.

HTML.

---

## HtmlProvider

Test Type

Mock Test

Verify

Navigation.

Retry.

Timeout.

Error propagation.

Never verify

Parsing.

---

## Crawler

Test Type

Integration Test

Verify

Pipeline

HtmlProvider

↓

Parser

↓

Mapper

↓

Model

---

## Retrofit

Test Type

MockWebServer

Verify

Serialization.

Headers.

Authentication.

Retry.

HTTP status handling.

---

## Task

Test Type

Concurrency Test

Verify

Cancellation.

Progress.

Thread completion.

Executor shutdown.

---

## UI

Test Type

Manual

or JavaFX UI Test.

Keep UI logic minimal.

---

# Naming Convention

Use

```
ClassNameTest
```

Examples

CalendarMapperTest

UrlResolverTest

HorseParserTest

---

Test methods

```
method_condition_expectedResult
```

Examples

```
resolve_relativeUrl_returnsAbsoluteUrl

map_nullNode_returnsNull

extract_missingQuery_returnsNull
```

Avoid

```
test1

testResolve

shouldWork

example
```

---

# Test Structure

Use AAA.

Arrange

Act

Assert

Example

```java
// Arrange
CalendarLinkNode node = ...

// Act
RaceListInfo result = mapper.map(node);

// Assert
assertEquals(...);
```

---

# Given / When / Then

Long tests should use

Given

When

Then

Example

```java
// Given

// When

// Then
```

Small tests may omit comments.

---

# Assertions

Prefer

```
assertEquals()

assertNull()

assertThrows()

assertTrue()

assertFalse()
```

Avoid

```
assertNotNull()
```

unless it is the actual behavior being tested.

Always verify meaningful values.

---

# Test Independence

Every test must:

Run independently.

Run in any order.

Share no mutable state.

Require no previous execution.

---

# Deterministic Tests

Tests must produce the same result every run.

Never depend on:

Current time.

Network.

Random.

Filesystem state.

External website.

Production backend.

---

# Code Coverage

Coverage is not the goal.

Behavior is the goal.

Recommended minimum

Utility

100%

Mapper

95%

Parser

90%

Crawler

80%

UI

As appropriate.

Never add meaningless tests to increase coverage.

---

# Refactoring Rule

When refactoring

Behavior

↓

Same

Tests

↓

Still pass

If tests require rewriting because implementation changed,

verify that they are testing behavior instead of implementation.

---

# Common Mistakes

Testing private methods.

Testing logging.

Testing internal collections.

Mocking simple value objects.

Sharing state between tests.

Overusing Mockito.

Testing implementation instead of behavior.

Ignoring edge cases.

---

# Review Checklist

Before merging

□ Correct test type?

□ Behavior tested?

□ Edge cases covered?

□ Regression protected?

□ Independent tests?

□ Deterministic?

□ Naming follows convention?

□ AAA followed?

□ No unnecessary mocks?

□ No implementation testing?

---

# Final Principle

A passing test suite does not guarantee good architecture.

However,

a good architecture is difficult to maintain without good tests.

Tests protect behavior.

Architecture protects the future.

Both are required.