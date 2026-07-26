# Fixture Template Specification

---

## 1. Directory Structure

Every crawler module must maintain reference fixtures in `docs/assets/html/<domain>/`:

```
docs/assets/html/<domain>/
├── <domain>-<id>-full.html
├── <domain>-<id>-full.manifest.json
├── <domain>-<id>-full.notes.md
└── INDEX.md
```

---

## 2. Manifest Schema Template (`<domain>-<id>-full.manifest.json`)

```json
{
  "fixtureName": "<domain>-<id>-full.html",
  "entityType": "<domain>",
  "pageState": "full",
  "source": {
    "originalUrl": "https://nar.netkeiba.com/<domain>/<id>",
    "finalUrl": "https://nar.netkeiba.com/<domain>/<id>"
  },
  "capture": {
    "capturedAt": "",
    "browser": "",
    "encoding": "UTF-8",
    "notes": "Placeholder. Replace with live capture."
  },
  "consumer": {
    "parser": "com.trung.crawler.<domain>.<Domain>Parser",
    "tests": [
      "com.trung.crawler.<domain>.<Domain>ParserTest"
    ]
  },
  "fixtureVersion": "1.0",
  "fixtureType": "placeholder",
  "status": "pending-capture",
  "parserVersion": "1.0",
  "moduleOwner": "<domain>"
}
```

---

## 3. Fixture Index Template (`INDEX.md`)

```markdown
# <domain> — Fixture Index

---

# Module

`com.trung.crawler.<domain>`

---

# Purpose

This directory contains HTML fixtures for <domain> pages.

---

# Current Fixtures

| Fixture | State | Type | Status |
|---|---|---|---|
| `<domain>-<id>-full` | full | placeholder | pending-capture |

---

# Planned Future Fixtures

- `<domain>-<id>-empty`
- `<domain>-<id>-maintenance`
- `<domain>-<id>-missing-table`

---

# Parser

`com.trung.crawler.<domain>.<Domain>Parser`

---

# Related Documents

- [README.md](../README.md)
- [collection-guideline.md](../collection-guideline.md)
```
