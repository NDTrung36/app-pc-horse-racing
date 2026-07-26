# Project Dictionary

Version: 1.0

---

# Purpose

This document defines every important business and technical term used in the Horse Racing project.

Its goals are:

- Establish a shared vocabulary.
- Prevent misunderstanding.
- Ensure every developer and AI agent uses the same terminology.
- Eliminate ambiguous names.

If a term is not defined here,

do not invent its meaning.

Ask first.

---

# Naming Rules

Every term must have exactly one meaning.

One concept

↓

One name.

Never use two names for the same concept.

Never use one name for two concepts.

---

# Business Terms

---

## Calendar

### Definition

A monthly page listing race days.

Example

```
https://nar.netkeiba.com/top/calendar.html
```

### Responsibility

Discover race days.

### Contains

Race List URLs.

### Does NOT Contain

Horse information.

Race result.

Race detail.

---

## Race Day

### Definition

One racing date.

Example

```
2024-05-01
```

A Race Day contains multiple Race Lists.

---

## Race List

### Definition

One race meeting page.

Example

```
race_list.html
```

Contains

- race links
- meeting information

Does NOT contain

Horse profile.

Trainer profile.

---

## Race

### Definition

One individual race.

Examples

```
Race 1

Race 2

Race 3
```

Contains

Race metadata.

Distance.

Surface.

Weather.

---

## Race Detail

### Definition

One horse result inside one race.

Represents

```
Horse

+

Race

+

Result
```

One Race contains many Race Details.

---

## Horse

### Definition

Horse master data.

Represents the horse itself.

Contains

Horse profile.

Owner.

Trainer.

Breeder.

Birthday.

---

## Horse Profile

### Definition

Detailed information page of a Horse.

Source

db.netkeiba

Produces

Horse model.

---

## Horse History

### Definition

Historical race records of a horse.

Not part of current scope.

---

## Trainer

### Definition

Trainer master data.

Represents one trainer.

---

## Jockey

### Definition

Jockey master data.

Represents one jockey.

---

## Owner

### Definition

Horse owner.

Master data.

---

## Breeder

### Definition

Horse breeder.

Master data.

---

# Technical Terms

---

## HTML

Raw page source.

Produced by

HtmlProvider.

Consumed by

Parser.

---

## Node

Intermediate parsing object.

Parser output.

Mapper input.

Never sent to Backend.

---

## Model

Project domain object.

Represents crawler output.

Current project uses Model as Retrofit DTO.

---

## DTO

Backend transfer object.

Current frontend Model equals DTO.

---

## Parser

Converts

```
HTML

↓

Node
```

Never produces Model.

---

## Mapper

Converts

```
Node

↓

Model
```

Never parses HTML.

---

## HtmlProvider

Produces

```
HTML String
```

Never parses.

---

## Crawler

Coordinates

HtmlProvider

↓

Parser

↓

Mapper

Produces Model.

---

## Task

Owns background execution.

Never owns business logic.

---

## Utility

Stateless helper.

Example

```
UrlResolver

UrlPathExtractor
```

---

## Core

Framework contracts.

Frozen.

Never contains business logic.

---

# Data Flow Terms

---

## Discovery

Finding information from website.

Order

Calendar

↓

Race List

↓

Race

↓

Horse

↓

Trainer

↓

Owner

↓

Breeder

↓

Jockey

---

## Mapping

Converting

```
Node

↓

Model
```

---

## Persistence

Sending Model to Backend.

Backend owns UPSERT.

Crawler never owns persistence.

---

# Common Confusions

---

## Race vs Race Detail

Race

```
One race.
```

Race Detail

```
One horse result inside that race.
```

---

## Horse vs Horse Profile

Horse

```
Entity.
```

Horse Profile

```
Page used to build Horse.
```

---

## HTML vs Node

HTML

```
Raw text.
```

Node

```
Parsed object.
```

---

## Parser vs Mapper

Parser

```
HTML

↓

Node
```

Mapper

```
Node

↓

Model
```

---

## Model vs DTO

Current project

```
Model

=

DTO
```

Future

May become different.

---

## Calendar vs Race List

Calendar

```
Month page.
```

Race List

```
Meeting page.
```

Calendar discovers Race Lists.

---

## Discovery vs Persistence

Discovery

Crawler responsibility.

Persistence

Backend responsibility.

---

# Naming Conventions

Use

```
Horse

Trainer

Owner

Breeder

Race

RaceDetail
```

Avoid

```
HorseInfo

HorseData

TrainerInfo

RaceObject

DataModel

UtilityManager

HelperProcessor
```

unless officially defined.

---

# Glossary Matrix

| Term | Layer | Produced By | Consumed By |
|-------|-------------|-------------|-------------|
| HTML | HtmlProvider | HtmlProvider | Parser |
| Node | Parser | Parser | Mapper |
| Model | Mapper | Mapper | Retrofit |
| DTO | Backend | Retrofit | Backend |
| Race | Business | Mapper | Backend |
| RaceDetail | Business | Mapper | Backend |
| Horse | Business | Mapper | Backend |
| Trainer | Business | Mapper | Backend |
| Owner | Business | Mapper | Backend |
| Breeder | Business | Mapper | Backend |
| Jockey | Business | Mapper | Backend |

---

# Final Rule

Never redefine a term already defined in this document.

When introducing a new business concept:

1. Add it to Project_Dictionary.md.
2. Update Module Guidelines if ownership changes.
3. Update Data Contract if data changes.

Documentation is the single source of truth.