---
name: Engine Jar Export
description: How the universal MCIdentityRune jar is built and copied to a local test server, and what to check in it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/
updated: 2026-12-05
---

# Engine Jar Export

`platforms:engine` builds `MCIdentityRune-{version}.jar`, the only artifact
server owners install. It carries the Folia scheduler and picks the scheduler at
enable time; the shared scheduler types and the Bukkit scheduler come from the
core plugin.

## What runs

1. `./gradlew build` runs the engine `shadowJar`, and `build` is
   `finalizedBy exportJar`.
2. `exportJar` copies the jar into the root `build/`, and into
   `ENGINE_PLUGIN_JAR_PATH` when that names an existing directory.
3. The target server must already have MCIdentity 5.0.0 or newer.

## Gotchas

* `exportJar` deletes old jars whose names start with `mcidentity-rune` (the
  `rootProject.name`), but the jar it writes is `MCIdentityRune-...`. On a
  case-sensitive file system an old jar is not removed. Check `plugins/` by hand.

## Checks before shipping

* The jar contains exactly one `plugin.yml`, the engine's.
* No Bukkit, Paper, Folia, MCIdentity or database driver classes are inside it.
* `depend` still names MCIdentity, and `libraries` still lists the drivers
  downloaded at runtime.
