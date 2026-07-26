# Module Decision Matrix

Version: 1.0

---

# Purpose

This document is a decision tree for engineers and AI agents.

It answers one question:

> "I need to implement feature X.
Which module should own it?"

Never guess.

Always follow this decision matrix before writing code.

If no path matches,

STOP.

Ask before coding.

---

# Decision Tree

```

```
Need to add code?

        │
        ▼

Is it UI?

        │
┌──────┴──────┐
│             │
YES           NO
│             │
▼             ▼

UI Layer    Continue

```

---

# UI

Need

```
Button

TableView

Dialog

ProgressBar

JavaFX Event
```

↓

Owner

```
ui/
```

Never

```
Crawler

Parser

Retrofit

Database

Business
```

---

# Thread

Need

```
ExecutorService

Future

Progress

Cancellation

Thread
```

↓

Owner

```
task/
```

Never

```
Parser

Mapper

Retrofit

Database

```

---

# Browser

Need

```
Chrome

WebDriver

Browser

HTML

Page

Navigation

```

↓

Question

```
Need HTML only?

```

YES

↓

```
HtmlProvider
```

NO

↓

```
Ask
```

---

# HTML

Need

```
DOM

Selector

Element

HTML parsing

```

↓

Owner

```
Parser
```

Never

```
Mapper

Retrofit

Business

```

---

# URL

Need

```
Resolve URL?

```

↓

Use

```
UrlResolver
```

Never

```
substring()

split()

replace()

manual string concat
```

---

Need

```
Extract ID

Extract Query

Extract Path

```

↓

Use

```
UrlPathExtractor
```

Never

```
split("?")

split("/")

regex

substring()
```

---

# Mapping

Need

```
Node

↓

Model

```

↓

Owner

```
Mapper
```

Allowed

```
Field mapping

UrlResolver

UrlPathExtractor

Null skip
```

Forbidden

```
Jsoup

Selenium

Retry

Backend

Database
```

---

# Business Logic

Need

```
Validation

Business Rule

Decision

```

↓

Question

```
Backend?

```

YES

↓

Backend

NO

↓

Ask

---

# Backend Communication

Need

```
HTTP

Retrofit

API

Authentication

Serialization
```

↓

Owner

```
retrofit/
```

Never

```
Crawler

Parser

Mapper
```

---

# Retry

Need retry?

↓

Question

```
Retry HTML?

Retry Backend?

```

HTML

↓

Decorator

Backend

↓

Retrofit Layer

Never

```
Parser

Mapper

Model

```

---

# Logging

Need

```
Business log?

```

↓

Crawler

Need

```
Technical log?

```

↓

Current module

Never

```
Model

DTO

Utility
```

---

# Exception

Need

```
Failure Type

```

↓

exception/

Need

```
Recover?

```

↓

Caller

Never

```
Exception handles recovery.
```

---

# New Utility

Need utility?

↓

Question

```
Stateless?

```

YES

↓

Question

```
Pure Function?

```

YES

↓

Question

```
Already exists?

```

YES

↓

Reuse

NO

↓

Question

```
Second use case exists?

```

NO

↓

Don't create.

YES

↓

crawler.common

---

# New Base Class

Need new abstract class?

↓

Question

```
Second implementation exists?

```

NO

↓

Don't create.

YES

↓

Question

```
Shared algorithm?

```

NO

↓

Don't create.

YES

↓

crawler.core

---

# New Module

Need new package?

↓

Question

```
Existing module can own it?

```

YES

↓

Reuse

NO

↓

Question

```
Different responsibility?

```

NO

↓

Don't create.

YES

↓

Discuss first.

---

# Performance

Need optimization?

↓

Question

```
Measured?

```

NO

↓

Don't optimize.

YES

↓

Question

```
Bottleneck confirmed?

```

NO

↓

Don't optimize.

YES

↓

Optimize.

---

# Standard Library

Need to implement utility?

↓

Question

```
Java already has it?

```

YES

↓

Use Java.

NO

↓

Implement.

Examples

```
URI.resolve()

Objects.requireNonNull()

Collections

Path

Files

```

---

# Testing

Need test?

↓

Question

```
Testing behaviour?

```

YES

↓

Good.

Testing implementation?

↓

Don't.

Example

GOOD

```
Input

↓

Output
```

BAD

```
private method

helper

implementation detail
```

---

# Before Commit

Answer all questions.

□ Which module owns this?

□ Am I violating module boundary?

□ Am I duplicating existing code?

□ Does Java already provide this?

□ Is this a second real use case?

□ Is this changing public behaviour?

□ Am I testing behaviour instead of implementation?

□ Am I following Development Plan?

□ Am I following Architecture Principles?

□ If I remove this code tomorrow,
will the feature still work?

YES

↓

The code probably doesn't belong.

---

# Final Rule

When multiple answers seem possible,

DO NOT GUESS.

Stop.

Explain the ambiguity.

Ask before coding.

Architecture consistency is more important than writing code quickly.
