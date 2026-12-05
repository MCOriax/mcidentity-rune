---
name: 2026-10-30 Plugin Refactor
description: Record of the /rune permission audit, the single-responsibility split of the largest classes, and the 0.5.0 release.
tags:
  - agents/history
  - area/tasks
date: 2026-10-30
---

# 2026-10-30 Plugin Refactor

*Opened on project version 0.4.0.*

*Closed on version 0.5.0, cut with the owner's approval.*

**Status:** done — 3 of 3

## Goal

Every `/rune` subcommand is guarded by the node it declares, and the largest
multi-responsibility classes are split so each file has one job — with no change to
config keys, schemas, the `api` module, messages, or plugin behaviour beyond the
permission fixes.

## Objective

* Every subcommand handler checks its own node; tab completion hides what the sender
  lacks; the rune menu reaches no administrative action.
* Every node checked in code is declared in all four `plugin.yml` files, and `.*` and
  `.admin` list every child.
* `AbstractMCIdentityRunePlugin`, `AbstractSqlRuneDB`, `MCIdentityRuneCommand`,
  `MongoDB` and `MCIdentityRuneService` are split along their responsibilities.
* `./gradlew build` passes; the chain merges in order; Publish and Release are green.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Command-level `permission:` on `rune` in `plugin.yml` | None. `use` and `list` are independent player nodes, so gating the whole command on one would revoke the other. |
| `set`/`clear` previously also required `.admin` | Dropped: each subcommand needs only its own node; `.admin` still grants all three. |
| Legacy unprefixed nodes | None existed; nothing to keep accepting. |
| Version | `0.5.0`, chosen in the plan: the permission behaviour changes, no break. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Require each subcommand's own node | `refactor/command-permissions` | — |
| 2 | Split oversized classes | `refactor/single-responsibility` | — |
| 3 | Release | `release/0.5.0` | — |

## Entries

### Task 1 — refactor/command-permissions

* Audit of `/rune`: `use` and `list` default `true`; `register`, `set`, `clear`
  default `op` (they write the registry or assign runes). Every node was already
  declared in all four `plugin.yml` files with correct `.*` and `.admin` children.
* Bug fixed: `MCIdentityRuneCommand.require()` returned `true` on a refusal, so
  `require(...) && handle(...)` ran every handler anyway — `/rune` and `/rune list`
  were never actually gated, and `register`/`set`/`clear` were gated only by a second,
  hard-coded `.admin` check instead of their own nodes.
* Bug fixed: tab completion offered slot numbers after `clear` on the `set` node.
* New `MCIdentityRuneCommandPermissionTest` (5 tests); `wiki/reference/commands.md`
  says how the nodes are checked.
* Next: task 2 splits the hot-spot classes.

### Task 2 — refactor/single-responsibility

* `AbstractSqlRuneDB`, `MongoDB` → their shared daemon pool and log-and-fall-back
  semantics moved to `common.db.AsyncDbWorker`; the three anonymous `Rune` classes
  (SQL, MongoDB, central server) replaced by `common.db.StoredRune`.
* `AbstractMCIdentityRunePlugin` → schema retry ticker in
  `bukkit.storage.RuneStorageInitializer`, connection settings in
  `bukkit.config.DatabaseOptions`.
* `MCIdentityRuneCommand` → a dispatcher over one `RuneSubcommand` per subcommand
  (`Open`, `List`, `Register`, `Set`, `Clear`), with `RuneSlotChange` shared by set and
  clear.
* `MCIdentityRuneService` → the two equip rules in `RuneSlotRules`; the public
  `RuneSetResult` stays nested so the published `bukkit` module keeps its API.
* No config key, schema, message or `api` type changed; `./gradlew build` passes.
* Next: the release task.

### Task 3 — release/0.5.0

Cut version 0.5.0 with the owner's approval: `project-version` bumped, and
`wiki/logs/0/5/0/CHANGELOG.md` covers tasks 1 and 2, with its row in the logs index (the
missing 0.4.0 row added beside it). The record is closed; Publish tags `v0.5.0` when this
branch's pull request merges.
