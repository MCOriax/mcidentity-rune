---
name: RAM Caching Rules
description: Why MCIdentityRune holds no rune cache today, and the rules any future cache must follow.
tags:
  - agents/domain
  - area/storage
related:
  - "[[rune-data-model]]"
source-paths:
  - bukkit/
updated: 2026-12-05
---

# RAM Caching Rules

## Today

There is no rune cache. `MCIdentityRuneService` reads equipped runes from
storage, asynchronously, for each interaction. The worn profession is read from
the core's in-memory provider and is not cached here either.

## If a cache is added

* Key it by the player's own UUID, the same key as `identity_equipped_runes`.
* A write updates RAM and the database together. If the write fails, the cache
  entry must not claim success.
* Drop a player's entries when they disconnect.
* Never cache across a plugin reload; rebuild from storage on enable.
* An empty entry means "not loaded", not "no runes".
