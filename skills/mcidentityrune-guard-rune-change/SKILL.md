---
name: mcidentityrune-guard-rune-change
description: Lets another plugin react to or refuse a rune change made with the rune command of MCIdentityRune, through MCIdentityRuneSetEvent. Use it when only some players may equip or clear some runes.
metadata:
  tags: agents/skill plugin/mcidentityrune
  updated: "2027-01-01"
---

# Refuse a Rune Change

MCIdentityRune fires one cancellable event before a command changes a slot.

## When to Use

- Your plugin limits which runes a player may equip, charges for a change, or records changes.

Not for changes made through the API, which fire no event.

## Prerequisites

- Java 25, and a plugin for SpigotMC, PaperMC or Folia that already has the server API.
- The server runs MCIdentityRune 0.16.0 with MCLibs and MCIdentity 9.0.0 or newer.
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
    compileOnly 'io.github.mcoriax:mcidentity-rune-api:0.17.0'
    compileOnly 'io.github.mcoriax:mcidentity-rune-common:0.17.0'
    compileOnly 'io.github.mcoriax:mcidentity-rune-bukkit:0.17.0'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add the listener:

```java
package com.example.yourplugin;

import io.github.mcoriax.mcidentityrune.bukkit.event.MCIdentityRuneSetEvent;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/** Keeps the ultimate slot for players with a permission. Registered only when MCIdentityRune runs. */
public final class UltimateSlotGuard implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onSet(MCIdentityRuneSetEvent event) {
        if (event.getSlot() == 10 && event.getRuneCode() != null
                && !event.getPlayer().hasPermission("yourplugin.rune.ultimate")) {
            event.setCancelled(true);
        }
    }
}
```

2. Register it in `onEnable`:

```java
if (getServer().getPluginManager().isPluginEnabled("MCIdentityRune")) {
    getServer().getPluginManager().registerEvents(new UltimateSlotGuard(), this);
}
```

3. Know the event:

   - `io.github.mcoriax.mcidentityrune.bukkit.event.MCIdentityRuneSetEvent`, cancellable.
   - `Player getPlayer()`, `UUID getPlayerUuid()`, `int getSlot()` (1 to 10, 10 is the ultimate),
     `String getRuneCode()` (lower case, `null` when the slot is cleared).
   - Fired only by `/rune set` and `/rune clear`, before the slot is stored, on the thread of the player.
     `equipRune` and `setEquippedRune` fire nothing.
   - A command refused by MCIdentityRune's own rules (filled slot, duplicate rune, or, with MCIdentityProfessions, the base profession) fires nothing.
   - A cancelled change stores nothing. The write can still fail after an accepted event.

## Without MCIdentityRune

The listener is never registered and its class is never loaded.

## Verification

1. Without the permission, run `/rune set 10 <code>` while wearing a profession, if the server has professions. It is refused.
