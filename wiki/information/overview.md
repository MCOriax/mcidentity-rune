# Project Overview

[← Back to README](../../README.md)

## Project identity

| | |
|---|---|
| **Platform** | [github.com](https://github.com) |
| **Organization** | [MCOriax](https://github.com/MCOriax) |
| **Repository** | [mcidentity-rune](https://github.com/MCOriax/mcidentity-rune) |
| **Website** | [mcoriax.github.io](https://mcoriax.github.io/) |

Permanent rune slots for MCIdentity identities. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

## What the plugin does

**MCIdentityRune** owns everything about **runes**: the registry of rune types,
which rune an identity has equipped in which slot, and the GUI players use to
manage them.

A rune is a **permanent slot assignment on an identity**. It is not an item and
not a player property — swap identity and your runes change with it.

## Scope boundary

The core `MCIdentity` plugin keeps identity, stats, and session management. This
add-on owns runes and nothing else: it reads which identity a player is currently
wearing, and stores its own data against that identity's UUID.

## Storage ownership

Unlike the [skill add-on](https://github.com/MCOriax/mcidentity-skill), which
stores everything on the item, runes are **equipped state on an identity** and
must survive a relog. This plugin therefore owns its own storage, selected with
`database.type` in `config.yml`:

* **SQLite** (default) — a zero-configuration local file; works out of the box.
* **MySQL** / MariaDB, **PostgreSQL**, **MongoDB** — for networks with an
  existing deployment.
* **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

It creates and owns `identity_runes` (the registry) and `identity_equipped_runes`
(slot assignments per identity). It never reads or writes a table belonging to the
core plugin.

## Where to go next

| Page | For |
|---|---|
| [How runes work](runes.md) | The registry, slots, and the equip model. |
| [System Architecture](architecture.md) | Module layout and dependency rules. |
| [Requirements](../environments/requirements.md) | What is needed to build and run. |
| [Installation](../environments/installation.md) | Installing and building. |
