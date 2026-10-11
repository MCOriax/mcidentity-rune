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
* The minimum supported core version is **4.0.0**, the release that removed the
  core plugin's own rune system. An older core is a startup warning, not a
  refusal, because the identity lookup still works there.
* The `central` database type needs core **4.7.0** or newer: the HTTP transport is
  `CentralHttpClient` from the core's `common` module, resolved from the
  provider plugin at runtime. It is a `compileOnly` dependency and is never
  shaded; an older core makes `createDatabase` refuse with a clear message.
* MCIdentity is never bundled or shaded. The server provides its jar.
* Do not add a second hard dependency without an explicit decision from the
  user; every one of them is a server that cannot start without it.
