---
name: mcidentityrune-equip-rune
description: Lets another plugin put a rune into an empty slot of a player in MCIdentityRune. Use it when your plugin rewards or sells runes.
metadata:
  tags: agents/skill plugin/mcidentityrune
  updated: "2026-12-24"
---

# Equip a Rune into an Empty Slot

Grants a registered rune to a player without taking another one away.

## When to Use

- A quest, shop or drop gives a player a rune.

It checks no permission, profession or slot number and fires no event. Check your own rules first.

## Prerequisites

- Java 25, and a plugin for SpigotMC, PaperMC or Folia that already has the server API.
- The server runs MCIdentityRune 0.9.0 with MCLibs and MCIdentity 7.0.0 or newer.
- `plugin.yml` of your plugin:

```yaml
softdepend: [MCIdentityRune]
```

- `build.gradle` of your plugin. The environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN` hold a
  GitHub account and a token that can read packages. The account needs access to the repositories.

```groovy
repositories {
    maven {
        url = 'https://maven.pkg.github.com/MCOriax/mcidentity-rune'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
}

dependencies {
    compileOnly 'io.github.mcoriax:mcidentity-rune-api:0.9.0'
    compileOnly 'io.github.mcoriax:mcidentity-rune-common:0.9.0'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add the class. It uses `io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider`, from Bukkit's services manager:

```java
package com.example.yourplugin;

import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Bukkit;

/** Gives a player a rune in a free slot. Create it only when MCIdentityRune runs. */
public final class RuneGiver {

    private final MCIdentityRuneProvider runes =
            Bukkit.getServicesManager().load(MCIdentityRuneProvider.class);

    /** true when the slot now holds the rune. */
    public CompletableFuture<Boolean> give(UUID playerUuid, int slot, String code) {
        if (runes == null || slot < 1 || slot > 10) {
            return CompletableFuture.completedFuture(false);
        }
        return runes.getEquippedRunes(playerUuid).thenCompose(slots ->
                slots.containsKey(slot) || slots.containsValue(code.toLowerCase(Locale.ROOT))
                        ? CompletableFuture.completedFuture(false)
                        : runes.equipRune(playerUuid, slot, code));
    }
}
```

2. Create it only when MCIdentityRune runs:

```java
if (getServer().getPluginManager().isPluginEnabled("MCIdentityRune")) {
    new RuneGiver().give(java.util.UUID.randomUUID(), 1, "strength");
}
```

3. Know the contract:

   - `CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode)`. A null UUID or code throws
     `NullPointerException`. Codes ignore letter case.
   - `false`: the slot was refused, the code is not registered, or the write failed.
   - Keep the `getEquippedRunes` check of the example. SQLite, MySQL and PostgreSQL refuse a filled slot and a rune held
     in another slot, but MongoDB allows the second copy and the central server replaces a filled slot.
   - The menu shows slots 1 to 10. Slot 10 is the ultimate. Other numbers are stored but not shown.
   - Call it from any thread. The future completes on a storage thread, so go back to the player's thread (on Folia the
     entity scheduler) before you use the server API. Never `join()` it on a game thread.

## Without MCIdentityRune

The class is never created. `load` gives `null` while MCIdentityRune is not enabled. Its `config.yml` ships with `enable: false`, so that
is the default.

## Verification

1. Register `strength` with `/rune register strength Strength`, call `give` for your player and open `/rune`. Slot 1
   shows it. A second call gives `false`.
