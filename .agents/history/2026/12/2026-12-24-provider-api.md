---
name: Provider API
description: MCIdentityRuneProvider became the one API file, and the plugin moved to MCIdentity 7.0.0.
tags:
  - agents/history
date: 2026-12-24
status: completed
---

# Provider API

## Changes

- `MCIdentityRuneProvider` is the whole API, registered with Bukkit's services manager.
- **Breaking:** `RuneProvider`, `MCIdentityRuneProvider.instance` and its `shutdown` are removed.
- **Breaking:** MCIdentity 7.0.0 or newer is required.
- Commands, permissions, config keys, tables and central routes did not change.
- Found, not changed: `equipRune` on MongoDB allows a rune in two slots, and on the central
  server replaces a filled slot. See [[known-issues]].

- Added root `skills/` for other plugins and `add-provider-function`; repository skills now
  stand alone.

See [[0006-one-api-file]].
