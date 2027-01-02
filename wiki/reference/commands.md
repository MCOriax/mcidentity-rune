# Commands & Permissions

All commands live under `/rune`.

## Commands

| Command | Description | Permission | Default |
|---|---|---|---|
| `/rune` | Open your Rune GUI. | `mcoriax.mcidentity.rune.command.use` | everyone |
| `/rune list` | List every registered rune type. | `mcoriax.mcidentity.rune.command.list` | everyone |
| `/rune register <code> <display name>` | Register a rune type. Holding an item stores it as the type's template. A code that exists is not changed. | `mcoriax.mcidentity.rune.command.register` | `op` |
| `/rune rename <code> <display name>` | Rename a rune type. The code and the equipped runes stay. | `mcoriax.mcidentity.rune.command.rename` | `op` |
| `/rune delete <code>` | Delete a rune type and empty every slot that holds it. Not on the central server yet. | `mcoriax.mcidentity.rune.command.delete` | `op` |
| `/rune set <slot> <code> <player>` | Equip a rune for an online player. The console can use it. | `mcoriax.mcidentity.rune.command.set.others` and `.set` | `op` |
| `/rune clear <slot> <player>` | Empty a slot of an online player. The console can use it. | `mcoriax.mcidentity.rune.command.clear.others` and `.clear` | `op` |
| `/rune set <slot> <code>` | Equip a rune into one of your **empty** slots. | `mcoriax.mcidentity.rune.command.set` | `op` |
| `/rune clear <slot>` | Empty a slot. The only way an assignment is ever removed. | `mcoriax.mcidentity.rune.command.clear` | `op` |
| `/rune version check` | Checks for a newer version, see [Version check](#version-check). | `mcoriax.mcidentity.rune.command.version` | `op` |

## Ask the AI

| Command | Permission | What it does |
| --- | --- | --- |
| `/rune ask <text>` | `mcoriax.mcidentity.rune.command.ask` | Asks the AI one question or gives it one task. |
| `/rune chat [text]` | `mcoriax.mcidentity.rune.command.chat` | Starts a conversation. Write in the chat, and type `exit` to end it. |

These need MCAgents and MCAgentsChat. The AI gets only the tools of this plugin that you may use yourself, so an answer
costs few tokens. It asks before it changes something, as your `/agents mode` says. Wait for an answer before you send
the next message. Everyone has both permissions.
Changing settings also needs `mcoriax.mcidentity.rune.command.settings`, which operators have.

## Chat alerts

MCIdentityRune tells players in the chat what happened to them. Each alert is a setting that you can turn off, with
`/mclibs settings set MCIdentityRune alerts.<name> false` or by asking the AI. It counts at once.

| Setting | The player is told |
| --- | --- |
| `alerts.rune_changed` | An operator or a reward gave them a rune or emptied a slot. |

## Event and audit log

MCIdentityRune writes what happens to the log of MCLibs. `/rune log events` shows it, and `/rune log audit` shows who changed what.
Both need `mcoriax.mcidentity.rune.command.log`, which operators have. Whoever has it can also ask the AI, with `/rune ask`.

| Entry | Log | What it says |
| --- | --- | --- |
| `rune.equipped` | event | A rune went into a slot, or was refused. |
| `rune.created` | audit | A rune type was registered. |
| `rune.set` | audit | A slot was set to a rune. |
| `rune.removed` | audit | A slot was cleared. |
| `rune.renamed` | audit | A rune type was renamed. |
| `rune.deleted` | audit | A rune type was deleted. |

Every use of a command, every menu a player opens, every use of an AI tool, each changed setting, failed and slow
database calls, warnings, the start and the stop are written too. The log never holds chat, passwords, tokens, keys,
addresses, coordinates or items. [The log of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/logs.md)
explains the filters and how long entries are kept.

## Permissions

| Node | Default | Grants |
|---|---|---|
| `mcoriax.mcidentity.rune.command.use` | everyone | `/rune` |
| `mcoriax.mcidentity.rune.command.list` | everyone | `/rune list` |
| `mcoriax.mcidentity.rune.command.register` | `op` | `/rune register` |
| `mcoriax.mcidentity.rune.command.set` | `op` | `/rune set` |
| `mcoriax.mcidentity.rune.command.clear` | `op` | `/rune clear` |
| `mcoriax.mcidentity.rune.command.version` | `op` | `/rune version check` |
| `mcoriax.mcidentity.rune.command.set.others` | `op` | `/rune set` for another player |
| `mcoriax.mcidentity.rune.command.clear.others` | `op` | `/rune clear` for another player |
| `mcoriax.mcidentity.rune.command.rename` | `op` | `/rune rename` |
| `mcoriax.mcidentity.rune.command.delete` | `op` | `/rune delete` |
| `mcoriax.mcidentity.rune.admin` | `op` | Every administrative command at once (all of the above that are `op`, and the operator AI tools) |
| `mcoriax.mcidentity.rune.*` | `op` | Every command in this plugin |

## How the nodes are checked

* Every subcommand checks **its own** node before it does anything. Holding
  `mcoriax.mcidentity.rune.command.set` is enough for `/rune set`; the `.admin`
  parent is a convenience that grants all administrative nodes, not an extra
  requirement.
* A sender without the node is told so and nothing else happens — no storage read,
  no write.
* Tab completion offers only the subcommands the sender holds, and slot numbers after
  `set` or `clear` only with that subcommand's node.
* The rune menu is display-only. Clicking a slot never assigns or clears a rune, so
  it reaches no administrative action.
* `set` and `clear` act on the sender's own slots, unless a player is named and
  the sender holds the `.others` node.

## `/rune set` fills, it does not swap

An assignment is permanent, so `/rune set` refuses rather than writing over a rune:

| Case | Message |
|---|---|
| The slot already holds a rune | Rune slot N already holds a rune. An assignment is permanent, so clear the slot before setting it. |
| You already hold that rune elsewhere | You already hold `<code>` in another slot. A rune is held in one slot or none. |
| Your previous set or clear is not stored yet | Your last rune change is still being saved. Try again in a moment. |
| The code is not registered | `<code>` was not equipped. Check that /rune list shows it, then try again. |
| The storage did not answer | Rune slot `<slot>` could not be saved. Look at /rune, then try again later. |

Moving a rune is therefore deliberate: `/rune clear <slot>` first, then
`/rune set`. See [runes.md](../information/runes.md) for the rules themselves.

## Professions

With MCIdentityProfessions, a player needs a profession other than `player` to use runes; without it, every player may. While the plugin cannot read a player, the command says the runes are not ready and
does nothing.

## Version check

`/rune version check` compares the running version with the newest `v{version}` tag of
[MCOriax/mcidentity-rune](https://github.com/MCOriax/mcidentity-rune) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcoriax.mcidentity.rune.command.version`, which operators have by default.

The repository is public, so the check needs no token.
