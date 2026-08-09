# Commands & Permissions

All commands live under `/rune`.

## Commands

| Command | Description | Permission | Default |
|---|---|---|---|
| `/rune` | Open the Rune GUI for the identity you are currently wearing. | `mcoriax.mcidentity.rune.command.use` | everyone |
| `/rune list` | List every registered rune type. | `mcoriax.mcidentity.rune.command.list` | everyone |
| `/rune register <code> <display name>` | Register a rune type. Holding an item stores it as the type's template. | `mcoriax.mcidentity.rune.command.register` | `op` |
| `/rune set <slot> <code>` | Equip a rune into an **empty** slot of the identity you are wearing. | `mcoriax.mcidentity.rune.command.set` | `op` |
| `/rune clear <slot>` | Empty a slot. The only way an assignment is ever removed. | `mcoriax.mcidentity.rune.command.clear` | `op` |

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcoriax.mcidentity.rune.command.use` | everyone | `/rune` |
| `mcoriax.mcidentity.rune.command.list` | everyone | `/rune list` |
| `mcoriax.mcidentity.rune.command.register` | `op` | `/rune register` |
| `mcoriax.mcidentity.rune.command.set` | `op` | `/rune set` |
| `mcoriax.mcidentity.rune.command.clear` | `op` | `/rune clear` |
| `mcoriax.mcidentity.rune.admin` | `op` | Every administrative command at once (`register`, `set`, `clear`) |
| `mcoriax.mcidentity.rune.*` | `op` | Every command in this plugin |

## `/rune set` fills, it does not swap

An assignment is permanent, so `/rune set` refuses two cases rather than writing
over them:

| Case | Message |
|---|---|
| The slot already holds a rune | Rune slot N already holds a rune. An assignment is permanent, so clear the slot before setting it. |
| The identity already holds that rune elsewhere | This identity already holds `<code>` in another slot. A rune is held in one slot or none. |

Moving a rune is therefore deliberate: `/rune clear <slot>` first, then
`/rune set`. See [runes.md](../information/runes.md) for the rules themselves.

## Requires an active identity

`/rune` acts on the identity you are wearing right now. With no active identity
the command reports that and does nothing — it never falls back to a player-wide
view, because runes do not belong to players.
