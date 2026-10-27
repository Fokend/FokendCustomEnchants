# Fokend Custom Enchants

Paper plugin with eight custom enchants:

- **Drill** — breaks a 3×3 area with the server's regular protection, drops, experience, and durability handling. Conflicts with **Gravedigger**.
- **Pull** — pulls hit targets toward the player.
- **Jackal** — a full set reduces heavy damage and wears down the armor.
- **Ash** — once every 10 minutes, lethal damage leaves the wearer frozen in ash for 10 seconds. Another player can revive them by right-clicking with a golden apple or enchanted golden apple.
- **Gravedigger** — single-level shovel enchant with a 0.5% chance to uncover a chest below Y=40 containing Desert Pyramid loot plus extra valuable items. Opening the chest has a 45% chance to succeed and a 55% chance to explode. Conflicts with **Drill**.
- **Shadow Deal** — shoot yourself with the enchanted bow to avoid arrow damage and steal one random beneficial potion effect from each enemy within 10 blocks. Cooldown: 40 seconds.
- **Adaptation (Адаптация)** — chestplate enchant (max lvl 2). Lvl 1: requires 12 hits of a damage cause to gain 15s immunity to it. Lvl 2: requires 8 hits to gain 30s immunity. After immunity is granted, 30s cooldown before hits can be accumulated again.
- **Resilience (Стойкость)** — chestplate enchant (max lvl 2). Delays incoming damage (Lvl 1: 20%, Lvl 2: 35%), dealing it gradually over 3 seconds. Eating a golden apple resets the delayed damage.

## Requirements

- Minecraft/Paper 1.21.11
- Java 21

## Install

Copy the latest JAR from `releases/` into the server's `plugins` folder and restart the server.

## Commands

- `/ce help` — command help
- `/ce list` — list enchants
- `/ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [level]` — apply an enchant to the held item
- `/ce book <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [level]` — give an enchanted book

`/ce enchant` and `/ce book` require `customenchants.admin` or operator status.
