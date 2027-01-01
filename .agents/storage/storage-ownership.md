---
name: Storage Ownership
description: The rule that this plugin owns its own tables and never touches another plugin's.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-abstraction]]"
  - "[[schema-migrations]]"
source-paths:
  - common/
updated: 2027-01-01
---

# Storage Ownership

## Rule

This plugin creates, migrates, reads, and writes **`identity_runes` and `identity_equipped_runes`**. It touches no
other table, in no other schema, owned by no other plugin.

## Why

The MCIdentity ecosystem is deliberately split into a core plugin plus add-ons.
That split is only real if each plugin owns its own data:

* A shared table would make the two plugins' release cycles depend on each other
  — exactly what decoupling was meant to end.
* The core plugin's schema can change without warning. Reading it would make
  this add-on break on somebody else's upgrade.
* An add-on that can be uninstalled cleanly must have data that can be dropped
  cleanly.

## The one thing read from the core plugin

Whether a player is loaded, and with MCIdentityProfessions the profession they wear. Both are in-memory lookups
through a provider, never a database read. See
[[mcidentity-integration]].

## Enforcement

* No SQL in this repository may name a table outside `identity_runes` and `identity_equipped_runes`.
* Never `JOIN` onto any core table, such as `player_stats` or
  `player_professions`. Store the player UUID and treat it as an opaque key.
* A foreign key onto a core table is forbidden for the same reason: it couples
  the schemas and blocks independent upgrades.
* Deleting this plugin's tables must never orphan or corrupt core data.
