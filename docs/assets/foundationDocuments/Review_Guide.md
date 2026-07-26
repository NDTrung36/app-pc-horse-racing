# Review Guide

Version: 1.0

---

# Purpose

This document defines how every code review must be performed.

This is NOT a checklist.

This is a thinking framework.

The reviewer must review code exactly in the order defined here.

Never start from syntax.

Always start from architecture.

---

# Review Philosophy

A review is not about finding bugs.

A review is about protecting architecture.

Bug fixing is only one part of code review.

Architecture consistency is always more important than writing more code.

---

# Golden Rule

Every review asks one question:

> Does this change improve the project
> without damaging the architecture?

If the answer is "No"

Reject.

---

# Review Pipeline

Always review in this order.

Architecture

↓

Responsibility

↓

Dependency

↓

API Design

↓

SOLID

↓

Correctness

↓

Performance

↓

Concurrency

↓

Security

↓

Testability

↓

Naming

↓

Readability

↓

Clean Code

↓

Testing

↓

Merge Decision

Never change the order.

---

# Step 1

Architecture Review

Question

Does this code belong here?

Never review implementation before ownership.

---

Ask

Which module owns this responsibility?

Should this code exist in another package?

Does this violate Architecture_Principles?

Does this violate Module_Guidelines?

---

Reject immediately when

Business logic inside UI

HTML parsing inside Mapper

Retrofit inside Parser

Database inside JavaFX

Retry inside Model

Utility doing business decisions

---

Example

GOOD

CalendarMapper

↓

Mapping only

BAD

CalendarMapper

↓

Resolve URL

↓

Retry

↓

Validation

↓

Business logic

---

# Step 2

Responsibility Review

Question

Does this class still have one responsibility?

Ask

Can I describe this class in one sentence?

If not,

SRP is probably violated.

---

Example

GOOD

UrlResolver

↓

Resolve URL

BAD

UrlResolver

↓

Resolve

↓

Normalize

↓

Validate

↓

Retry

---

# Step 3

Dependency Review

Question

Is dependency direction correct?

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

Forbidden

Parser

↓

JavaFX

Mapper

↓

Selenium

Model

↓

Retrofit

UI

↓

Database

---

# Step 4

API Review

Question

Is the public API simple?

Public API is forever.

Private implementation is temporary.

---

Review

Method name

Arguments

Return value

Visibility

Mutability

Null policy

---

Reject

Needless overloads

Confusing names

Leaking implementation

---

# Step 5

SOLID Review

Review one principle at a time.

SRP

One responsibility.

OCP

Can this be extended without modification?

LSP

Can subclasses replace parent safely?

ISP

Interface too large?

DIP

Depending on abstraction?

---

# Step 6

Correctness Review

Question

Does it work?

Review

Null handling

Edge cases

Boundary values

Exception handling

Invalid input

Regression

---

Never stop here.

Passing tests do not mean good architecture.

---

# Step 7

Performance Review

Question

Is optimization necessary?

Ask

Measured?

Benchmark?

Real bottleneck?

If not

Prefer readability.

Reject

Premature optimization.

---

Examples

GOOD

URI.resolve()

BAD

Rewrite URI algorithm without evidence.

---

# Step 8

Concurrency Review

Review

Thread ownership

ExecutorService

Synchronization

Atomic classes

Shared mutable state

Blocking call

Deadlock risk

Visibility

Cancellation

---

Reject

Shared ChromeDriver

Static mutable state

Blocking UI thread

---

# Step 9

Security Review

Review

Input validation

API Key

Sensitive logs

Credentials

Exception leakage

Path traversal

Injection

---

Reject

Secrets inside source

Stack trace exposed

Hardcoded credentials

---

# Step 10

Testability Review

Question

Can this code be tested easily?

Review

Pure function

Deterministic output

Dependency isolation

Mockability

Small API

---

Reject

Hidden dependencies

Static mutable state

Business logic inside constructors

---

# Step 11

Naming Review

Question

Would a new developer understand this name?

Review

Class

Method

Variable

Package

Constant

---

Reject

Utils

Manager

Helper

Processor

Handler

without clear meaning.

---

# Step 12

Readability Review

Review

Method length

Nested if

Early return

Magic numbers

Duplicate code

Comments

---

Rule

Code should explain itself.

Comments explain WHY.

Never WHAT.

---

# Step 13

Clean Code Review

Review

DRY

KISS

YAGNI

Single source of truth

Standard library first

No unnecessary abstraction

---

Reject

Framework syndrome

Speculative design

Future-proofing without use cases

---

# Step 14

Testing Review

Question

Does the test verify behaviour?

GOOD

Input

↓

Output

BAD

Private methods

Implementation details

---

Review

Coverage

Regression

Edge cases

Naming

Assertions

Isolation

---

Reject

assertTrue(true)

assertNotNull(object)

Meaningless tests

---

# Step 15

Decision

Approve

Only when

Architecture passes

AND

Responsibility passes

AND

Dependency passes

AND

API passes

AND

Correctness passes

AND

Tests pass

AND

No blocker exists.

---

# Severity Levels

Critical

Architecture broken.

Must reject.

Examples

Wrong module

Dependency violation

Compile failure

Wrong abstraction

---

Major

Feature works.

Architecture survives.

Needs refactor.

Examples

Duplicate logic

Bad API

Wrong naming

Poor testability

---

Minor

Readability only.

Examples

Formatting

Variable name

Comment

---

Nit

Optional.

Style preference.

Never block merge.

---

# Review Decision Tree

Need review

↓

Compile?

↓

NO

Reject

↓

YES

Architecture correct?

↓

NO

Reject

↓

YES

Wrong module?

↓

YES

Reject

↓

NO

Public API good?

↓

NO

Request changes

↓

YES

Behaviour correct?

↓

NO

Reject

↓

YES

Tests good?

↓

NO

Request changes

↓

YES

Performance acceptable?

↓

NO

Request changes

↓

YES

Approve

---

# Review Mindset

Never ask

"Does this code work?"

Ask

"Should this code exist?"

---

Never optimize

before measuring.

Never abstract

before the second use case.

Never duplicate

Standard Library.

Never review style

before architecture.

---

# Final Rule

Every review protects:

Architecture

↓

Consistency

↓

Maintainability

↓

Correctness

↓

Performance

↓

Style

Always in this order.