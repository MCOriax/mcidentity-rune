# Changelog — 0.6.0

**Released:** 2026-11-12

A minor release. Every MCIdentityRune AI tool names a permission node, so MCAgents 6.9.0 and
later only offer a player the tools they may use and no tokens go on the rest.

## Added

- `PluginTool#getPermission()`, answered to MCAgents through the tool adapter (#38).
- `mcoriax.mcidentity.rune.tool.get_my_runes` (`default: true`) for `get_my_runes` (#38).
- `mcoriax.mcidentity.rune.tool.list_rune_types` (`default: true`) for `list_rune_types` (#38).

## Upgrading

Drop in the new jar. Players keep the tools they have today; deny a node to hide one.
Older MCAgents versions ignore the nodes.
