---
name: Runes Alert and Player Lookup
description: Release 0.20.0, a chat message for the player when somebody changes their runes, and the runes of any player for operators.
tags:
  - agents/history
date: 2027-01-02
---

# Runes Alert and Player Lookup

- A change by an operator, a reward or the AI is told to the player through `PlayerAlerts` of MCLibs 0.20.0, with the setting `alerts.rune_changed`.
- `get_player_runes` comes from `PlayerLookupTool` and reads offline players.
