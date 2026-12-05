---
name: Gradle Multi-Project Rules
description: Dependency scoping and shading rules for the Gradle multi-project build.
tags:
  - agents/domain
  - area/build
related:
  - "[[engine-jar-export]]"
source-paths:
  - build.gradle
  - settings.gradle
  - gradle.properties
updated: 2026-12-05
---

# Gradle Multi-Project Rules

The root `build.gradle` applies the `io.github.mcengine.build-logic` convention
plugin, which supplies group, version, toolchain, publishing and Shadow. A module
without its own `build.gradle` is skipped by it silently.

## Scoping

* Platform APIs (`spigot-api`, `paper-api`, `folia-api`) are always
  `compileOnly`. The server provides them.
* Database drivers are `compileOnly` and downloaded at runtime through the
  `plugin.yml` `libraries` section, never shaded. Shading a driver risks a
  second, conflicting copy alongside the server's own.
* `api`, `common`, and `bukkit` are `compileOnly` inside each `platforms:*`
  module. They are shaded exactly once, by the engine jar.
* `tools` is `compileOnly` in `bukkit`, so the published `bukkit` does not drag
  it in, and `implementation` in engine.
* The core's `mcidentity-common` and `mcidentity-bukkit` are `compileOnly` with
  `transitive = false`, at `mcidentity-core-version` from `gradle.properties`.
  They are never shaded (see [[hard-dependencies|Hard Dependencies]]).

## Shading

* Only `platforms:engine` produces a distributable artifact. The three platform
  modules disable their thin jar and emit a shadowJar that the engine bundles.
* The engine keeps only its own `plugin.yml` and excludes every copy pulled in
  from a bundled platform jar.

## Versions

* Keep every module on the same version of a shared dependency.
* A driver's `compileOnly` version and its `libraries:` entry in each
  `plugin.yml` are separate strings. Change them together.
