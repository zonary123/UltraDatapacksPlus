# Changelog

All notable changes to **UltraDatapacksPlus** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-11-29

### Added
- **Initial Release**: 100% server-side Cobblemon datapack expansion for Minecraft 1.21.1 (Fabric & NeoForge) and Cobblemon 1.8.4, powered by CobbleUtils—no client-side mod installation required.
- **TM Obtain Methods (`tm`)**: Gate TM unlocks behind permissions or CobbleUtils conditions (including backwards-compatible `cobbleutils:*` identifiers).
- **Extended Fossils (`fossils`)**: Customize fossil revivals via datapacks with weighted Pokémon reward pools, custom revival times, economy costs, player conditions, failure chances, and success/failure commands.
- **Spawning Conditions (`spawning`)**: Add CobbleUtils player conditions, search radius, real-world date windows, and day-of-week schedules directly to any Cobblemon spawn entry.
- **Pokémon Interactions (`interactions`)**: Trigger custom server commands (with conditions, economy costs, and cooldowns), send formatted player messages, or modify Pokémon traits (shiny state, size scale, friendship, levels, and aspects) when players interact with Pokémon.
- **Custom Fishing & PokéSnack Baits (`baits`)**: Added five custom bait effects—forced Hidden Ability, scale multiplier, bonus levels, shiny chance, and custom aspects.
- **Evolution & Interaction Requirements (`requirements`)**: Lock Pokémon evolutions and interactions behind permissions or CobbleUtils conditions while remaining safe for vanilla Cobblemon clients.
- **Player MoLang Functions (`molang`)**: Added seven server-side player functions for NPCs, dialogues, and scripts to check permissions, inspect/add/remove currency, evaluate CobbleUtils conditions, send messages, and run console commands.
- **Berry Growth Factors (`berries`)**: Boost berry yields based on in-game time of day or real-world calendar months.
- **Configuration, Localization & Admin Commands**: Per-module toggles in `config/cobbleutils/ultradatapacksplus/config.json`, customizable messages in `lang/en.json`, auto-extracted `WIKI.md` reference guide, and `/ultradatapacksplus reload|status` (`/udp reload|status`) admin commands.
