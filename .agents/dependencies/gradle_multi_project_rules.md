---
name: gradle-multi-project-rules
description: Dependency scoping and shading rules for the Gradle multi-project build.
---

# Dependencies: Gradle Multi-Project Rules

## Scoping

* Platform APIs (`spigot-api`, `paper-api`, `folia-api`) are always
  `compileOnly`. The server provides them.
* Database drivers are `compileOnly` and downloaded at runtime through the
  `plugin.yml` `libraries` section, never shaded. Shading a driver risks a
  second, conflicting copy alongside the server's own.
* `api`, `common`, and `bukkit` are `compileOnly` inside each `platforms:*`
  module. They are shaded exactly once, by the engine jar.

## Shading

* Only `platforms:engine` produces a distributable artifact. The three platform
  modules disable their thin jar and emit a shadowJar that the engine bundles.
* The engine keeps only its own `plugin.yml` and excludes every copy pulled in
  from a bundled platform jar.

## Versions

* Keep every module on the same version of a shared dependency. A version bump
  is a repository-wide change, not a per-module one.
* Prefer the newest published release of each dependency, and keep the Gradle
  wrapper and the Shadow plugin current with it.
* Keep the dependency set aligned with the sibling add-ons so the ecosystem
  builds on one toolchain.
