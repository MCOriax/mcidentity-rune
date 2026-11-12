# MCAgents AI Tools

When the optional [MCAgents](https://github.com/MCPaimon/mcagents) plugin is
installed, MCIdentityRune registers AI tools with it, so a player can ask the
in-game AI about their own runes. MCAgents is **optional**: without it the
plugin works exactly the same and logs one line saying the tools were not
registered.

## Tools

| Tool | Returns |
|---|---|
| `get_my_runes` | The rune slots of the identity the player is wearing right now: the rune in each filled slot (display name and code), the empty slots, and which slot is the ultimate slot. |
| `list_rune_types` | Every rune type registered on the server, by code and display name — the same catalogue `/rune list` shows. |

Both tools take no arguments and are **read-only**. Neither can equip, clear,
or register anything; that stays with the `/rune` commands in
[`commands.md`](commands.md).

## Who can use them

* **In-game players only.** A tool called for the console, the server, or any
  account that is not an online player answers
  `Error: <tool> is only available to an in-game player.` and reads nothing.
* **Your own data only.** `get_my_runes` has no target argument: it always
  answers for the calling player's active identity, so it cannot be pointed at
  somebody else. `list_rune_types` names rune types only, never who holds them.
* No permission node is needed, matching `/rune` and `/rune list`, which every
  player has by default.

## What the answers mean

* Runes belong to the **active identity**, not the player. Swap identity and
  `get_my_runes` shows that identity's runes.
* No active identity, or an identity on the base `player` profession, shows no
  runes, with a sentence saying why — never another identity's runes.
* A storage read that fails answers with an error asking to try again, never
  with an empty slot list.

## How it is wired

* The tools live in the pure Java `tools` module and are shaded into the
  universal jar. They are bound to MCAgents by reflection through MCAgents' own
  classloader, so this plugin does not compile against MCAgents.
* `MCAgents` is listed under `softdepend` in `plugin.yml`, so it enables first.
  Registration happens once, at the end of this plugin's enable.
* If the installed MCAgents does not expose the expected API, the plugin logs a
  single warning and carries on without the tools.

## Permissions

Every tool has a permission node. MCAgents 6.9.0 and later only offer a player the
tools they are OP for or hold the node of, so nobody spends tokens on a tool they cannot
use, and they check the node again when the tool runs. The server caller is never
restricted. Older MCAgents versions ignore the nodes.

| Tool | Node | Default |
|---|---|---|
| `get_my_runes` | `mcoriax.mcidentity.rune.tool.get_my_runes` | `true` |
| `list_rune_types` | `mcoriax.mcidentity.rune.tool.list_rune_types` | `true` |

`mcoriax.mcidentity.rune.tool.*` grants every tool with a `true` default; deny one node to hide that tool from a player.
