# Commands & Permissions

All commands live under `/rune`.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/rune` | Open the Rune GUI for the identity you are currently wearing. | none |

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcidentityrune.admin` | `op` | Administrative rune commands |

## Requires an active identity

`/rune` acts on the identity you are wearing right now. With no active identity
the command reports that and does nothing — it never falls back to a player-wide
view, because runes do not belong to players.
