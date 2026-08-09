---
name: repository-rules
description: Rules specific to the MCIdentityRune add-on plugin repository.
---

# Repository-specific rules — mcidentity-rune

This repository is the **MCIdentityRune Minecraft plugin**: a Gradle multi-project
build (`api`, `common`, `bukkit`, `platforms:*`) that ships runes across
SpigotMC, PaperMC, and Folia. It is an **add-on** to the core MCIdentity plugin,
not a fork of it. Read
[`../../wiki/information/architecture.md`](../../wiki/information/architecture.md)
for the module and package layout before making changes.

## Build and test commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module and run the test suite. |
| `./gradlew :common:test` | Run the data-layer tests. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal shaded jar. |

The Gradle wrapper is committed; never invoke a system-installed `gradle`.

## Rules

* **Own your tables, only your tables.** This plugin creates and owns `identity_runes` and `identity_equipped_runes`.
  Never read or write a table belonging to the core plugin, the skill add-on, or
  any sibling. See
  [`../architecture/storage-ownership.md`](../architecture/storage-ownership.md).
* **Key by identity.** A rune is a permanent slot assignment on an identity. Every row is keyed by an identity UUID, never
  a player UUID.
* **Module boundaries.** Keep `api` and `common` pure Java; confine platform
  types to `bukkit` and `platforms:*`. See
  [`../architecture/module-isolation.md`](../architecture/module-isolation.md).
* **Async + Folia.** Never block the game thread; route persistence through the
  async executor and world work through the `PlatformScheduler`. See
  [`../performance/async-first-policy.md`](../performance/async-first-policy.md).
* **Bottom-up changes.** Define contracts in `api` before implementing in
  `common`/`bukkit`. See
  [`../planning/feature-implementation-steps.md`](../planning/feature-implementation-steps.md).
* **Docs and index.** Keep the `wiki/` pages current with any structural or
  user-facing change, and update the index that owns the changed scope in the
  same commit. See [`../creators/index-creator.md`](../creators/index-creator.md).
* **Versions.** Never edit `project-version` in `gradle.properties` on your own
  initiative. See [`versioning.md`](versioning.md).
