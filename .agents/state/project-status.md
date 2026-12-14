---
name: Project Status
description: Current state of the mcidentity-rune repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-05
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-rune` is at version 0.7.1. It adds runes with per-player equip slots to the MCIdentity core plugin on SpigotMC, PaperMC and Folia from one universal jar. The plugin ships disabled: `enable: false` in `config.yml` until an operator turns it on.

## Implemented Capabilities

- Rune registry and per-player slots keyed by player UUID: complete, see [[rune-data-model]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-abstraction]]
- `/rune` command with one subcommand class per action and per-subcommand permission nodes, plus the rune menu: complete, see [[repository-map]]
- MCAgents AI tools with their own permission nodes: complete, see [[hard-dependencies]]
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run | 2026-12-05 |

## Versions and Environment

- Project version 0.7.1: `project-version` in `gradle.properties`.
- Core plugin compiled against, 5.0.0: `mcidentity-core-version` in `gradle.properties`.
- Convention plugin `io.github.mcengine.build-logic` 0.1.0 and Shadow 9.6.1: `build.gradle`.
- Java 25 toolchain ([[java-25-toolchain]]).

## Last Change

- [[2026-12-05-update-agent-docs|Update Agent Docs]]
