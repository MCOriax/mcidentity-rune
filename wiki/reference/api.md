# Developer API

Other plugins can compile against the published `mcidentity-rune-api` and
`mcidentity-rune-common` modules.

## Coordinates

Published to the GitHub Maven registry under the `io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-rune-api` | Pure Java contracts: the rune model and the persistence interface. |
| `mcidentity-rune-common` | `MCIdentityRuneProvider`, the whole API, and the storage backends. |
| `mcidentity-rune-bukkit` | The plugin: `MCIdentityRuneLifecycle`, the runtime service, the change event, GUI, listeners, and commands. |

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

## The provider

`MCIdentityRuneProvider` is the whole API. Get it from Bukkit's services manager once
MCIdentityRune is enabled; `load` gives null otherwise:

```java
MCIdentityRuneProvider runes = getServer().getServicesManager().load(MCIdentityRuneProvider.class);
runes.getEquippedRunes(playerUuid)
        .thenAccept(slots -> /* slot number to rune code, off the game thread */);
```

It offers `createRune`, `getRunes`, `getEquippedRunes`, `equipRune`, `setEquippedRune`, `renameRune` and `deleteRune`.
None of them checks a permission or fires `MCIdentityRuneSetEvent`, which only `/rune` uses.

`equipRune(playerUuid, slot, runeCode)` fills an empty slot and its future says whether the
slot now holds the rune. It refuses a filled slot and a rune the player holds in another slot.
`setEquippedRune` replaces what the slot held, and clears the slot when the code is null.
`createRune` says whether it created the type; a code that exists is not changed.
The future of a write fails when the storage fails, so handle that case.

A rune is only a stored code. This plugin gives it no effect.

## What the API does not offer

* No profession check. The plugin's own commands and menu refuse the base profession when
  MCIdentityProfessions is installed; ask it for the worn profession if you need the same.
* No access to the core plugin's tables.
