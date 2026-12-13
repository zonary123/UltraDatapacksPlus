# Changelog

All notable changes to **UltraDatapacksPlus** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-13

### Added
- **100% Server-Side Cobblemon Datapack Expansion**: Works on Minecraft `1.21.1` (Fabric & NeoForge) and Cobblemon `1.8.4+` with unmodified Cobblemon clients—no client mod installation required.
- **Full CobbleUtils Integration (37 Conditions & Native Rewards)**: Use all 37 CobbleUtils conditions (permissions, items, party Pokémon, biomes, zones, weather, time, `AND`/`OR`/`NOT` logic), server currencies, human-readable cooldowns (`30s`, `5m`, `1h`), sounds, particles, and full CobbleUtils reward loot tables & animations directly inside Cobblemon datapacks.
- **Fair Composable Rules & Global Defaults**: Stack conditions, economy costs, cooldowns, failure chances, and success rewards in any order. Players are never charged currency or put on cooldown when a condition fails or when a roll fails (unless explicitly enabled per rule). Omitted reaction hooks log a helpful console warning and fall back to customizable defaults in `defaults.json`.
- **In-Game Minecraft Calendar**: Configure how many Minecraft days make a virtual month and how many months make a year (e.g. 12 months or 4 seasons) to drive seasonal spawns, berry yields, evolutions, dialogues, and scripts.
- **11 Native Cobblemon Modules**:
  - **TMs**: Lock TM unlocks behind permissions or CobbleUtils conditions.
  - **Extended Fossils**: Weighted Pokémon revival pools, custom revival times, custom-item support (`CustomModelData` & NBT), and composable rules.
  - **Spawning & Spawn Rules**: Gate or multiply wild spawn weights using player conditions, nearby-player radius, real-world dates/weekends, and Minecraft calendar months.
  - **Conditional Drops**: Add condition-gated, rule-powered drops and rewards directly to Pokémon drop tables.
  - **Pokémon Interactions**: Run rule-gated commands, send messages, or modify Pokémon traits (shiny, size, friendship, levels, aspects) on interaction.
  - **Custom Fishing & PokéSnack Baits**: Five new bait effects—Hidden Ability, scale multiplier, bonus levels, shiny chance, and custom aspects.
  - **Evolution & Interaction Requirements**: Gate evolutions and interactions by permissions, CobbleUtils conditions, real-world dates/weekends, or Minecraft calendar months.
  - **Native Dialogues**: Use CobbleUtils conditions, calendars, and rule-powered actions directly inside Cobblemon dialogues without writing MoLang by hand.
  - **Player MoLang Functions**: Nine new server-side player functions for permissions, conditions, economy, messages, commands, and Minecraft calendar queries.
  - **Berry Growth Factors**: Boost berry yields by time of day, real-world calendar months, or in-game Minecraft calendar months.
- **Live Admin Tools, Example Datapack & Auto-Generated Wiki**: Toggle any module live with `/udp toggle <module>`, export a complete ready-to-test example datapack into your world with `/udp example`, view active/disabled module summaries on startup and reload, customize messages in `lang/en.json`, and read the auto-extracted `WIKI.md` inside the mod folder.

[1.0.0]: https://github.com/zonary123/UltraDatapacksPlus/releases/tag/v1.0.0
