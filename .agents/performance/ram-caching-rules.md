---
name: RAM Caching Rules
description: When to cache runes in memory and how to keep the cache honest.
---

# Performance: RAM Caching Rules

## Rules

* Cache only what a hot path actually needs, keyed by **identity** UUID.
* A write updates RAM and the database together. Never let them drift: if the
  write fails, the cache entry must not claim success.
* Drop a player's cached entries when they disconnect, and when they swap
  identity — a stale entry after a swap shows the wrong runes.
* Never cache across a plugin reload; rebuild from the database on enable.

## Anti-patterns

* Caching by player UUID. Identity is the key; player is not.
* Treating an empty cache entry as "no data" when it only means "not loaded".
* Unbounded maps that grow with the number of identities ever seen.
