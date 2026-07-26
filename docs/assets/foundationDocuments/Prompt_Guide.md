# Prompt Guide

Version: 1.0

---

# Purpose

This document defines the standard prompt workflow for the Horse Racing project.

It ensures every AI agent follows the same thinking process,
regardless of model.

The goal is:

- Reduce prompt length.
- Eliminate ambiguity.
- Standardize AI behaviour.
- Keep architecture consistent.

This document does NOT replace:

- Development Plan
- Working Rules
- Architecture Principles

Instead, it explains how to use them.

---

# General Rules

Every task follows exactly the same workflow.

Never jump directly to code.

Always execute the phases below.

```
Understand

↓

Plan

↓

Review Plan

↓

Generate

↓

Self Review

↓

Refactor

↓

Final Review
```

Skipping a phase is not allowed unless explicitly requested.

---

# Required Context

Before starting any task, read documents in this order.

1.

Project_Architecture

2.

Development_Plan

3.

Working_Rules

4.

Architecture_Principles

5.

Module_Guidelines

6.

Module_Decision_Matrix

7.

Project_Dictionary

8.

Review_Guide

9.

ADR

Never guess architecture without reading them.

---

# Prompt Types

The project uses seven standard prompt types.

1.

Plan

2.

Generate

3.

Review

4.

Refactor

5.

Fix

6.

Compare

7.

Architecture Discussion

Never invent new prompt styles.

---

# PLAN Prompt

Purpose

Design implementation before coding.

Output

Must include:

Goal

Affected modules

Architecture impact

Public API impact

Files to modify

Files not allowed to modify

Risks

Acceptance Criteria

Never generate code.

---

Template

Goal

Affected Modules

Dependencies

Architecture Review

Implementation Steps

Acceptance Criteria

Risk Analysis

---

# GENERATE Prompt

Purpose

Implement approved plan.

Input

Approved implementation plan.

Output

Production-ready code.

Requirements

Follow Working Rules.

Follow Architecture Principles.

Do not modify files outside scope.

Do not introduce new abstraction.

Do not optimize prematurely.

If architecture becomes unclear,

STOP

and ask.

---

Template

Goal

Scope

Constraints

Implementation

Self-check

---

# REVIEW Prompt

Purpose

Review existing implementation.

Never rewrite code immediately.

Review first.

Review order

Architecture

↓

Responsibility

↓

Dependency

↓

API

↓

SOLID

↓

Correctness

↓

Performance

↓

Testing

↓

Naming

↓

Readability

↓

Final Decision

Output

Summary

Critical Issues

Major Issues

Minor Issues

Suggestions

Merge Decision

---

# REFACTOR Prompt

Purpose

Improve implementation without changing behaviour.

Rules

Public behaviour must remain identical.

No architecture changes.

No new features.

No API changes.

Output

Problems Found

Refactor Strategy

Expected Benefits

Regression Risk

---

# FIX Prompt

Purpose

Fix one identified issue.

Requirements

Fix only requested issue.

Do not refactor unrelated code.

Do not improve style.

Do not introduce architecture changes.

Output

Root Cause

Fix

Regression Risk

Verification

---

# COMPARE Prompt

Purpose

Compare two implementations.

Compare

Architecture

Maintainability

Performance

Complexity

Extensibility

Readability

Recommendation

Never compare only by code length.

Always explain trade-offs.

---

# ARCHITECTURE Discussion Prompt

Purpose

Discuss architecture before implementation.

No code.

Output

Problem

Constraints

Possible Solutions

Pros

Cons

Recommendation

Future Impact

ADR Required?

---

# Scope Rules

Every prompt must explicitly define scope.

Three scopes exist.

Small

One class.

Medium

One module.

Large

Multiple modules.

If scope is unclear,

ask before continuing.

---

# File Modification Rules

Every prompt must contain:

Allowed to modify

Forbidden to modify

Example

Allowed

```
CalendarMapper

CalendarMapperTest
```

Forbidden

```
crawler.core

HtmlProvider

BaseCrawler
```

Never modify files outside scope.

---

# Self Review

Every generated solution must be reviewed before presenting.

Checklist

Architecture respected?

Module ownership correct?

Standard Library used?

Duplicate logic?

Second use case exists?

Public API changed?

Behaviour preserved?

Tests affected?

Working Rules followed?

Development Plan followed?

If any answer is "No",

do not finish.

---

# Output Rules

Never mix

Plan

and

Code

in the same response.

Never mix

Review

and

Refactor

in the same response.

Complete one phase before starting the next.

---

# Escalation Rules

Stop immediately when:

Architecture conflict exists.

Module ownership is unclear.

Working Rules conflict.

Development Plan conflict.

Frozen Core modification required.

Missing project context.

Instead of guessing,

ask a question.

---

# Forbidden Behaviour

Never

Guess architecture.

Invent abstraction.

Create utility without second use case.

Modify Frozen Core.

Rewrite Java Standard Library.

Change public API during refactor.

Optimize without evidence.

Ignore Working Rules.

---

# Prompt Checklist

Before answering, verify:

□ Correct prompt type.

□ Correct scope.

□ Correct modules.

□ Correct architecture.

□ Correct documents consulted.

□ No forbidden modification.

□ Behaviour preserved.

□ Output matches requested phase.

---

# Final Principle

The prompt is not the source of truth.

Project documentation is the source of truth.

If a prompt conflicts with project documentation,

follow the documentation.

If documentation conflicts with itself,

stop and ask.

Never guess.