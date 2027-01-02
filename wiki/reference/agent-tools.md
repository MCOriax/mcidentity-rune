# MCAgents AI Tools

When the optional [MCAgents](https://github.com/MCPaimon/mcagents) plugin is
installed, MCIdentityRune registers AI tools with it, so a player can ask the
in-game AI about their own runes. MCAgents is **optional**: without it the
plugin works exactly the same and logs one line saying the tools were not
registered.

## Tools

| Tool | Returns |
|---|---|
| `get_my_runes` | The calling player's rune slots, with the profession they wear when MCIdentityProfessions is installed: the rune in each filled slot (display name and code), the empty slots, and which slot is the ultimate slot. |
| `list_rune_types` | Every rune type registered on the server, by code and display name — the same catalogue `/rune list` shows. |

These two take no arguments and are **read-only**.

## Operator tools

Each change waits for a confirmation, and only operators have the nodes. `get_player_runes` only reads.

| Tool | Does |
|---|---|
| `get_player_runes` | Lists the filled rune slots of any player, by name or UUID, also of one who is offline. |
| `equip_rune` | Equips a rune into an empty slot of a named online player. It is in the `reward` category, so another plugin can give a rune as a reward. |
| `clear_rune_slot` | Empties a slot of a named online player. |
| `register_rune` | Registers a rune type. |
| `rename_rune` | Renames a rune type. |
| `delete_rune` | Deletes a rune type and empties its slots. |

The node of each is `mcoriax.mcidentity.rune.tool.<name>`, default `op`.

## Who can use them

* **In-game players only** for the two read tools. A read tool called for the console, the server, or any
  account that is not an online player answers
  `Error: <tool> is only available to an in-game player.` and reads nothing.
* **Your own data only.** `get_my_runes` has no target argument: it always
  answers for the calling player, so it cannot be pointed at
  somebody else. `list_rune_types` names rune types only, never who holds them.
* No permission node is needed, matching `/rune` and `/rune list`, which every
  player has by default.

## What the answers mean

* Runes belong to the **player** and are read by the player UUID. Wearing
  another profession does not change them.
* A player who is not loaded yet, or who wears the base `player` profession of
  MCIdentityProfessions, is shown no runes, with a sentence saying why.
* A storage read that fails answers with an error asking to try again, never
  with an empty slot list.

## How it is wired

* The tools live in the pure Java `tools` module and are shaded into the
  universal jar. They implement the tool contract of the MCLibs plugin, which
  MCAgents 9.0.0 or newer runs, so this plugin does not compile against MCAgents.
* `MCAgents` is listed under `softdepend` in `plugin.yml`, so it enables first.
  Registration happens once, at the end of this plugin's enable.
* An MCAgents older than 9.0.0 does not offer that contract. The plugin then logs
  the same line as without MCAgents and carries on without the tools.

## Permissions

Every tool has its own permission node. MCAgents only offers a player the
tools they are OP for or hold the node of, so nobody spends tokens on a tool they cannot
use, and checks the node again when the tool runs. The server caller is never
restricted.

| Tool | Node | Default |
|---|---|---|
| `get_my_runes` | `mcoriax.mcidentity.rune.tool.get_my_runes` | `true` |
| `list_rune_types` | `mcoriax.mcidentity.rune.tool.list_rune_types` | `true` |

`mcoriax.mcidentity.rune.tool.*` grants every tool with a `true` default; deny one node to hide that tool from a player.
