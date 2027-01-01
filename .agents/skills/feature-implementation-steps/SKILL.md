---
name: feature-implementation-steps
description: Build a feature in MCIdentityRune bottom-up through api, common, tools and bukkit. Use for any change that adds behaviour.
metadata:
  tags: agents/skill area/features
  related: "module-isolation wiki-sync-rules"
  updated: "2026-12-26"
---

# Implement a Feature

Adds behaviour layer by layer, so each layer is testable before the next depends on it.

## When to Use

- A change adds or alters behaviour in any module.

## Steps

1. Confirm it belongs here and not in MCIdentity (professions, stats, sessions are not ours), and that a config setting would not do.
2. `api`: the model and the storage contract. No server types in `api`, `common` or `tools`.
3. `common`: every backend (three SQL dialects, MongoDB, central client), and one delegating function in `MCIdentityRuneProvider` for anything a command or another plugin needs. Touch only `identity_runes` and `identity_equipped_runes`, keyed by player UUID.
4. `bukkit`: GUI, listeners, events and one `RuneSubcommand` class per subcommand with its own permission node. Never block a game thread; go back with the MCLibs `PlatformScheduler#runForEntity`.
5. `bukkit/src/main/resources`: only for a `plugin.yml` entry; a setting goes in `DefaultSettings`.
6. In the same commit, update the wiki page: `wiki/information/runes.md` (behaviour), `wiki/reference/` (`commands.md`, `api.md`, `database.md`, `agent-tools.md`) or `wiki/environments/env.md` (config keys). A provider change also updates `skills/`.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.
