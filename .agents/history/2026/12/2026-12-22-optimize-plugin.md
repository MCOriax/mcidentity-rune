---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentityRune from one platform module, taking shared code from MCLibs and MCIdentity 6.0.0, and fixing the rune slot race; closes with release 0.8.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** in progress

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, and the code that MCIdentity, MCLibs and this add-on each carried comes from the first two.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, one `platforms/engine` module with the only resources |
| 2 | Use MCLibs and the MCIdentity 6.0.0 helpers | `refactor/single-responsibility` | Scheduler, AI tools, storage start-up, database worker, central client, plugin class |
| 3 | Fix the rune slot race | `fix/rune-slot-race` | `/rune set` run twice at once, and its answer when nothing was stored |
| 4 | Release 0.8.0 | `release/0.8.0` | Version, changelog, human docs, closing this record |

## Progress
