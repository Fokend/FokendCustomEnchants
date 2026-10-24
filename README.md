# Fokend Custom Enchants

Paper plugin with six custom enchants:

- **Drill** — breaks a 3×3 area with the server's regular protection, drops, experience, and durability handling.
- **Pull** — pulls hit targets toward the player.
- **Jackal** — a full set reduces heavy damage and wears down the armor.
- **Ash** — once every 10 minutes, lethal damage leaves the wearer frozen in ash for 10 seconds. Another player can revive them by right-clicking with a golden apple or enchanted golden apple.
- **Gravedigger I/II** — a shovel has a 10%/20% chance to uncover a chest below Y=40. It uses the vanilla desert-pyramid loot table; level II adds a bonus treasure item.
- **Shadow Deal** — shoot yourself with the enchanted bow to avoid arrow damage and steal one random beneficial potion effect from each enemy within 10 blocks. Cooldown: 40 seconds.

## Requirements

- Minecraft/Paper 1.21.11
- Java 21

## Install

Copy the latest JAR from `releases/` into the server's `plugins` folder and restart the server.

## Commands

- `/ce help` — command help
- `/ce list` — list enchants
- `/ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal> [level]` — apply an enchant to the held item
- `/ce book <drill|pull|jackal|ash|gravedigger|shadow_deal> [level]` — give an enchanted book

`/ce enchant` and `/ce book` require `customenchants.admin` or operator status.
