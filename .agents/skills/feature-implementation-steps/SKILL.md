---
name: feature-implementation-steps
description: Build a feature in MCIdentityRune bottom-up through api, common, bukkit and the engine resources. Use for any change that adds behaviour.
metadata:
  tags: agents/skill area/features
  related: "module-isolation schema-migrations wiki-sync-rules"
  updated: "2026-12-22"
---

# Implement a Feature

Adds behaviour layer by layer so each layer is testable before the next depends on it.

## When to Use

- A change adds or alters behaviour in any module.

## Prerequisites

- Confirm the feature belongs to this add-on and not to the core plugin. Anything about professions, stats or sessions is not ours.
- Confirm it needs a new column before adding one; a config setting is often the right answer.

## Steps

1. Contract in `api`: add or extend the pure model type or interface. No Bukkit or Folia imports ([[provider-contract]]).
2. Persistence in `common`: extend the storage contract, then implement it in every backend in the same change: the three SQL dialects, MongoDB and the central server client ([[storage-abstraction]]).
3. Schema: add the DDL idempotently and read [[schema-migrations]] before changing an existing column.
4. Platform wiring in `bukkit`: GUI, listeners, commands and events. Hop back onto the owning thread before touching a player ([[folia-threading-model]]).
5. Resources in `platforms/engine`: only if the feature needs a `plugin.yml` or `config.yml` entry.
6. Docs: update the matching `wiki/` page in the same pull request ([[wiki-sync-rules]]) and any `.agents/` file the change makes inaccurate ([Maintain Agent Docs](../maintain-agent-docs/SKILL.md)).

## Verification

```bash
./gradlew build
```

## Related

- [Build and Test](../build-and-test/SKILL.md)
- [[change-tags|Change Tags]]
