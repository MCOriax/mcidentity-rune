# MCOriax Identity Rune Plugin

## Project Overview

* **Platform:** [github.com](https://github.com)
* **Organization:** [MCOriax](https://github.com/MCOriax)
* **Repository:** [mcidentity-rune](https://github.com/MCOriax/mcidentity-rune)
* **Documentation:** [mcoriax.github.io](https://mcoriax.github.io/)

Permanent rune slots for MCIdentity identities. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC, PaperMC, and Folia** from a single universal jar.

## 🌟 Overview

**MCIdentityRune** owns everything about **runes**: the registry of rune types, which rune an identity has equipped in which slot, and the GUI players use to manage them.

A rune is a **permanent slot assignment on an identity**. It is not an item and not a player property: swap identity and your runes change with it.

The core `MCIdentity` plugin keeps identity, stats, and session management. This
add-on owns runes and nothing else — it reads which identity a player is
currently wearing, and stores its own data against that identity's UUID.

## 💾 Data Storage

Unlike the [skill add-on](https://github.com/MCOriax/mcidentity-skill), which
stores everything on the item, runes are **equipped state on an identity** and
must survive a relog. This plugin therefore owns its own storage, selected with
`database.type` in `config.yml`:

- **SQLite** (default) — a zero-configuration local file; works out of the box.
- **MySQL** / MariaDB, **PostgreSQL**, **MongoDB** — for networks with an
  existing deployment.
- **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

It creates and owns `identity_runes` (the registry) and `identity_equipped_runes` (slot assignments per identity). It never reads or writes a table belonging to the
core plugin.

## 🔗 Requirements

- **Java 25** or newer (the Gradle build provisions its own JDK 25 toolchain).
- A **SpigotMC**, **PaperMC**, or **Folia** server (build `26.2.x` API line).
- **[MCIdentity](https://github.com/MCOriax/mcidentity) 4.0.0 or newer** — a hard
  dependency. It owns the identity every rune is attached to. `4.0.0` is the
  release that removed the core plugin's own rune system, so it is the first
  version where runes belong here and nowhere else.
- No external database is required by default (SQLite).
- This repository is a plugin extension for those servers — it is not a
  standalone application.

## 📚 Documentation

Detailed documentation lives in the [`wiki/`](wiki/) directory and on the
project website: **<https://mcoriax.github.io/>**

- [`wiki/requirements.md`](wiki/requirements.md) — What the plugin must do.
- [`wiki/system.md`](wiki/system.md) — Module layout and architecture.
- [`wiki/runes.md`](wiki/runes.md) — How runes work.
- [`wiki/database.md`](wiki/database.md) — Storage backends and schema.
- [`wiki/commands.md`](wiki/commands.md) — Commands and permissions.
- [`wiki/api.md`](wiki/api.md) — Developer API for integrating plugins.
- [`wiki/installation.md`](wiki/installation.md) — Installing and building.
- [`wiki/environment.md`](wiki/environment.md) — Configuration and environment variables.
- [`wiki/testing.md`](wiki/testing.md) — Running the unit test suite.
