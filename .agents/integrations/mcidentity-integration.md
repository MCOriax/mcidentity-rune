---
name: MCIdentity Integration
description: How this add-on reads the player's worn profession from the core MCIdentity plugin.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[hard-dependencies]]"
source-paths:
  - bukkit/
  - common/
  - gradle.properties
updated: 2026-12-24
---

# MCIdentity Integration

MCIdentity is a **hard dependency**. It owns professions and stats. This add-on
takes two things from it: which profession a player wears, and the storage
helpers the MCIdentity family shares ([[hard-dependencies|Hard Dependencies]]).

## The contract

* MCIdentity keeps the worn profession in RAM. `MCIdentityProvider.getActiveProfession(UUID)`, loaded
  from the services manager, reads it from any thread.
* Never read MCIdentity's database, its config, or its item formats, and never
  write to any of them. See [[storage-ownership]].

## The binding

* `MCIdentityRuneLifecycle` passes that method to `MCIdentityRuneService` as a
  function, so the rune logic is tested without the core.
* `MCIdentityRuneService.activeProfession(UUID)` is the only place that asks.
  Empty means "no worn profession", which shows and writes nothing.

## Keyed by the player

A player has one character and wears one profession at a time. Every row this
plugin stores is keyed by the player's own UUID; the worn profession only decides
whether runes can be used (the base `player` profession has no rune slots).
