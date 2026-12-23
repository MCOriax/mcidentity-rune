---
name: Gradle Multi-Project Rules
description: What the convention plugin supplies, and the dependency scoping and shading rules of the Gradle build.
tags:
  - agents/domain
  - area/build
related:
  - "[[engine-jar-export]]"
source-paths:
  - build.gradle
  - settings.gradle
  - gradle.properties
updated: 2026-12-23
---

# Gradle Multi-Project Rules

The root `build.gradle` applies the `io.github.mcengine.build-logic` convention
plugin from the Gradle Plugin Portal. With `pluginName` set it supplies the group,
version, Java toolchain, server APIs, JUnit, the dependencies between `bukkit`,
`engine` and the other modules, publishing, `plugin.yml` expansion and the shaded
jar. A module `build.gradle` holds only what differs, and `api` and `platforms/engine` need none.

## Scoping

* The server APIs are `compileOnly`. The server provides them.
* Database drivers are `compileOnly` and downloaded at runtime through the
  `libraries` section of `plugin.yml`, never shaded. Shading a driver risks a
  second, conflicting copy beside the server's own.
* `common` exposes `api`, and `bukkit` exposes both. `tools` is `compileOnly` in
  `bukkit`, so the published `bukkit` does not drag it in.
* The core's `mcidentity-common` and `mcidentity-bukkit`, at
  `mcidentity-core-version` from `gradle.properties`, and the MCLibs
  `plugin-libs-*` libraries are `compileOnly` and never shaded (see
  [[hard-dependencies|Hard Dependencies]]). They come from the GitHub Packages
  registries named in `packageRepositories`.

## Shading

* Only `platforms:engine` produces a distributable artifact ([[engine-jar-export]]).

## Versions

* Keep every module on the same version of a shared dependency.
* A driver's `compileOnly` version and its `libraries:` entry in `plugin.yml` are
  separate strings. Change them together.
