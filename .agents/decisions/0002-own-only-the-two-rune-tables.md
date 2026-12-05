---
name: 0002 Own Only the Two Rune Tables
description: The plugin creates and touches only identity_runes and identity_equipped_runes and never another plugin's table.
tags:
  - agents/decision
  - area/storage
date: 2026-08-28
status: accepted
related:
  - "[[storage-ownership]]"
  - "[[rune-data-model]]"
---

# 0002 Own Only the Two Rune Tables

## Context

The MCIdentity ecosystem is a core plugin plus add-ons, and each must be installable and removable on its own.

## Decision

This plugin creates, migrates, reads and writes only `identity_runes` and `identity_equipped_runes`. It never joins onto or declares a foreign key to a core table, and reads only the worn profession from the core, from memory.

## Consequences

- The core schema can change without breaking this add-on.
- Dropping this plugin's tables never corrupts core data.

## Evidence

- [[storage-ownership]]
- [[rune-data-model]]
