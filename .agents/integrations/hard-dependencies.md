---
name: Hard Dependencies
description: The MCIdentity hard dependency of MCIdentityRune, its minimum version, and what the add-on takes from the core.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - platforms/engine/src/main/resources/plugin.yml
  - bukkit/
updated: 2026-12-05
---

# Hard Dependencies

This plugin has exactly one hard dependency, MCIdentity, listed under `depend:`
in every `plugin.yml`. MCAgents, MCMultiverse and MCRealm are `softdepend:` only.

| Plugin | Provides | Without it |
|---|---|---|
| `MCIdentity` | The worn profession, the shared scheduler types, and `CentralHttpClient` | Nothing to attach a rune to; the plugin disables itself |

## Rules

* The minimum core version is **5.0.0**, the first release with profession
  wearing. It is `MINIMUM_CORE_VERSION` in `AbstractMCIdentityRunePlugin` and
  `mcidentity-core-version` in `gradle.properties`. On an older or missing core
  the plugin logs a severe message and disables itself at enable time.
* `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` come from the
  core's published `mcidentity-bukkit` (`compileOnly`, `transitive = false`) and
  are never shaded.
* The `Schedulers` registry is not shared. It is owned by this plugin and bound
  to its own `Plugin` instance (see [[0001-share-the-core-scheduler-types]]).
  Never import the core's `Schedulers`.
* The `central` database type uses `CentralHttpClient` from the core's
  `mcidentity-common` (`compileOnly`). `MCIdentityRuneManager` refuses it with a
  clear message when the core class is missing.
* MCIdentity is never bundled or shaded. The server provides its jar.
* A second hard dependency needs an explicit decision from the owner.
