[Русский](../README.md) | **English** | [Қазақша](README.kk.md) | [Español](README.es.md)

# FokendCustomEnchants

![Paper 1.21.11](https://img.shields.io/badge/Paper-1.21.11-blue)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![All Rights Reserved](https://img.shields.io/badge/License-All%20Rights%20Reserved-red)

A custom enchantments plugin for **Paper 1.21.11** (Java 21) registering **13 enchantments** natively through Paper's Registry Bootstrap (`RegistryEvents.ENCHANTMENT`), with full support for enchanting tables, villager trades, loot tables, anvils, and grindstones.

---

## Enchantments

| Enchant | ID | Max Lvl | Applicable Items | Tier | Mechanics |
|---|---|---|---|---|---|
| **Drill** | `drill` | I | Pickaxes, shovels | Standard | Breaks a 3×3 area respecting server protection, drops, XP, and durability. Conflicts with **Gravedigger**. |
| **Pull** | `pull` | II | Swords, axes, trident | Standard | Pulls struck targets toward the attacker. |
| **Jackal** | `jackal` | V | Armor | Standard | A full armor set reduces heavy incoming damage at the cost of extra durability wear. |
| **Ash** | `ash` | I | Chestplates | Standard | Once every 10 minutes, lethal damage freezes the wearer in ash for 10s; another player can revive them by right-clicking with a golden or enchanted golden apple. |
| **Gravedigger** | `gravedigger` | I | Shovels | Treasure | 0.5% chance below `Y=40` to unearth a chest with Desert Pyramid loot and valuables: 45% safe open, 55% explosion. Conflicts with **Drill**. |
| **Shadow Deal** | `shadow_deal` | I | Bows | Standard | Shooting yourself negates arrow damage and steals 1 random beneficial potion effect from enemies within 10 blocks (40s CD). |
| **Adaptation** | `adaptation` | II | Chestplates | Treasure | Lvl I: 12 hits of a damage cause grant 15s immunity. Lvl II: 8 hits grant 30s immunity (30s cooldown before re-stacking). |
| **Resilience** | `resilience` | II | Chestplates | Standard | Delays part of incoming damage (I: 20%, II: 35%) over 3s. Eating a golden apple cancels pending delayed damage. |
| **Headhunter** | `headhunter` | III | Bows | Standard | Custom bow enchantment (up to level III). |
| **Duelist** | `duelist` | II | Swords | Standard | In 1v1 fights (10-block radius), increases attack speed (I: +5%, II: +10%). |
| **Bracing** | `bracing` | II | Leggings | Standard | Reduces or cancels knockback (I: −50%; sneaking or Lvl II grants full knockback immunity). |
| **Gravity Leap** | `gravity_leap` | I | Boots | Treasure | Forward burst leap (10s CD) with 5s fall-damage immunity. |
| **Effect Scanner** | `effect_scanner` | I | Helmets | Standard | Displays active potion effects above nearby entities within 10 blocks (visible only to the wearer). |

> **Treasure tier:** `gravedigger`, `adaptation`, and `gravity_leap` are excluded from enchanting tables, villager trades, and standard random loot.

---

## Requirements & Installation

- **Platform:** Paper `1.21.11` (`api-version: 1.21`)
- **Java:** 21
- **Release JAR:** [GitHub Releases](https://github.com/Fokend/FokendCustomEnchants/releases/latest)

1. Copy the JAR from [Releases](https://github.com/Fokend/FokendCustomEnchants/releases/latest) into your server's `plugins/` folder.
2. Perform a full server restart (required for bootstrap registry registration).

---

## Commands & Permissions

Aliases: `/customenchants`, `/customenchant`.

| Command | Permission | Description |
|---|---|---|
| `/ce help` | — | Show command help |
| `/ce list` | — | List available enchantments |
| `/ce enchant <id> [level]` | `customenchants.admin` | Apply an enchantment to the held item |
| `/ce book <id> [level]` | `customenchants.admin` | Give an enchanted book |

---

## Building from Source

```bash
./gradlew build
```

The output JAR is generated in `build/libs/`.

---

## License & Author

© 2026 **Fokend**. [All Rights Reserved](../LICENSE).  
Use, copying, modification and distribution require written permission from the author. Distribution under another name will lead to legal action.  
Author: **Fokend**.
