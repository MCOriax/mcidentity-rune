---
name: 2026-11-14 Profession Wearing
description: Task record for keying runes by the player UUID instead of an identity UUID, for MCIdentity 5.0.0 profession wearing; released as 0.7.0.
tags:
  - agents/history
  - area/tasks
date: 2026-11-14
---

# 2026-11-14 Profession Wearing

**Status:** done

*Opened on project version 0.6.0.*

## Goal

MCIdentity 5.0.0 drops identities: a player has one character, keyed by the player UUID,
and wears one profession at a time. Equipped runes belong to the player; the base
profession still has no rune slots.

## Objective

* `IdentitySource`, `ActiveIdentity` and the session cache bridge are removed; the add-on
  reads only `IdentityProvider#getActiveProfession(UUID)` through a `ProfessionSource`, and
  `ActiveProfession(playerUuid, professionCode)` replaces `ActiveIdentity`.
* `identity_equipped_runes` is keyed by `player_uuid` on SQLite, MySQL, PostgreSQL and
  MongoDB; the central routes keep their paths and carry the player UUID.
* `MCIdentityRuneSetEvent` carries the player UUID.
* `mcidentity-core-version` is 5.0.0.
* No migration and no legacy support: nothing is in production yet.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Migration | None (owner, 2026-11-14): the column is renamed in the create statement only. |
| Table name | `identity_equipped_runes` keeps its name; only the key column changes. |
| Version | `0.7.0`: the API, event and storage key change. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/profession-wearing` | #40 |
| 2 | Key runes by the player | `refactor/profession-wearing` | #41 |
| 3 | Release 0.7.0 | `release/0.7.0` | #42 |

### Task 1 — plan/profession-wearing

Recorded the plan.


### Task 2 — refactor/profession-wearing

Ported `ProfessionSource`, `ActiveProfession` and `MCIdentityProfessionSource` from the
cosmetic add-on, keyed `identity_equipped_runes` by `player_uuid` on every backend, and
reworded the wiki, README and knowledge pages. The enable check probes the core's
`ProfessionWearing` class, which ships in the bukkit module the add-on compiles against.

### Task 3 — release/0.7.0

Set `project-version` to 0.7.0, added the 0.7.0 changelog and the 0.7.0 and 0.6.0 logs
index rows.
