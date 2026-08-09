---
name: dependency-supply-chain
description: Supply chain rules for dependencies and the shaded engine jar.
---

# Security: Dependency Supply Chain

## Rules

* Add a dependency only when it is genuinely needed.
* Resolve dependencies only from the declared repositories: Maven Central and
  the SpigotMC and PaperMC repositories.
* Pin versions explicitly. Avoid dynamic version ranges in published modules so
  a build is reproducible.
* Review what the shaded engine jar actually contains after a dependency change;
  no database driver and no platform API should be inside it.
* Never vendor a copy of MCIdentity's classes into this repository.
