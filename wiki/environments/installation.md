# Installation

## Server requirements

* **Java 25** or newer.
* A **SpigotMC**, **PaperMC**, or **Folia** server on the `26.3` or `26.4` API line.
* **MCLibs 0.16.0 or newer** installed and enabled, a hard dependency.
* **MCIdentity 9.0.0 or newer** installed and enabled, a hard dependency. On an
  older core this plugin logs an error and disables itself.
* **MCIdentityProfessions 0.1.0 or newer**, optional. With MCIdentityProfessions, a player needs a profession other than `player` to use runes; without it, every player may.
* **MCAgents 9.0.0 or newer**, optional, for the
  [AI tools](../reference/agent-tools.md).

No external database is required by default — SQLite works out of the box.

## Installing

1. Place `MCIdentityRune-<version>.jar` into the server's `plugins/` folder,
   alongside MCLibs and MCIdentity.
2. Restart the server. The plugin runs at once and uses a SQLite file.
3. To use another storage, set `database.type` in that file and restart.

The same universal jar runs on all three platforms; the server type is detected
at enable time.

## What happens if MCLibs or MCIdentity is missing

The server refuses to load the plugin and names the missing one in its log.

## Building from source

```bash
./gradlew build
```

The Gradle toolchain downloads its own JDK 25, so no local Java 25 install is
needed. The universal jar is `build/libs/MCIdentityRune-<version>.jar`.

The build compiles against the published MCIdentity and MCLibs libraries from GitHub
Packages, which needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment (a token
with `read:packages`). Offline, run `./gradlew publishToMavenLocal` in the
MCIdentity and MCLibs (`mclibs`) checkouts first and add `mavenLocal()` through a Gradle init script.
