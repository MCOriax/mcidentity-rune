---
name: 0009 Professions Are Optional
description: The base profession rule applies only on a server that installs MCIdentityProfessions.
tags:
  - agents/decision
related:
  - "[[mcidentity-integration]]"
updated: 2027-01-01
---

# 0009 Professions Are Optional

## Context

MCIdentity 9.0.0 no longer has professions, and some servers run without them.

## Decision

MCIdentityProfessions is a soft dependency. With it installed, runes need a worn profession other than `player`.
Without it, every loaded player may use runes. Installed but not started, nothing is shown or written.

## Consequences

- This narrows [[0004-key-runes-by-player-uuid]]: the profession gate holds only with professions.
