# Developer API

Other plugins can compile against the published `api` and `common` modules.

## Coordinates

Published to the GitHub Maven registry under the `io.github.mcoriax` group:

| Artifact | Contents |
|---|---|
| `mcidentity-rune-api` | Pure Java contracts: the rune model and the persistence interface. |
| `mcidentity-rune-common` | The provider facade and the storage backends. |
| `mcidentity-rune-bukkit` | The Bukkit layer: GUI, listeners, and commands. |

Declare them `compileOnly` and add `MCIdentityRune` to your `plugin.yml` `depend` or
`softdepend` list; the server provides the classes at runtime.

## Design guarantees

* **Pure Java boundary.** Nothing in `api` imports a Bukkit or Folia type.
* **Identity-keyed.** Every method takes an **identity** UUID, never a player
  UUID. The signature is where that distinction is enforced.
* **Async by default.** Anything touching storage returns a `CompletableFuture`.
  Never block on one from a game thread.
* **Optional over null.** Absent data is `Optional.empty()` or an empty map.

## What the API does not offer

* No player-keyed lookup. Resolve the player's active identity through
  MCIdentity first, then ask this plugin about that identity.
* No access to the core plugin's tables.
