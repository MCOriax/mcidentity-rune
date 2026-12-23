---
name: folia-compatibility-check
description: Review a diff for Folia region-threading violations. Use when a change touches storage, a GUI or scheduling.
metadata:
  tags: agents/skill area/threading
  related: "folia-threading-model async-first-policy"
  updated: "2026-12-23"
---

# Check Folia Compatibility

Finds code that is correct on Spigot and Paper but breaks on Folia's region threads.

## When to Use

- A diff touches storage calls, GUI code, listeners or scheduling.

## Prerequisites

- Read [[folia-threading-model]] and [[async-first-policy]].

## Steps

For each changed file, answer:

1. Does it issue a database call? If so, is it on the plugin's `DatabaseWorker` rather than the calling thread?
2. Does a database callback touch a `Player`, an `Inventory` or the world? If so, is it wrapped in `PlatformScheduler.runForEntity(player, ...)`?
3. Does anything call `join()`, `get()` or block on a future from a listener, command or click handler?
4. Does anything reference `Bukkit.getScheduler()` or `Bukkit.getOnlinePlayers()` directly instead of `PlatformScheduler`?
5. Is any lock held across a database call?

Report each violation with the file, the line and the correct scheduling call.

## Verification

```bash
./gradlew build
```

## Related

- [Implement a Feature](../feature-implementation-steps/SKILL.md)
