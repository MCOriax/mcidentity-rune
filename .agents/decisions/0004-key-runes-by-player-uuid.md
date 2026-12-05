---
name: 0004 Key Runes by Player UUID
description: Equipped runes are keyed by the player's own UUID and the worn profession only gates access.
tags:
  - agents/decision
  - area/storage
date: 2026-11-14
status: accepted
related:
  - "[[rune-data-model]]"
  - "[[mcidentity-integration]]"
  - "[[2026-11-14-profession-wearing]]"
---

# 0004 Key Runes by Player UUID

## Context

MCIdentity 5.0.0 gives each player one character keyed by their UUID, wearing one profession at a time.

## Decision

`identity_equipped_runes` is keyed by `player_uuid` on every backend. The add-on reads only `IdentityProvider#getActiveProfession(UUID)` through `ProfessionSource`. The base `player` profession has no rune slots. No migration and no legacy support were added.

## Consequences

- The minimum core version is 5.0.0 (`MINIMUM_CORE_VERSION`).
- Runes follow the player whichever profession they wear. With no worn profession the plugin shows and writes nothing.

## Evidence

- [[2026-11-14-profession-wearing]]
- [[mcidentity-integration]]
