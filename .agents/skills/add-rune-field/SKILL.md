---
name: add-rune-field
description: Add a column or document field to the rune tables on every storage backend without breaking existing rows. Use when a rune needs a new stored value.
metadata:
  tags: agents/skill area/storage
  related: "rune-data-model schema-migrations change-tags"
  updated: "2026-12-24"
---

# Add a Rune Field

Adds a stored value to a schema that live servers already hold rows in. `identity_runes` has `id`, unique `system_code`, `display_name` and `item`. `identity_equipped_runes` is keyed by `(player_uuid, slot_number)` with `rune_id` and `updated_at`.

## When to Use

- A rune needs a new stored value.

## Steps

1. Justify the field. It must describe a rune. Anything about the character or profession belongs to MCIdentity.
2. Make it nullable with a sensible default: rows written by earlier versions do not have it. Never drop, rename or repurpose a column.
3. Add it to every backend in one change: the SQLite, MySQL and PostgreSQL DDL in `common/db/`, an idempotent `ALTER TABLE` for existing tables, the MongoDB document and the central server client. Bind every value.
4. Extend the model in `api/model/`. Its accessors are a public contract.
5. Add the parameter or function to `MCIdentityRuneProvider` (one call) and `IMCIdentityRuneDB`, then update `skills/`.
6. Test the round trip in `SQLiteRuneRoundTripTest`, with an absent and a malformed value.
7. Update `wiki/reference/database.md` and `wiki/reference/api.md`. Say at the top of the pull request that it changes the schema and what happens to existing rows.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.

## Related

- [Add a Provider Function](../add-provider-function/SKILL.md)
