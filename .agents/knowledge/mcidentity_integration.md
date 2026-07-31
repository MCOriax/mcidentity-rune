---
name: mcidentity-integration
description: How this add-on reads the player's active identity from the core MCIdentity plugin.
---

# Knowledge: MCIdentity Integration

MCIdentity is a **hard dependency**. It owns identities, professions, stats, and
sessions. This add-on reads exactly one thing from it: which identity the player
is currently wearing.

## The contract

* MCIdentity caches the active session in RAM and exposes it through its
  provider. That single lookup is the entire integration surface.
* Never read MCIdentity's database, its config, or its item formats, and never
  write to any of them. See
  [`../architecture/storage_ownership.md`](../architecture/storage_ownership.md).

## The binding

* `common` depends on a pure interface, never on a MCIdentity type, so the
  logic stays testable without the core plugin present.
* `bukkit` binds that interface to the live plugin at enable time and resolves
  the provider reflectively through the MCIdentity plugin's own classloader.
  This keeps the build free of a credentialed GitHub Packages dependency and
  keeps a core version bump from breaking this jar at compile time.
* Resolve once at enable, cache the handle, and treat any resolution failure as
  "no active identity" — which shows nothing, never someone else's runes.

## Why identity and not player

Every row this plugin stores is keyed by the **identity** UUID it belongs to. A
player wearing a different identity must see different runes. Keying by
player UUID would leak one identity's state onto another and is always a bug.
