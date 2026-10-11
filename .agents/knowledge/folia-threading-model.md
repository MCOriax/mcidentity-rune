---
name: folia-threading-model
description: Folia's regionised threading and the PlatformScheduler abstraction used to stay correct on it.
---

# Knowledge: Folia Threading Model

Folia partitions the world into independently ticking regions, each owned by its
own thread. There is no single "main thread".

## Consequences for this plugin

* Persistence is asynchronous and returns on an executor thread. Anything that
  then touches a player, an inventory, or the world must hop back with
  `Schedulers.runForEntity(player, ...)`.
* Opening a GUI, updating an item, or applying a cosmetic to a player is
  entity-bound work. Doing it straight from a database callback is a bug that
  only shows up on Folia.
* Event handlers already run on the owning region thread, so a read inside a
  listener needs no hop.

## The abstraction

* `bukkit` targets the plain spigot-api and cannot reference Folia types, so it
  schedules through `PlatformScheduler`.
* `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` come from the
  core plugin's `bukkit` module (`compileOnly`, core 4.2.0 or newer).
  `platforms:foliamc` supplies `FoliaPlatformScheduler`, which implements the
  core's interface; Spigot and Paper share the core's `BukkitPlatformScheduler`.
  The universal engine jar detects the server at enable time and installs the
  right one.
* This registry is owned by this plugin and bound to its own `Plugin` instance.
  Never schedule through the core plugin's registry.
