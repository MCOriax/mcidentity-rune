---
name: hard-dependencies
description: Policy for the MCIdentity hard dependency.
---

# Dependencies: Hard Plugin Dependencies

This plugin has exactly one hard dependency, declared under `depend:` in every
`plugin.yml` so the server enforces load order.

| Plugin | Owns | Without it |
|---|---|---|
| `MCIdentity` | The player's active identity | Nothing to attach a rune to |

## Rules

* MCIdentity is verified at enable time. Missing means this plugin logs a severe
  message and disables itself — it never runs with runes attached to nothing.
* The minimum supported core version is **4.2.0**, the first release that exports
  `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` from its
  `bukkit` module. They are `compileOnly` from the core's published
  `mcidentity-bukkit` and never shaded. On an older core the plugin logs a severe
  message and disables itself at enable time; it does not fail with a
  class-loading error.
* The `Schedulers` registry is not shared. It is owned by this plugin and bound
  to its own `Plugin` instance, so tasks are cancelled with the plugin that
  scheduled them. Never import the core's `Schedulers`.
* The `central` database type needs core **4.7.0** or newer: the HTTP transport is
  `CentralHttpClient` from the core's `common` module, resolved from the
  provider plugin at runtime. It is a `compileOnly` dependency and is never
  shaded; an older core makes `createDatabase` refuse with a clear message.
* MCIdentity is never bundled or shaded. The server provides its jar.
* Do not add a second hard dependency without an explicit decision from the
  user; every one of them is a server that cannot start without it.
