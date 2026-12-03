---
name: Memory Index
description: Lists the MCIdentityRune task records and decisions under .agents/memory/.
---

# Memory Index

Scope: `.agents/memory/`.
Parent: [Root Index](root-index.md).

Read this index every session and load only the rows that match the request.

| File | Purpose |
|---|---|
| [`tasks/shared-instruction-adoption.md`](../memory/tasks/shared-instruction-adoption.md) | Task record for the duplicate-instruction audit and the 0.1.1 release. |
| [`tasks/plugin-unification.md`](../memory/tasks/plugin-unification.md) | Record of the shared release workflows, Minecraft 26.3 support, the MCAgents tools sub-project, the release-branch gate, and the 0.2.0 release — closed. |
| [`tasks/agents-config.md`](../memory/tasks/agents-config.md) | Record of the `agents` block (model and token, `global` by default) resolved against MCAgents' own settings; closed by release 0.3.0. |
| [`tasks/plugin-refactor.md`](../memory/tasks/plugin-refactor.md) | Record of the `/rune` permission audit, the single-responsibility split, and the 0.5.0 release. |
| [`decisions/shared-scheduler.md`](../memory/decisions/shared-scheduler.md) | Why the add-on shares the core's scheduler types but keeps its own `Schedulers` registry. |
| [`tasks/gradle-plugin-adoption.md`](../memory/tasks/gradle-plugin-adoption.md) | Record of moving the root build onto the shared `io.github.mcengine.build-logic` convention plugin; closes with release 0.5.1. |
| [`tasks/tool-permissions.md`](../memory/tasks/tool-permissions.md) | Record of giving every AI tool a permission node for MCAgents to filter by; closes with release 0.6.0. |
| [`tasks/profession-wearing.md`](../memory/tasks/profession-wearing.md) | Record of keying equipped runes by the player UUID for MCIdentity 5.0.0 profession wearing; closes with release 0.7.0. |
| [`tasks/softdepend-universe.md`](../memory/tasks/softdepend-universe.md) | Record of listing MCMultiverse and MCRealm under `softdepend` in every `plugin.yml`; closes with release 0.7.1. |

Memory is always local and is never an override of anything shared. It records what
happened; it never states a rule.
