# Runes

A **rune** is a permanent slot assignment on an identity. It is not an item and
not a player property: swap identity and your runes change with it.

## The two halves

| Concept | Stored in | Meaning |
|---|---|---|
| The **registry** | `identity_runes` | Which rune types exist on this server: a unique system code, a display name, and an optional item template. |
| The **assignments** | `identity_equipped_runes` | Which rune a given identity holds in a given slot. |

Registering a rune type does not give it to anybody. It only declares that the
type exists, so an identity can later be assigned it.

## Slots

* An identity holds **one rune per slot**.
* Equipping a rune into an occupied slot **replaces** whatever was there.
* Clearing a slot removes just that assignment; the identity's other slots are
  untouched.
* Slot numbers are stable — a rune stays where it was put until something moves
  it.

## Keyed by identity, never by player

This is the invariant the whole plugin is built around:

```text
player  ──wears──▶  identity  ──holds──▶  runes
```

A player wearing a different identity has different runes. Nothing in this
plugin is stored against a player UUID, and the API takes an identity UUID
everywhere precisely so that mistake cannot be made quietly.

The consequence worth stating plainly: **there is no "this player's runes"**.
There is only "this identity's runes", and which identity that is depends on what
the player is wearing at the moment you ask.

## Registering rune types

Rune types are registered idempotently at startup, so declaring the same type on
every boot is harmless and is how a server keeps its catalogue in sync with its
configuration.

## When a rune cannot be shown

If the plugin cannot resolve which identity a player is wearing — they are
between identity swaps, or the core plugin is briefly unreachable — it shows
**nothing**. It never falls back to a player-wide lookup, because that would
show one identity's runes while the player is wearing another.

## What runes are not

* **Not items.** Unlike a skill item, a rune is not something you hold, trade, or
  drop. It is state attached to the identity.
* **Not profession restricted.** Any identity may hold any registered rune; the
  profession restriction belongs to the skill add-on, not here.
* **Not behaviour.** This plugin records which rune an identity holds. What a
  rune *does* is up to whatever reads that assignment.
