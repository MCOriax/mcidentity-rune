# Developer API

Other plugins can compile against the published `mcidentity-rune-api` and
`mcidentity-rune-common` modules.

## Coordinates

Published to the GitHub Maven registry under the `io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-rune-api` | Pure Java contracts: the rune model and the persistence interface. |
| `mcidentity-rune-common` | The provider facade and the storage backends. |
| `mcidentity-rune-bukkit` | The plugin: `MCIdentityRunePlugin`, the runtime service, the change event, GUI, listeners, and commands. |

Declare them `compileOnly` and add `MCIdentityRune` to your `plugin.yml` `depend` or
`softdepend` list; the server provides the classes at runtime.

```groovy
// build.gradle
dependencies {
    // MCIdentityRune — provided by the server at runtime, so compileOnly only.
    compileOnly 'io.github.mcoriax:mcidentity-rune-api:0.0.0'
    compileOnly 'io.github.mcoriax:mcidentity-rune-common:0.0.0'
    compileOnly 'io.github.mcoriax:mcidentity-rune-bukkit:0.0.0'
}
```

> **Changed:** these artifactIds used to be the bare module names `api`,
> `common`, and `bukkit`. Every plugin in the `io.github.mcoriax` group published
> under those same coordinates, so nothing could depend on the core plugin and an
> add-on at once. The artifactId now matches the jar file name — for example
> `mcidentity-rune-api-0.0.0.jar` resolves as
> `io.github.mcoriax:mcidentity-rune-api`.

## Design guarantees

* **Pure Java boundary.** Nothing in `api` imports a Bukkit or Folia type.
* **Player-keyed.** Every method takes the player's own UUID: a player has one
  character and their runes belong to it.
* **Async by default.** Anything touching storage returns a `CompletableFuture`.
  Never block on one from a game thread.
* **Optional over null.** Absent data is `Optional.empty()` or an empty map.

## Equipping a rune

Use `RuneProvider#equipRune(playerUuid, slot, runeCode)`. It fills an empty slot and its
future says whether the slot now holds the rune. It is false when the slot was filled, the
player holds the rune in another slot, the code is not registered, or the write failed.

`setEquippedRune` replaces what the slot held, and clears the slot when the code is null.

## What the API does not offer

* No profession check. Whether the worn profession may use runes is decided by
  the plugin's own commands and menu; ask MCIdentity for the worn profession if
  you need it.
* No access to the core plugin's tables.
