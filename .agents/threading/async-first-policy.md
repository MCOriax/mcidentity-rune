---
name: Async-First Policy
description: Rules keeping the game thread free of database work.
tags:
  - agents/domain
  - area/threading
related:
  - "[[folia-threading-model]]"
source-paths:
  - bukkit/
  - common/
updated: 2026-12-05
---

# Async-First Policy

## Rules

* Every database call runs on this plugin's own executor. Never issue one from a
  listener, a command, or a GUI click handler directly.
* Never `join()` or `get()` a future on a game or region thread. Chain a
  callback instead.
* Results that touch a player, an inventory, or the world hop back with
  `Schedulers.runForEntity(player, ...)` before doing so.
* Long or repeating work uses `Schedulers.runAsyncAtFixedRate`.

## Anti-patterns

* Querying inside a per-tick task or a movement handler.
* Re-reading the same row several times within one interaction.
* Opening a GUI synchronously and filling it from a blocking query.
* Holding a lock across a database call.
