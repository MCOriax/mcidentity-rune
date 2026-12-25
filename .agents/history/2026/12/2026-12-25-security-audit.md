---
name: Security Audit
description: Fixes from a security audit - one equip per slot and rune in every storage, failed writes that are reported, and database TLS.
tags:
  - agents/history
date: 2026-12-25
---

# Security Audit

- Two servers could store one rune in two slots, or replace a slot on the central server. `identity_equipped_runes` is unique by player and rune, and the central request sends `expect_empty`. `setEquippedRune` clears and fills the slot in one transaction, so a refused rune leaves the old one.
- A failed write was logged and then shown as saved. Writes now fail their future; `MCIdentityRuneService` answers the new `RuneSetResult.STORAGE_FAILED` and the player reads it.
- `/rune register` said "Registered" for a code that already existed. `createRune` answers whether it created the type. On the central server it reads the list first, because the route replaces a rune with the same code.
- MySQL ran without TLS, and no database call had a time limit. The addresses come from MCLibs, with the new key `ssl`; MongoDB has a 30 second read limit.
- `ItemStackSerializer` is gone. The item template is written with `StoredItems` of MCLibs.
- Compiles against MCLibs 0.8.0, which a server now needs. It signs central requests with an issued key and refuses `http` to another machine.
- The MCLibs libraries are named `mclibs-*` from 0.8.0 on, because the owner renames the repository to `mclibs`.
