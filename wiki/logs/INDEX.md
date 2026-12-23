---
name: logs-index
description: Index of wiki/logs/ — every released version of the MCIdentityRune add-on, newest first.
---

# Logs Index

**Scope:** `wiki/logs/`
**Parent:** [wiki-index](../INDEX.md)

Versions are listed **newest first**, one row per version directory. Creating a
new version directory requires user approval — see the shared versioning rule,
`{shared}/rules/versioning.md`, and the carrier table in
[`../../.agents/rules/repository.md`](../../.agents/rules/repository.md).

## Versions

| Version | Summary | Files |
|---|---|---|
| [`0/8/0`](0/8/0/CHANGELOG.md) | Shared code from MCLibs and MCIdentity 6.0.0, both required; permanent runes can no longer be replaced by two changes at once. | `CHANGELOG.md` |
| [`0/7/1`](0/7/1/CHANGELOG.md) | Lists MCMultiverse and MCRealm under `softdepend` in every `plugin.yml`. | `CHANGELOG.md` |
| [`0/7/0`](0/7/0/CHANGELOG.md) | Runes keyed by the player UUID for MCIdentity 5.0.0 profession wearing; `IdentitySource` and `ActiveIdentity` replaced. | `CHANGELOG.md` |
| [`0/6/0`](0/6/0/CHANGELOG.md) | Every AI tool names a permission node for MCAgents 6.9.0 to filter by. | `CHANGELOG.md` |
| [`0/5/1`](0/5/1/CHANGELOG.md) | The build applies the shared `io.github.mcengine.build-logic` Gradle convention plugin. | `CHANGELOG.md` |
| [`0/5/0`](0/5/0/CHANGELOG.md) | Each `/rune` subcommand gated by its own node; oversized classes split into single-responsibility files. | `CHANGELOG.md` |
| [`0/4/0`](0/4/0/CHANGELOG.md) | Each of the nine `agents` modalities read on its own, resolving `global` from MCAgents 6.3.0. | `CHANGELOG.md` |
| [`0/3/0`](0/3/0/CHANGELOG.md) | An `agents` block whose model and key default to `global`, shared with MCAgents 6.2.0. | `CHANGELOG.md` |
| [`0/2/0`](0/2/0/CHANGELOG.md) | Minecraft 26.3, the core's shared scheduler and central HTTP client, two MCAgents tools, and shared Publish/Release gated on a merged release branch. | `CHANGELOG.md` |
| [`0/1/1`](0/1/1/CHANGELOG.md) | SonarQube duplicated literals extracted into constants; the eleven instruction copies shadowing the shared set removed. | `CHANGELOG.md` |
| [`0/1/0`](0/1/0/CHANGELOG.md) | Agent instruction and documentation architecture added to the repository. | `CHANGELOG.md` |
