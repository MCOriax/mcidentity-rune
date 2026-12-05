---
name: 2026-11-12 Tool Permissions
description: Task record for giving every MCIdentityRune AI tool a permission node that MCAgents 6.9.0 filters a player's tool list by, released as 0.6.0.
tags:
  - agents/history
  - area/tasks
date: 2026-11-12
---

# 2026-11-12 Tool Permissions

**Status:** done

*Opened on project version 0.5.1; closed on 0.6.0.*

## Goal

A player never spends tokens on MCIdentityRune tool definitions they cannot use. MCAgents 6.9.0
offers a player only the tools they are OP for or hold the node of, and checks the node
again when a tool runs; this plugin names the node of each of its tools.

## Objective

* `PluginTool#getPermission()` exists, defaulting to `mcoriax.mcidentity.rune.tool.<tool_name>`, and the
  MCAgents adapter answers `getPermission` with it.
* Tools that already guard their action with a node return that node instead.
* Every node is declared in the engine, spigotmc, papermc and foliamc `plugin.yml`.
* Older MCAgents versions keep working: they never ask for the node.
* `./gradlew build` passes; Publish and Release are green on 0.6.0.

## Nodes

| Tool | Node | Default |
|---|---|---|
| `get_my_runes` | `mcoriax.mcidentity.rune.tool.get_my_runes` | `true` |
| `list_rune_types` | `mcoriax.mcidentity.rune.tool.list_rune_types` | `true` |

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Node names | `mcoriax.mcidentity.rune.tool.<tool_name>` for tools every player may use; an existing node for a tool that already had one. |
| Version | `0.6.0`: new nodes and a new default method, nothing breaks. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/tool-permissions` | #37 |
| 2 | Name a permission node for every tool | `feat/tool-permissions` | #38 |
| 3 | Release 0.6.0 | `release/0.6.0` | #39 |

## Progress

### Task 1 — plan/tool-permissions

Record opened. Nothing built yet.

### Task 2 — feat/tool-permissions

* `PluginTool#getPermission()` defaults to `mcoriax.mcidentity.rune.tool.<tool_name>`; the MCAgents adapter
  answers `getPermission` with it.
* No tool had a node of its own; every tool uses the default node.
* All four `plugin.yml` declare the nodes in the table above.
* `wiki/reference/agent-tools.md` documents the nodes.

### Task 3 — release/0.6.0

`project-version` 0.6.0, `wiki/logs/0/6/0/CHANGELOG.md`, record closed.
