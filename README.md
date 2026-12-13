# UltraDatapacksPlus

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen)](#requirements)
[![Cobblemon](https://img.shields.io/badge/Cobblemon-1.8.4%2B-blue)](#requirements)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-orange)](#requirements)
[![Server-Side](https://img.shields.io/badge/Environment-100%25%20Server--Side-purple)](#how-it-works)
[![License](https://img.shields.io/badge/License-CC--BY--NC--4.0-lightgrey)](#license)

**UltraDatapacksPlus** supercharges **Cobblemon's native datapacks** with the full power of **CobbleUtils**—permissions, conditions, economy, cooldowns, custom reactions, and real/in-game calendars—all **100% server-side** so players on unmodified Cobblemon clients can join seamlessly.

> **Looking for JSON syntax, copy-paste examples, and configuration guides?**
> Read the full [**WIKI.md**](common/src/main/resources/WIKI.md) *(also auto-generated inside `config/cobbleutils/ultradatapacksplus/WIKI.md` on server startup)*.

---

## What Problem Does It Solve?

Cobblemon's datapack system is already flexible for vanilla gameplay, but multiplayer servers constantly hit the same wall: **native datapacks don't know about your server's ecosystem.**

Out of the box, a Cobblemon datapack cannot:
- Require a **LuckPerms permission** or **CobbleUtils `Condition`** to unlock a TM, trigger a spawn, claim a drop, or evolve a Pokémon.
- Charge **server currency** (Impactor / CobbleUtils economy), enforce **per-player cooldowns**, or roll a **failure chance** inside dialogues, interactions, drops, or fossils.
- Run **seasonal events** tied to either **real-world dates/weekends** or an **in-game Minecraft calendar** (e.g. every 30 Minecraft days = 1 month).
- Send formatted messages, play private sounds, deposit rewards, or execute console/player commands directly from Cobblemon's native JSON files.

**UltraDatapacksPlus does NOT replace Cobblemon datapacks or force you into proprietary formats.** Instead, it plugs directly into Cobblemon's own native datapack adapters so you simply add new capabilities right inside the Cobblemon JSON files you already use.

---

## How It Works

### 100% Server-Side & Vanilla-Client Safe
Every extension runs strictly on the server. Where Cobblemon syncs registries to the client (such as TMs, requirements, baits, or fossils), UltraDatapacksPlus automatically uses safe vanilla wire fallbacks so unmodified clients **never disconnect** and never see broken entries.

### Native CobbleUtils Ecosystem Integration
UltraDatapacksPlus reuses **CobbleUtils' own native models** directly inside Cobblemon datapacks instead of reinventing them:
- **`Condition`** — Every CobbleUtils condition type works natively inside Cobblemon spawns, spawn rules, drops, TMs, evolutions, dialogues, interactions, fossils, and MoLang scripts.
- **`AdvancedItemChance`** — Trigger full CobbleUtils loot tables, animations, item/Pokémon rewards, and permission-scaled drops directly from any `ActionHook`.
- **`EconomyUse`, `DurationValue`, `Sound`, and `Particle`** — Native CobbleUtils economy providers, human-readable cooldowns (`"30s"`, `"5m"`, `"1h"`), sounds, and particle effects.

### Composable Rules (`rules`) & Global Fallbacks (`defaults.json`)
Instead of repeating flat message/command fields across every datapack, supported adapters accept a composable `rules` list (`condition`, `economy`, `cooldown`, `fail_chance`, `on_success`) evaluated in strict transactional order:
- Players are **never** charged money or locked into a cooldown if a condition, cooldown, or balance check fails.
- `fail_chance` rolls **before** deducting currency or setting cooldowns—by default (`chargeOnFail: false`, `applyOnFail: false`), failed attempts do not punish the player's wallet or cooldown unless you explicitly opt in (`"chargeOnFail": true` / `"applyOnFail": true`) for risk-based mechanics.
- If a datapack omits a reaction hook (like `onDeny`, `onFail`, or `onSuccess`), the mod logs a helpful console warning and automatically falls back to your customizable defaults in `config/cobbleutils/ultradatapacksplus/defaults.json`.

### Built for High-Population Servers
- **Zero-allocation hot paths:** Cached calendar lookups (`DateCache`), `EnumSet` day checks, O(1) month bitmasks, and bounded Caffeine caches for MoLang condition parsing.
- **Fault-tolerant by design:** Malformed datapack entries log a clear error and fall back safely instead of crashing server ticks.
- **Live module management:** Turn any of the 11 modules on or off at runtime with `/udp toggle <module>` without restarting the server.

---

## What Can You Customize? (11 Native Systems)

| Module | Native Cobblemon System Extended | What You Can Build |
| :--- | :--- | :--- |
| **`tm`** | `data/cobblemon/tms/*.json` | Lock TMs behind LuckPerms permissions or any CobbleUtils `Condition`. |
| **`fossils`** | Fossil Multiblock (`fossil_extensions`) | Weighted revival pools, custom revival times, economy fees, cooldowns, failure chances, and custom success/fail reactions. |
| **`spawning`** | Any spawn JSON `condition` | Restrict wild spawns by CobbleUtils `Condition`, nearby player radius, real-world event dates, weekends, or in-game Minecraft months. |
| **`spawn_rules`** | `data/<ns>/spawn_rules/*.json` | Gate or dynamically multiply spawn weights (`weightMultiplier`) using CobbleUtils `Condition`s and calendars. |
| **`drops`** | `species/*.json` & `species_additions/*.json` | Conditional drops that check CobbleUtils `Condition`s, charge/reward currency, apply cooldowns, drop items, or run commands. |
| **`interactions`** | `data/<ns>/pokemon_interactions/*.json` | Right-click Pokémon to run rule-gated commands, send messages, or modify traits (shiny, scale, friendship, levels, aspects). |
| **`baits`** | `data/<ns>/spawn_bait_effects/*.json` | Custom fishing & PokéSnack baits granting Hidden Abilities, scale multipliers, bonus levels, shiny chances, or custom aspects. |
| **`requirements`** | Evolution & Interaction `requirements` | Gate evolutions/interactions by CobbleUtils `Condition`, permission, real-world dates/weekends, or in-game Minecraft months. |
| **`dialogues`** | `data/<ns>/dialogues/*.json` | Native dialogue predicates (`Condition` + calendars) and rule-powered dialogue actions—no hand-written MoLang required. |
| **`molang`** | Player MoLang (`q.player.*`) | Check permissions, conditions, balances, add/remove money, send messages, run commands, or query Minecraft month/day in scripts. |
| **`berries`** | Berry `growthFactors` | Boost berry yields by in-game time of day, real-world months, or configurable in-game Minecraft calendar months. |

---

## Requirements & Installation

| Dependency | Version | Notes |
| :--- | :--- | :--- |
| **Minecraft** | `1.21.1` | Fabric or NeoForge |
| **Cobblemon** | `1.8.4+` | Required |
| **CobbleUtils** | Latest `1.21.1` | Required (conditions, permissions, economy, formatting) |
| **CobblemonPatches** | `1.2.9+` | Optional *(recommended for full server-side TM unlock enforcement)* |

1. Place **UltraDatapacksPlus**, **Cobblemon**, and **CobbleUtils** into your server's `mods/` folder.
2. Start the server—configuration files and the full `WIKI.md` guide are generated automatically inside `config/cobbleutils/ultradatapacksplus/`.
3. Use `/udp status`, `/udp reload`, `/udp toggle <module>`, or `/udp example` (exports a complete ready-to-test example datapack into your world's `datapacks/` folder) with permission `ultradatapacksplus.admin` / OP level 2.

---

## Documentation & Links

- **Complete Usage Guide & JSON Examples:** [**WIKI.md**](common/src/main/resources/WIKI.md)
- **Version History:** [**CHANGELOG.md**](CHANGELOG.md)

---

## Building from Source

Requires **JDK 21**:

```bash
./gradlew build
```

Compiled jars are output under `fabric/build/libs/` and `neoforge/build/libs/`.

---

## License

Licensed under **CC-BY-NC-4.0**. Created by **zonary123**.
