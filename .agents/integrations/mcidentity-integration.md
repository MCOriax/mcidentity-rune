---
name: MCIdentity Integration
description: What this add-on reads from MCIdentity and from the optional MCIdentityProfessions.
tags:
  - agents/domain
  - area/integrations
related:
  - "[[hard-dependencies]]"
source-paths:
  - bukkit/
  - common/
  - gradle.properties
updated: 2027-01-01
---

# MCIdentity Integration

MCIdentity is a **hard dependency**. It owns identities and stats. This add-on takes two things from it: whether a
player is loaded, and the storage helpers the MCIdentity family shares ([[hard-dependencies|Hard Dependencies]]).
MCIdentityProfessions is a **soft dependency** that owns professions.

## The contract

* `MCIdentityProvider.getSession(UUID)` and `MCIdentityProfessionsProvider.getActiveProfession(UUID)` are RAM reads,
  taken from the services manager and safe from any thread.
* Never read their database, config or item formats, and never write to any of them. See [[storage-ownership]].

## The binding

* `ProfessionLookup` in `bukkit` picks the function `MCIdentityRuneService` gets: the worn profession when the plugin
  MCIdentityProfessions is installed, else an empty code for every loaded player, which is not the base profession.
  Installed without its provider, it answers nothing. It is the only class that names a type of that plugin.
* `MCIdentityRuneService.activeProfession(UUID)` is the only place that asks. Empty shows and writes nothing.

## Keyed by the player

Every row this plugin stores is keyed by the player's own UUID; the worn profession only decides whether runes can be
used (the base `player` profession has no rune slots).
