---
name: Add Rune Field
description: Steps for adding a field to the rune schema compatibly.
---

# Skill: Add a Rune Field

Adding a column changes a schema that live servers already hold rows in.

## Steps

1. **Justify it.** The field must describe a rune. Anything describing the
   player's character or profession belongs to the core plugin.
2. **Make it nullable** with a sensible default. Rows written by earlier
   versions will not have it.
3. **Add it to every backend in one change** — the three SQL dialects, the
   MongoDB document shape, and the central server contract.
4. **Extend the model** in `api`, remembering that a record component rename
   breaks integrators.
5. **Test** the round trip, the absent-value fallback, and a malformed value.
6. **Document** it in `wiki/reference/database.md` and
   [Rune Data Model](../../knowledge/rune-data-model.md), and tag the pull request as
   a schema change (see [Change Tags](../../git/change-tags.md)).

## Never

* Rename or repurpose an existing column.
* Make a new column `NOT NULL` without a default.
