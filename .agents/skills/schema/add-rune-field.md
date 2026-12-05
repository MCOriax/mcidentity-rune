---
name: Add a Rune Field
description: Add a column or document field to the rune tables on every storage backend without breaking existing rows. Use when a rune needs a new stored value.
tags:
  - agents/skill
  - area/storage
related:
  - "[[rune-data-model]]"
  - "[[schema-migrations]]"
  - "[[change-tags]]"
updated: 2026-12-05
---

# Add a Rune Field

Adds a stored rune value to a schema that live servers already hold rows in.

## When to Use

- A rune needs a new stored value in `identity_runes` or `identity_equipped_runes`.

## Prerequisites

- Read [[rune-data-model]] and [[schema-migrations]].

## Steps

1. Justify the field. It must describe a rune. Anything about the player's character or profession belongs to the core plugin.
2. Make it nullable with a sensible default, because rows written by earlier versions do not have it.
3. Add it to every backend in one change: the three SQL dialects, the MongoDB document shape and the central server contract.
4. Extend the model in `api`. A record component rename breaks integrators ([[provider-contract]]).
5. Test the round trip, the absent-value fallback and a malformed value.
6. Document it in `wiki/reference/database.md` and [[rune-data-model]], and tag the pull request as a schema change ([[change-tags]]).

## Verification

```bash
./gradlew :common:test
```

## Troubleshooting

> [!warning] Never rename or repurpose an existing column
> Never make a new column `NOT NULL` without a default.

## Related

- [[add-storage-backend|Add a Storage Backend]]
