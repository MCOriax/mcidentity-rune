---
name: provider-contract
description: Design standards for the public contracts other plugins compile against.
---

# API: Provider Contract

The `api` module is what integrating plugins compile against. Treat it as a
published surface.

## Standards

* **Pure Java.** No Bukkit or Folia types cross this boundary.
* **Async by default.** Anything that touches storage returns a
  `CompletableFuture`. A synchronous accessor is only acceptable for a RAM-only
  cache read, and must say so in its javadoc.
* **Identity-keyed.** Every method takes an identity UUID, never a player UUID.
  The signature is where that distinction gets enforced.
* **Optional over null.** Absent data is `Optional.empty()` or an empty map.

## Compatibility

* Adding a method to a published interface is a breaking change for
  implementors. Prefer a default method, or a new interface.
* Renaming a record component changes the accessor name and breaks callers.
* Every change here needs a matching update to `wiki/api.md` and a version bump.
