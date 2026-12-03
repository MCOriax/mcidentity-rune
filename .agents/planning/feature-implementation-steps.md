---
name: Feature Implementation Steps
description: Bottom-up planning template for implementing a feature in this repository.
---

# Planning: Feature Implementation Steps

Work bottom-up so each layer is testable before the next depends on it.

1. **Contract (`api`).** Add or extend the pure model type or interface. No
   Bukkit or Folia imports.
2. **Persistence (`common`).** Extend the storage contract, then implement it in
   **every** backend in the same change — the three SQL dialects, MongoDB, and
   the central server client.
3. **Schema.** Add the DDL idempotently, and check
   [`../database/schema-migrations.md`](../database/schema-migrations.md) before
   changing an existing column.
4. **Platform wiring (`bukkit`).** GUI, listeners, commands, and events. Hop back
   onto the owning thread before touching a player.
5. **Entry points (`platforms:*`).** Only if the feature needs new registration
   or a new `plugin.yml` entry.
6. **Docs.** Update the matching `wiki/` page in the same pull request (see
   [Wiki Sync Rules](../docs/wiki-sync-rules.md)).

## Before starting

* Confirm the feature belongs to this add-on and not to the core plugin. If it
  is about professions, stats, or sessions, it is not ours.
* Confirm it needs a new column before adding one; a config setting is often the
  right answer instead.
