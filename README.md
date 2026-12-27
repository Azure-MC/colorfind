# ColorFind

A fast-paced Minecraft **26.4.1 (Fabric)** server mini-game mod where players race to obtain items matching a randomly spun target color across multiple rounds.

---

## Features

- **Multi-Round Color Spin:** Animated color roulette in the action bar with sound effects at the start of every round.
- **Smart Item Detection:** Tracks inventory baselines at the start of each round so pre-existing items cannot score immediately.
- **No-Repeat Item Mode (Optional):** Prevent items used to score in the previous match from counting again in the next match.
- **Starter Kit & Inventory Control:** Automatically gives players a **Stone Pickaxe**, **Stone Axe**, and **8 Bread**, with item-specific checks so tools don't stack when `clearInventory` is disabled.
- **Total Wins Leaderboard:** Persistent sidebar scoreboard displaying the top 5 players with the most match wins.
- **Multi-Language Support:** Built-in English (`en`) and Bahasa Indonesia (`id`) translations for messages, HUDs, and color names.
- **Celebration Fireworks:** Spawns colorful fireworks around the match winner.

---

## Commands

| Command | Description |
| :--- | :--- |
| `/colorfind start [rounds]` | Start a new match (uses `defaultRounds` if omitted, 1–50). |
| `/colorfind stop` | Stop the currently running match. |
| `/colorfind lang <en\|id>` | Switch mod language between English and Bahasa Indonesia. |
| `/colorfind config` | View current configuration values. |
| `/colorfind config help` | View detailed descriptions of every config option. |
| `/colorfind config <key> <value>` | Update a specific configuration setting. |
| `/colorfind info` | Show general mod info and command summary. |

---

## Configuration

Settings are automatically saved to `config/colorfind.json` and can be modified in-game using `/colorfind config <key> <value>`.

| Setting | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `sidebar` | `boolean` | `true` | Show or hide the total wins leaderboard on the sidebar. |
| `firework` | `boolean` | `true` | Spawn celebration fireworks for the match winner. |
| `clearInventory` | `boolean` | `true` | Clear player inventory before giving the starter kit. |
| `starterKit` | `boolean` | `true` | Give Stone Pickaxe, Stone Axe, and 8 Bread. |
| `defaultRounds` | `integer` | — | Default number of rounds for `/colorfind start` (1–50). |
| `noRepeatItems` | `boolean` | `false` | Prevent items used in the previous match from scoring again. |

> **Tip:** When `clearInventory` is `false` and `starterKit` is `true`, ColorFind checks each player's inventory individually and only gives missing tools or tops up Bread back to 8.

---

## Requirements

- **Minecraft:** `26.4.1`
- **Mod Loader:** Fabric
- **Fabric API**