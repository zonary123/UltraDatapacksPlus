<div align="center">

# UltraDatapacksPlus

**Supercharge Cobblemon's native datapacks with CobbleUtils — 100% server-side.**

[![Latest Release](https://img.shields.io/github/v/release/zonary123/UltraDatapacksPlus?style=flat-square&color=2ecc71)](https://github.com/zonary123/UltraDatapacksPlus/releases)
[![CI Build](https://img.shields.io/github/actions/workflow/status/zonary123/UltraDatapacksPlus/build.yml?branch=main&style=flat-square)](https://github.com/zonary123/UltraDatapacksPlus/actions)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen?style=flat-square)](#requirements)
[![Cobblemon](https://img.shields.io/badge/Cobblemon-1.8.4%2B-3498db?style=flat-square)](#requirements)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-e67e22?style=flat-square)](#requirements)
[![Server-Side](https://img.shields.io/badge/Environment-100%25%20Server--Side-9b59b6?style=flat-square)](#why-ultradatapacksplus)
[![License](https://img.shields.io/badge/License-CC--BY--NC--4.0-lightgrey?style=flat-square)](#license)

[**Usage Wiki**](common/src/main/resources/WIKI.md) · [**Changelog**](CHANGELOG.md) · [**Releases**](https://github.com/zonary123/UltraDatapacksPlus/releases) · [**Quick Start**](#quick-start)

</div>

---

## What Is UltraDatapacksPlus?

**UltraDatapacksPlus** bridges **Cobblemon's native datapack system** with the full power of **CobbleUtils**—unlocking permissions, 37 player/world conditions, server economy, cooldowns, weighted rewards, animations, and real/in-game seasonal calendars **without requiring any client-side mod installation**.

It does **not** invent a separate datapack format or replace Cobblemon's JSONs. Instead, it plugs directly into Cobblemon's own native adapters so server owners and datapack creators can simply add richer logic right inside the Cobblemon datapack files they already use.

> **Looking for JSON syntax, all 37 CobbleUtils conditions, and copy-paste examples?**
> Open the complete [**WIKI.md**](common/src/main/resources/WIKI.md) *(also auto-extracted into `config/cobbleutils/ultradatapacksplus/WIKI.md` on server startup)*.

---

## Why UltraDatapacksPlus?

### The Problem
Vanilla Cobblemon datapacks are great for singleplayer, but multiplayer servers quickly hit a wall: **native datapacks don't know about your server's economy, ranks, or custom events.**

### What You Can Build With It
- **Rank & Progression Gates:** Lock TMs, rare wild spawns, boss drops, or evolutions behind LuckPerms permissions, held items, party Pokémon, custom zones, or nested `AND`/`OR`/`NOT` conditions.
- **Custom Economy & Cooldowns:** Charge server currency, enforce human-readable cooldowns (`30s`, `5m`, `1h`), or roll failure chances inside fossils, drops, dialogues, and Pokémon interactions—without writing a single line of Java.
- **Seasonal Worlds (Real or In-Game):** Drive seasonal spawns, berry yields, evolutions, and NPC shops using either real-world dates/weekends or a configurable **in-game Minecraft calendar** (e.g. 4 seasons or 12 virtual months).
- **Zero-Code NPC Shops & Rewards:** Trigger CobbleUtils loot tables, animations, private sounds, particle bursts, and formatted messages directly from Cobblemon's native dialogues, interactions, drops, and fossils.

---

## Architecture Highlights

- **100% Vanilla-Client Safe:** Everything runs strictly server-side with safe wire fallbacks for synced registries (TMs, requirements, baits, fossils). Unmodified Cobblemon clients never disconnect.
- **Native CobbleUtils Models:** Directly reuses CobbleUtils' `Condition` (37 types), `AdvancedItemChance`, `EconomyUse`, `DurationValue`, `Sound`, and `Particle` models instead of reinventing them.
- **Fair Transactional Rules (`rules`) & `defaults.json`:** Rules evaluate in strict order (`condition` → `cooldown` check → `economy` balance → `fail_chance` → charge/cooldown → `on_success`). Players are never charged or put on cooldown if a condition fails or if a roll fails (unless you opt in with `chargeOnFail: true` / `applyOnFail: true`). Omitted hooks log a clear console warning and fall back to `defaults.json`.
- **Built for High-Population Servers:** Cached date lookups, `EnumSet` day checks, O(1) month bitmasks, Caffeine-cached MoLang condition parsing, and defensive error handling across every module.
- **Live Module Control:** Enable or disable any of the 11 modules at runtime via `/udp toggle <module>` without restarting the server.

---

## Included Modules (11 Native Cobblemon Systems)

| Module ID | Native Cobblemon System | Capabilities Added |
| :--- | :--- | :--- |
| **`tm`** | `data/cobblemon/tms/*.json` | Gate TM unlocks behind permissions or any CobbleUtils `Condition`. |
| **`fossils`** | Fossil Multiblock (`fossil_extensions`) | Weighted revival pools, custom revival times, `CustomModelData`/NBT custom fossil items, and composable `rules`. |
| **`spawning`** | Any spawn JSON `condition` | Restrict spawns by CobbleUtils `Condition`, player radius, real dates, weekends, or Minecraft calendar months. |
| **`spawn_rules`** | `data/<ns>/spawn_rules/*.json` | Gate or multiply spawn weights (`weightMultiplier`) using CobbleUtils `Condition`s and calendars. |
| **`drops`** | `species/*.json` & `species_additions/*.json` | Rule-powered conditional drops with items, economy rewards, cooldowns, sounds, and `AdvancedItemChance`. |
| **`interactions`** | `data/<ns>/pokemon_interactions/*.json` | Rule-gated commands, formatted messages, and Pokémon trait edits (shiny, scale, friendship, levels, aspects). |
| **`baits`** | `data/<ns>/spawn_bait_effects/*.json` | Fishing & PokéSnack effects: Hidden Ability, scale multiplier, bonus levels, shiny chance, custom aspects. |
| **`requirements`** | Evolution & Interaction `requirements` | Gate evolutions/interactions by CobbleUtils `Condition`, permission, real dates/weekends, or Minecraft months. |
| **`dialogues`** | `data/<ns>/dialogues/*.json` | Native dialogue predicates (`Condition` + calendars) and rule-powered actions—no hand-written MoLang needed. |
| **`molang`** | Player MoLang (`q.player.*`) | 9 server-side functions for permissions, conditions, economy, commands, messages, and Minecraft calendar queries. |
| **`berries`** | Berry `growthFactors` | Bonus berry yields by time of day, real-world months, or configurable in-game Minecraft calendar months. |

---

## Requirements

| Dependency | Version | Required? | Purpose |
| :--- | :--- | :--- | :--- |
| **Minecraft** | `1.21.1` (Fabric / NeoForge) | Required | Server platform |
| **Cobblemon** | `1.8.4+` | Required | Base Cobblemon registries & datapacks |
| **CobbleUtils** | Latest `1.21.1` | Required | Conditions, economy, permissions, rewards, formatting |
| **CobblemonPatches** | `1.2.9+` | Optional *(recommended)* | Full server-side TM unlock enforcement on Cobblemon 1.8.x |

---

## Quick Start

1. Download the **Fabric** or **NeoForge** jar from [**Releases**](https://github.com/zonary123/UltraDatapacksPlus/releases) and place it in your server's `mods/` folder alongside Cobblemon and CobbleUtils.
2. Start the server. Configs (`config.json`, `defaults.json`, `lang/en.json`) and the full **`WIKI.md`** are generated automatically in `config/cobbleutils/ultradatapacksplus/`.
3. Run `/udp example` followed by `/reload` to export a ready-to-test example datapack showcasing all 11 modules straight into your world's `datapacks/` folder!

| Command *(permission: `ultradatapacksplus.admin` / OP 2)* | Description |
| :--- | :--- |
| `/udp status` | Shows the enabled/disabled status of all 11 modules. |
| `/udp toggle <module>` | Enables or disables any module live without restarting. |
| `/udp reload` | Reloads `config.json`, `defaults.json`, `lang/*.json`, and refreshes `WIKI.md`. |
| `/udp example` *(alias: `/udp importexample`)* | Exports the bundled 11-module example datapack into the active world. |

---

## Building from Source

Requires **JDK 21**:

```bash
./gradlew build
```

Production jars are generated in `fabric/build/libs/` and `neoforge/build/libs/`.

---

## License

Licensed under **CC-BY-NC-4.0**. Created by **zonary123**.
