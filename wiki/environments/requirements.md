# Requirements

What `MCIdentityRune` must do, and what it deliberately does not.

## Purpose

`MCIdentityRune` is a standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin. It adds **runes**:
a rune is a permanent slot assignment on a player.

The rune system used to live inside the core plugin. It has been split out so
the core stays small.

## Functional requirements

| # | Requirement |
|---|---|
| R1 | A rune type is registered once and listed for the whole server. |
| R2 | A player may hold one rune per slot. |
| R3 | An assignment is permanent. Equipping a rune into an occupied slot is refused, never replaced. |
| R3a | A player may hold a given rune code in at most one slot. Equipping a rune it already holds is refused. |
| R4 | Clearing a slot removes the assignment without touching other slots. |
| R5 | A player sees and edits their own runes. With MCIdentityProfessions, only while wearing a profession other than the base one. |

## Non-functional requirements

| # | Requirement |
|---|---|
| N1 | This plugin owns `identity_runes` and `identity_equipped_runes` and touches no other plugin's tables. |
| N2 | Every row is keyed by the player's own UUID. |
| N3 | Persistence never blocks a game or region thread. |
| N4 | Storage is selectable: SQLite, MySQL, PostgreSQL, MongoDB, or the central server. |
| N5 | Reads fail soft to an empty result; schema initialization fails loudly. |
| N6 | Failing to read the player, or the worn profession on a server with professions, shows nothing and writes nothing. |

## Out of scope

* Identities and stats, owned by MCIdentity; professions and EXP, owned by MCIdentityProfessions.
* Skills — owned by the separate MCIdentitySkills add-on, which stores its data on
  the item rather than in a database.
