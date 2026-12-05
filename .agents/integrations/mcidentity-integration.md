---
name: MCIdentity Integration
description: How this add-on reads the player's worn profession from the core MCIdentity plugin.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[hard-dependencies]]"
source-paths:
  - bukkit/
  - common/
  - gradle.properties
updated: 2026-12-05
---

# MCIdentity Integration

MCIdentity is a **hard dependency**. It owns professions and stats. This add-on
reads exactly one thing from it: which profession the player is currently
wearing, through `getActiveProfession(UUID)` on the core's
`io.github.mcoriax.mcidentity.common.MCIdentityProvider`.

## The contract

* MCIdentity keeps the worn profession in RAM and exposes it through its
  provider. That single lookup is the entire integration surface.
* Never read MCIdentity's database, its config, or its item formats, and never
  write to any of them. See
  [[storage-ownership]].

## The binding

* The lookup is behind the pure `api` interface `ProfessionSource`, so the rune
  logic stays testable without the core plugin present. (`common` does compile
  against the core's `CentralHttpClient` for the `central` backend; see
  [[hard-dependencies|Hard Dependencies]].)
* `bukkit/identity/MCIdentityProfessionSource` binds that interface at enable
  time and resolves the provider reflectively through the MCIdentity plugin's own classloader.
  This keeps the build free of a credentialed GitHub Packages dependency and
  keeps a core version bump from breaking this jar at compile time.
* Resolve once at enable, cache the handle, and treat any resolution failure as
  "no worn profession", which shows and writes nothing.

## Keyed by the player

Since MCIdentity 5.0.0 a player has one character and wears one profession at a
time. Every row this plugin stores is keyed by the player's own UUID; the worn
profession only decides whether runes can be used (the base `player` profession
has no rune slots).
