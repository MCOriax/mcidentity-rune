---
name: Hard Dependencies
description: The MCLibs and MCIdentity hard dependencies of MCIdentityRune, their minimum versions, and what the add-on takes from each.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[mcidentity-integration]]"
source-paths:
  - platforms/engine/src/main/resources/plugin.yml
  - bukkit/
updated: 2026-12-24
---

# Hard Dependencies

This plugin has two hard dependencies, MCLibs and MCIdentity, listed under `depend:`
in `plugin.yml`. MCAgents, MCMultiverse and MCRealm are `softdepend:` only.

| Plugin | Provides | Without it |
|---|---|---|
| `MCLibs` | The scheduler for Spigot, Paper and Folia, the agent contract and `agents` block, chat messages, error text | The server does not load the plugin |
| `MCIdentity` | The worn profession, and the storage helpers `DatabaseWorker`, `CentralStorageClient`, `DatabaseOptions` and `StorageRetry` | The server does not load the plugin |

## Rules

* The minimum MCIdentity version is **7.0.0**, the first release with
  `MCIdentityProvider` in the services manager. It is `MINIMUM_CORE_VERSION` in `MCIdentityRuneLifecycle` and
  `mcidentity-core-version` in `gradle.properties`. On an older core the plugin
  logs a severe message and disables itself. That check only runs when the
  plugin class links, so no field, parameter or return type the JVM resolves
  while loading it may come from the core; `MCIdentityRunePluginTest` proves it.
* The minimum MCLibs version is 0.5.0, and MCAgents 7.0.0 for the AI tools.
* Both are `compileOnly` and never bundled or shaded. The server provides their jars.
* Never copy a class that MCLibs or MCIdentity publishes: see [[0005-shared-code-from-mclibs]].
* Another hard dependency needs an explicit decision from the owner.
