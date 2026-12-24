---
name: Folia Threading Model
description: Folia's regionised threading and the PlatformScheduler abstraction used to stay correct on it.
tags:
  - agents/domain
  - area/threading
related:
  - "[[async-first-policy]]"
source-paths:
  - bukkit/
updated: 2026-12-23
---

# Folia Threading Model

Folia partitions the world into independently ticking regions, each owned by its
own thread. There is no single "main thread".

## Consequences for this plugin

* Persistence is asynchronous and returns on an executor thread. Anything that
  then touches a player, an inventory, or the world must hop back with
  `PlatformScheduler.runForEntity(player, ...)`.
* Opening a GUI or updating an item is
  entity-bound work. Doing it straight from a database callback is a bug that
  only shows up on Folia.
* Event handlers already run on the owning region thread, so a read inside a
  listener needs no hop.

## The abstraction

* `bukkit` targets the plain spigot-api and cannot reference Folia types, so it
  schedules through `PlatformScheduler`.
* `PlatformScheduler` comes from MCLibs. `PlatformSchedulers.create(plugin)`
  returns the Folia or the Bukkit one, bound to this plugin's own instance.
* `MCIdentityRuneLifecycle` creates it once at enable and hands it to the classes
  that need it. There is no static registry.
