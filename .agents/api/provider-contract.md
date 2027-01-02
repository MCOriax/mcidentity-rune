---
name: Provider Contract
description: Design standards for MCIdentityRuneProvider, the one API file, and the published api module.
tags:
  - agents/domain
  - area/api
related:
  - "[[module-isolation]]"
  - "[[rune-data-model]]"
source-paths:
  - api/
  - common/
updated: 2026-12-24
---

# Provider Contract

`common/.../MCIdentityRuneProvider` is the whole API. Other plugins load it from Bukkit's
services manager; `MCIdentityRuneLifecycle` registers it in `start` and unregisters it in
`stop` before storage shuts down. The `api` module holds the models and the storage
contract.

## The API file

* Each function checks at most its arguments, makes one call and returns. No loop, stream,
  cache, log or file access. `MCIdentityRuneProviderTest` reads the source and enforces it.
  Code lower-casing lives in `common/RuneCodes`.
* The Javadoc there is the only description of a function.
* Functions: `createRune`, `getRunes`, `getEquippedRunes`, `equipRune`, `setEquippedRune`, `renameRune`, `deleteRune`.

## Standards

* **Pure Java.** No Bukkit or Folia types cross the `api` boundary.
* **Async by default.** Anything that touches storage returns a
  `CompletableFuture`. A synchronous accessor is only acceptable for a RAM-only
  cache read, and must say so in its javadoc.
* **Player-keyed.** Every slot method takes the player's own UUID
  (`playerUuid`), since each player has one character.
* **Optional over null.** Absent data is `Optional.empty()` or an empty map.

## Compatibility

* Adding a method to a published interface is a breaking change for
  implementors. Prefer a default method, or a new interface.
* Renaming a record component changes the accessor name and breaks callers.
* Every change here needs a matching update to `wiki/reference/api.md`.
