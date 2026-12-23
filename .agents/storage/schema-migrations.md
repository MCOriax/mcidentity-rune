---
name: Schema Migrations
description: Automatic schema creation and the rules for evolving it compatibly.
tags:
  - agents/domain
  - area/storage
related:
  - "[Add a Rune Field](../skills/add-rune-field/SKILL.md)"
  - "[[storage-ownership]]"
source-paths:
  - common/
updated: 2026-12-23
---

# Schema Migrations

## Rules

* The schema is created automatically on first start and re-run on every start.
  Every statement must be idempotent (`CREATE TABLE IF NOT EXISTS`), so a
  restart is never destructive.
* Schema initialization is the one operation allowed to fail loudly: a server
  with no schema cannot work, and silently continuing would corrupt state.
* Adding a column means adding it to **every** backend in the same change —
  SQLite, MySQL, PostgreSQL, and the MongoDB document shape — plus the central
  server contract.
* `CREATE TABLE IF NOT EXISTS` leaves an existing table alone, so a new column also
  needs an idempotent `ALTER TABLE` for the servers that already run the plugin.
  None is needed today: every released version created the current columns.
* Never drop or rename a column that an older release wrote. Add a new one and
  leave the old in place unless the user explicitly asks for the destructive
  change.
* A destructive migration needs an explicit decision from the user and a warning
  in the release notes stating what is lost and that it is not recoverable.

## Ownership

Only `identity_runes` and `identity_equipped_runes`. Never issue DDL against a table this plugin does not own.
