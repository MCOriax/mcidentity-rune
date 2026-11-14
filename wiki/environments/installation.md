# Installation

## Server requirements

* **Java 25** or newer.
* A **SpigotMC**, **PaperMC**, or **Folia** server on the `26.3.x` API line.
* **MCIdentity 5.0.0 or newer** installed and enabled, a hard dependency.
  `5.0.0` is the first release with profession wearing, where runes belong to
  the player's own UUID; it also exports the scheduler types and the central
  HTTP transport this plugin shares with it. On an older core this plugin logs
  an error and disables itself.

No external database is required by default — SQLite works out of the box.

## Installing

1. Place `MCIdentityRune-<version>.jar` into the server's `plugins/` folder,
   alongside MCIdentity.
2. Start the server once. The plugin writes
   `plugins/MCIdentityRune/config.yml` and then disables itself, because `enable`
   defaults to `false`.
3. Set `enable: true` in that file, and pick a `database.type` if you do not want
   the default SQLite file.
4. Restart the server.

The same universal jar runs on all three platforms; the server type is detected
at enable time.

## What happens if MCIdentity is missing

The plugin logs a severe message and disables itself. It never runs with
runes attached to nothing.

## Building from source

```bash
./gradlew build
```

The Gradle toolchain downloads its own JDK 25, so no local Java 25 install is
needed. The universal jar is produced by the `platforms:engine` module and copied
into the root `build/` directory.

The build compiles against the core plugin's published `common` module from GitHub
Packages, which needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment (a token
with `read:packages`). Offline, run `./gradlew publishToMavenLocal` in the
MCIdentity checkout first and add `mavenLocal()` through a Gradle init script.

To copy the built jar straight into a test server, set `ENGINE_PLUGIN_JAR_PATH`
to that server's `plugins/` folder before building — see
[`environment.md`](env.md).
