---
name: Managing Runes of Players
description: Operators manage rune types and the runes of players, also through AI tools, version 0.18.0.
tags:
  - agents/history
date: 2027-01-02
---

# Managing Runes of Players

- `/rune set` and `/rune clear` take an online player, with the nodes `command.set.others` and `command.clear.others`.
- `renameRune` and `deleteRune` on `IMCIdentityRuneDB`, `/rune rename`, `/rune delete`. The central backend cannot delete: server-axum has no route.
- `RuneAdminTools` adds the operator tools; `equip_rune` is in `AgentTool.REWARD_CATEGORY`. MCLibs 0.16.0.
- Version 0.18.0.
