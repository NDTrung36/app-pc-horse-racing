# ADR (Architecture Decision Records)

Version: 1.0

---

# Purpose

Architecture Decision Records (ADR) document important architectural decisions made during the project.

Every decision recorded here is considered part of the project's architecture.

An ADR answers one question:

> "Why was this decision made?"

It does NOT explain implementation details.

It does NOT replace Development Plan.

It does NOT replace Working Rules.

---

# Why ADR Exists

Source code shows WHAT.

Development Plan shows WHERE we are going.

Working Rules show HOW we work.

ADR records WHY a decision exists.

Without ADR:

Future developers may remove or redesign architecture because they do not understand its original intent.

---

# When to Create an ADR

Create an ADR when a decision:

- changes architecture
- affects multiple modules
- introduces a reusable pattern
- freezes an important design
- has multiple valid alternatives
- is likely to be questioned in future

Do NOT create ADRs for:

- formatting
- naming preference
- refactoring with no architectural impact
- bug fixes

---

# ADR Lifecycle

Proposed

↓

Accepted

↓

Implemented

↓

Superseded

↓

Deprecated

---

# ADR Naming

ADR files use sequential numbering.

Example

ADR-001-Parser-Mapper.md

ADR-002-Utility-Class.md

ADR-003-Frozen-Core.md

Never rename an existing ADR.

If architecture changes,

create a new ADR.

Do not edit history.

---

# Required Sections

Every ADR must contain:

1. Status
2. Context
3. Decision
4. Alternatives
5. Consequences
6. Examples
7. Related Documents

---

# ADR Template

# ADR-XXX Title

Status

Accepted

---

## Context

Why this problem exists.

What architectural problem needed to be solved.

---

## Decision

Describe the chosen solution.

State it clearly.

---

## Alternatives Considered

Option A

Pros

Cons

Option B

Pros

Cons

Explain why they were rejected.

---

## Consequences

Positive

Negative

Trade-offs

Future limitations

---

## Examples

Examples from this project.

Never use generic examples.

---

## Related Documents

Development Plan

Working Rules

Architecture Principles

Module Guidelines

---

# Current ADR List

ADR-001

Parser / Mapper Separation

ADR-002

Model == DTO

ADR-003

Backend Owns Persistence

ADR-004

Utility Classes

ADR-005

Frozen Core

ADR-006

Crawler Pipeline

ADR-007

Exception Hierarchy

ADR-008

Thread Ownership

ADR-009

Module Boundaries

ADR-010

Standard Library First

---

# Rule

Never implement architecture first.

Record the architectural decision first.

Then implement it.

If implementation conflicts with an accepted ADR,

the ADR wins.

---

# Final Principle

Architecture evolves.

Architecture history must never disappear.

ADR is the permanent memory of architectural decisions.