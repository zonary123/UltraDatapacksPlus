# UltraDatapacksPlus

Server-side Cobblemon `1.8.4` (`1.21.1` Fabric & NeoForge) datapack expansion mod powered by **CobbleUtils** conditions, permissions, economy, and actions. Designed to work **100% server-side** with unmodified vanilla Cobblemon clients.

## Included Modules (Configurable in `config/cobbleutils/ultradatapacksplus/config.json`)

1. **TM Obtain Methods (`tm`)** — `ultradatapacksplus:condition`, `ultradatapacksplus:conditions`, `ultradatapacksplus:permission` *(with legacy `cobbleutils:*` aliases)*.
   - Place overrides of built-in Cobblemon TMs under `data/cobblemon/tms/<move>.json`.
   - Install **CobblemonPatches 1.2.9+** alongside for full server-side TM unlock enforcement on Cobblemon 1.8.x.
2. **Extended Fossils (`fossils`)** — `data/<namespace>/fossil_extensions/<fossil>.json`:
   - Weighted result pools (`results`), CobbleUtils `conditions`, `economyCost`, `reviveTimeTicks`, `failChance`, `failCommands`, and post-revival `commands`.
3. **Spawning Appendage (`spawning`)** — Add directly to any Cobblemon spawn JSON condition:
   - `ultraConditions`, `ultraPlayerRadius`, `ultraRealDateStart`, `ultraRealDateEnd`, `ultraDaysOfWeek`.
4. **Pokemon Interactions (`interactions`)** — New `InteractionEffect` variants:
   - `ultradatapacksplus:command` (with conditions, economy cost, cooldowns)
   - `ultradatapacksplus:message`
   - `ultradatapacksplus:pokemon_modify` (shiny, scale, friendship, levels, forced aspects)
5. **Custom Fishing / PokeSnack Baits (`baits`)** — New `SpawnBait.Effects` types:
   - `ultradatapacksplus:force_hidden_ability`, `ultradatapacksplus:scale_modifier`, `ultradatapacksplus:bonus_levels`, `ultradatapacksplus:shiny_chance`, `ultradatapacksplus:add_aspect`.
6. **Evolution & Interaction Requirements (`requirements`)**:
   - `ultradatapacksplus:condition` and `ultradatapacksplus:permission` (safe client wire fallback included).
7. **Player MoLang Functions (`molang`)** — Usable in NPCs, dialogues, scripts, and interactions:
   - `q.player.has_permission(node, level?)`
   - `q.player.run_console_command(cmd)`
   - `q.player.send_message(msg)`
   - `q.player.has_money(amount, currency?, economyId?)`
   - `q.player.add_money(amount, currency?, economyId?)`
   - `q.player.remove_money(amount, currency?, economyId?)`
   - `q.player.check_condition(conditionJson)`
8. **Berry Growth Factors (`berries`)**:
   - `ultradatapacksplus:time_of_day` and `ultradatapacksplus:real_season`.

## Commands
- `/ultradatapacksplus reload` (`/udp reload`) — Reloads config, lang, and module state.
- `/ultradatapacksplus status` (`/udp status`) — Lists active and disabled modules.
