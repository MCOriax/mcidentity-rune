---
name: Module Isolation
description: Constraint keeping api and common pure Java, with Minecraft types confined to platform modules.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[provider-contract]]"
source-paths:
  - api/
  - common/
  - bukkit/
updated: 2026-12-23
---

# Module Isolation

Strict architectural constraint on module boundaries.

## Rule

* The `api` and `common` modules are **pure Java**. They must NEVER import a
  Bukkit, Paper, Spigot, or Folia type.
* All Minecraft-specific logic — the GUI, listeners, and commands — is confined
  to the `bukkit` module. `platforms:engine` holds only resources.

## Why

* Keeps the data layer and contracts unit-testable without a running server.
* Lets the same core run unchanged across SpigotMC, PaperMC, and Folia.
* Prevents platform quirks from leaking into persistence or the public API.

## Enforcement

* If core logic seems to need a Minecraft type, invert the dependency: expose a
  pure interface and implement it in `bukkit`. `RuneToolPort` in `tools`,
  implemented by `BukkitRuneToolPort`, is the reference example.
* Threading concerns belong to the `PlatformScheduler` abstraction, not to
  `common`.
