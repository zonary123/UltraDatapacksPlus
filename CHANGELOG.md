# Changelog

All notable changes to **UltraDatapacksPlus** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-11-30

### Added
- **Initial Release**: 100% server-side Cobblemon datapack expansion for Minecraft 1.21.1 (Fabric & NeoForge) and Cobblemon 1.8.4+, powered by CobbleUtils—no client-side mod installation required.
- **Composable Datapack Rules (`rules` list) & CobbleUtils-Powered Action Hooks (`defaults.json`)**: Attach any combination of modular rules (`condition`, `economy` via `EconomyUse` with optional `chargeOnFail`, `cooldown` via `DurationValue` with optional `applyOnFail`, `fail_chance`, `on_success`) with fair transactional evaluation—failed rolls do not charge currency or trigger cooldowns unless explicitly enabled—and rich outcome reactions (`messages`, `commands`, CobbleUtils `Sound`, `Particle`, `AdvancedItemChance` loot tables/animations, economy rewards, and probabilities). Omitted hooks log a helpful console warning and automatically fall back to `config/cobbleutils/ultradatapacksplus/defaults.json`.
- **In-Game Minecraft Calendar**: Configurable virtual calendar in `config.json` (`daysPerMonth`, `monthsPerYear`) available across spawns, spawn rules, evolution/interaction requirements, dialogues, berry growth, and MoLang.
- **TM Obtain Methods (`tm`)**: Gate Cobblemon TM unlocks behind permissions or CobbleUtils conditions (including backwards-compatible `cobbleutils:*` aliases).
- **Extended Fossils (`fossils`)**: Customize fossil revivals with weighted Pokémon pools, custom revival times, and composable `rules`.
- **Spawning Appendage (`spawning`)**: Add CobbleUtils conditions, player search radius, real-world dates/days, and in-game Minecraft months directly to any Cobblemon spawn JSON.
- **Spawn Rule Components (`spawn_rules`)**: Gate or dynamically multiply spawn weights inside Cobblemon's native `spawn_rules/*.json` using CobbleUtils conditions and real/Minecraft calendars.
- **Conditional Drops (`drops`)**: Add rule-powered conditional drops directly inside Cobblemon `species/*.json` and `species_additions/*.json` drop tables.
- **Pokémon Interactions (`interactions`)**: Trigger rule-powered commands, send formatted messages, or modify Pokémon traits (shiny, scale, friendship, levels, aspects) inside `pokemon_interactions/*.json`.
- **Custom Fishing & PokéSnack Baits (`baits`)**: Added five custom bait effects—forced Hidden Ability, scale multiplier, bonus levels, shiny chance, and custom aspects.
- **Evolution & Interaction Requirements (`requirements`)**: Lock evolutions and interactions behind CobbleUtils conditions, permissions, real-world dates/days, or in-game Minecraft months with safe vanilla client sync.
- **Native Dialogues (`dialogues`)**: Add CobbleUtils condition/calendar predicates and rule-powered actions directly inside Cobblemon `dialogues/*.json` without hand-written MoLang.
- **Player MoLang Functions (`molang`)**: Added nine server-side `q.player.*` functions for permissions, conditions, economy, messages, commands, and Minecraft calendar queries.
- **Berry Growth Factors (`berries`)**: Boost berry yields by in-game time of day, real-world calendar months, or configurable in-game Minecraft calendar months.
- **Live Module Control, Example Datapack Exporter & Auto-Generated Wiki**: Toggle any of the 11 modules live via `/udp toggle <module>`, export a complete ready-to-test example datapack directly into your world with `/udp example` (`/udp importexample`), view active/disabled console summaries on startup and reload, customize messages in `lang/en.json`, and reference the auto-extracted `WIKI.md` guide.
- **Performance & Fault Tolerance**: Optimized high-frequency spawning, berry, and MoLang paths with caching and added defensive error handling across all modules.
