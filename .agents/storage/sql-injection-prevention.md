---
name: SQL Injection Prevention
description: Parameter binding and identifier allow-list rules for every query.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-abstraction]]"
source-paths:
  - common/
updated: 2026-12-05
---

# SQL Injection Prevention

## Rules

* **Every value is bound**, never concatenated. Use a prepared statement with
  `?` placeholders for all user-supplied and config-supplied values.
* **Identifiers cannot be bound**, so any column name reaching SQL must come
  from a frozen, compile-time allow-list — never from a request, a config file,
  or a player. If a feature seems to need a dynamic table name, the design is
  wrong.
* Codes supplied by players or admins are values, not identifiers. Bind them.
* Never build a query by string formatting a name the caller passed in.

## Review checklist

For each changed query, answer:

1. Is every value a bound parameter?
2. Does any identifier come from outside a frozen constant?
3. Could a crafted code change the statement's shape rather than its data?
