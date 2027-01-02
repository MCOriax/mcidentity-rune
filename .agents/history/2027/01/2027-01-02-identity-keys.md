---
name: Players without an identity key
description: Loaded check uses isLoaded, 0.19.0.
tags:
  - agents/history
updated: 2027-01-02
---

# Players without an identity key

MCIdentity 10.0.0 gives a session only to a player who wears a key, so `getSession` no longer says whether a player is loaded. The plugin asks `isLoaded` and needs core 10.0.0.
