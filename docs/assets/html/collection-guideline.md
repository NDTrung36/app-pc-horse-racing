# HTML Fixture Collection Guideline

Version: 1.0

---

# Purpose

This document defines the official procedure for collecting HTML fixtures.

The goal is to ensure every fixture is reproducible and consistent.

---

# Capture Workflow

```text
Open Page

↓

Wait Until Ready

↓

Verify Expected Elements

↓

Capture HTML

↓

Save Fixture

↓

Create Manifest
```

---

# Capture Requirements

Always capture using the production crawler path.

Never use

- browser "View Source"
- copied HTML
- manually edited HTML

Use the exact HTML returned by Selenium after all waits complete.

---

# Selenium Requirements

Before capturing

wait for

- document.readyState == complete
- required page element exists
- AJAX content loaded
- redirects completed

Do not capture intermediate states.

---

# Naming Convention

```
entity-businessId-state.html
```

Examples

```
horse-2024103830-full.html

calendar-2026-07-empty.html
```

---

# Capture States

| State | Description |
|--------|-------------|
| full | Normal page |
| partial | Missing optional sections |
| empty | Valid page without data |
| redirect | Redirect page |
| maintenance | Maintenance page |
| missing-table | Required table absent |
| malformed-row | Invalid row structure |

---

# Encoding

Always save

UTF-8

Never convert encoding.

Never normalize whitespace.

---

# Storage Rules

One fixture

↓

One HTML file

↓

One manifest

Example

```text
horse/

horse-2024103830-full.html

horse-2024103830-full.manifest.json
```

---

# Capture Metadata

Every fixture must record

- original URL
- final URL
- capture date
- parser
- page state
- browser
- notes

---

# Versioning

Never overwrite fixtures.

If HTML changes

↓

capture a new fixture.

Never edit history.

---

# Validation

After capture

verify

- HTML opens
- parser can consume it
- encoding preserved
- manifest valid

---

# Anti-Patterns

Never

- hand-edit HTML
- remove scripts
- remove styles
- simplify DOM
- fabricate pages
- merge two captures into one