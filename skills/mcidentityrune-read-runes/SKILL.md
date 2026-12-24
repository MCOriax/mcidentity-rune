---
name: mcidentityrune-read-runes
description: Lets another plugin read the runes a player has equipped in MCIdentityRune, with their names. Use it when your plugin shows or checks the runes of a player, online or offline.
metadata:
  tags: agents/skill plugin/mcidentityrune
  updated: "2026-12-24"
---

# Read the Equipped Runes of a Player

MCIdentityRune stores which rune a player holds in which slot.

## When to Use

- Your plugin shows the runes of a player, or checks whether they hold one.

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
    compileOnly 'io.github.mcoriax:mcidentity-rune-api:0.11.1'
    compileOnly 'io.github.mcoriax:mcidentity-rune-common:0.11.1'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add the class. It uses `io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider`, from Bukkit's services manager:

```java
package com.example.yourplugin;

import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.Bukkit;

/** Logs the runes of a player. Create it only when MCIdentityRune runs. */
public final class RuneReader {

    private final MCIdentityRuneProvider runes =
            Bukkit.getServicesManager().load(MCIdentityRuneProvider.class);

    public void log(UUID playerUuid, Logger logger) {
        if (runes == null) {
            return;
        }
        runes.getEquippedRunes(playerUuid).thenAcceptBoth(runes.getRunes(), (slots, types) ->
                slots.forEach((slot, code) -> {
                    String name = types.stream()
                            .filter(type -> type.getSystemCode().equals(code))
                            .map(Rune::getDisplayName)
                            .findFirst().orElse(code);
                    logger.info("Slot " + slot + ": " + name);
                }));
    }
}
```

2. Create it only when MCIdentityRune runs:

```java
if (getServer().getPluginManager().isPluginEnabled("MCIdentityRune")) {
    new RuneReader().log(java.util.UUID.randomUUID(), getLogger());
}
```

3. Know the contract:

   - `CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid)`: slot number to rune code, lower case.
     A null UUID throws `NullPointerException`. The menu shows slots 1 to 10, and slot 10 is the ultimate.
   - `CompletableFuture<Collection<Rune>> getRunes()`. `io.github.mcoriax.mcidentityrune.api.model.Rune` has
     `getSystemCode()`, `getDisplayName()`, `getItem()`.
   - No runes, or storage failing, gives an empty map or collection.
   - Runes stay the same whichever profession the player wears.
   - Call it from any thread. The future completes on a storage thread, so go back to the player's thread (on Folia the
     entity scheduler) before you use the server API. Never `join()` it on a game thread.

## Without MCIdentityRune

The class is never created. `load` gives `null` while MCIdentityRune is not enabled. Its `config.yml` ships with `enable: false`, so that
is the default.

## Verification

1. As an operator wearing a profession other than `player`, run `/rune register strength Strength` and
   `/rune set 1 strength`. Then call `log` for that player. It names slot 1.
