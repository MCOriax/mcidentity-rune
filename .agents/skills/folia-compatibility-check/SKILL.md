---
name: folia-compatibility-check
description: Review a diff for Folia region-threading violations. Use when a change touches storage, a GUI or scheduling.
metadata:
  tags: agents/skill area/threading
  related: "folia-threading-model async-first-policy"
  updated: "2026-12-24"
---

# Check Folia Compatibility

Finds code that is correct on Spigot and Paper but breaks on Folia's region threads. Folia has no single main thread: each region and entity has its own.

## When to Use

- A diff touches storage calls, GUI code, listeners or scheduling.

## Steps

For each changed file, answer:

1. Does it call the database? Is that on the `DatabaseWorker` (through the provider), not the calling thread?
2. Does a future callback touch a `Player`, an `Inventory` or the world? Is it wrapped in `PlatformScheduler.runForEntity(player, ...)`?
3. Does a listener, command or click handler call `join()`, `get()` or otherwise block?
4. Does anything use `Bukkit.getScheduler()` directly instead of the MCLibs `PlatformScheduler` that `MCIdentityRuneLifecycle` creates?
5. Is a lock held across a database call?

Report each violation with the file, the line and the correct call.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.
