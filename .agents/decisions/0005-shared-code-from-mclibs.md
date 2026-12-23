---
name: 0005 Shared Code from MCLibs and MCIdentity
description: MCIdentityRune takes scheduling, the agent contract and messages from the MCLibs plugin and the storage helpers from MCIdentity 6.0.0, and keeps no copy of either.
tags:
  - agents/decision
date: 2026-12-23
status: accepted
related:
  - "[[hard-dependencies]]"
  - "[[0001-share-the-core-scheduler-types]]"
---

# 0005 Shared Code from MCLibs and MCIdentity

## Context

This add-on carried a scheduler registry, a Folia scheduler, a reflective copy of the MCAgents tool interface, the `agents` settings, a database worker, the storage start-up and a reflective lookup of the worn profession. MCLibs 0.1.0 and MCIdentity 6.0.0 publish all of it, and MCIdentity 6.0.0 no longer has the scheduler types used before.

## Decision

Depend on MCLibs and MCIdentity at runtime (`depend` in `plugin.yml`) and compile against their published libraries as `compileOnly`. The worn profession is read by calling the core directly. This supersedes [[0001-share-the-core-scheduler-types]].

## Consequences

- The server needs MCLibs 0.1.0, MCIdentity 6.0.0, and MCAgents 7.0.0 for the AI tools, or newer.
- One plugin class, `MCIdentityRunePlugin` in `bukkit`, runs on every server, and `platforms/engine` holds only resources.
- That class must link without the core, or it cannot report a core that is too old ([[hard-dependencies]]).
- The build resolves two GitHub Packages registries, so it needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.

## Evidence

- `build.gradle`, `bukkit/build.gradle`, `platforms/engine/src/main/resources/plugin.yml`, [[2026-12-22-optimize-plugin]]
