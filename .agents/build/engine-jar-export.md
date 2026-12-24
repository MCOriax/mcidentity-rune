---
name: Engine Jar Export
description: How the universal MCIdentityRune jar is built, and what to check in it.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/
updated: 2026-12-23
---

# Engine Jar Export

`./gradlew build` writes `platforms/engine/build/libs/MCIdentityRune-{version}.jar`,
the only artifact server owners install. The convention plugin sets up the shadow
jar and fills in `${name}` and `${version}` in `plugin.yml`. The Release workflow
attaches the same jar to the GitHub release.

## Checks before shipping

* The jar holds one `plugin.yml` and one `config.yml`, both from `platforms/engine`.
* No Bukkit, Folia, MCLibs, MCIdentity or database driver class is inside it.
* `depend` still names MCLibs and MCIdentity, and there is no `libraries` block: MCLibs
  provides the drivers.
