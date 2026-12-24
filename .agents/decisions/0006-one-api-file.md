---
name: One API File
description: MCIdentityRuneProvider is the whole API, replaces the RuneProvider interface, and is registered with Bukkit's services manager.
tags:
  - agents/decision
related:
  - "[[provider-contract]]"
date: 2026-12-24
status: accepted
updated: 2026-12-24
---

# One API File

## Context

The same functions were declared in `RuneProvider`, repeated by a provider class with a
static `instance`. MCIdentity 7.0.0 also dropped its static lookups.

## Decision

`common/.../MCIdentityRuneProvider` is the only declaration of the API. It only checks
arguments and delegates, and is registered with Bukkit's services manager. `RuneProvider`,
the static `instance` and `shutdown` on the provider are removed; the plugin closes the
storage itself. MCIdentity 7.0.0 is required.

## Consequences

* Breaks plugins that used `RuneProvider`, `instance` or `shutdown`: a minor version below 1.0.0.
* A new API function is added only in the provider; logic goes in another class.
* The server refuses to run this plugin on MCIdentity older than 7.0.0.
