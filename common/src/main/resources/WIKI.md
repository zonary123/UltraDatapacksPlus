# UltraDatapacksPlus — Wiki & Datapack Reference

**UltraDatapacksPlus** is a 100% server-side Cobblemon datapack expansion mod for **Minecraft 1.21.1** (Fabric & NeoForge) and **Cobblemon 1.8.4**, powered by **CobbleUtils**. Unmodified Cobblemon clients can join and play without installing this mod.

> **Note:** This `WIKI.md` file is automatically generated in `config/cobbleutils/ultradatapacksplus/WIKI.md` on server startup and whenever `/ultradatapacksplus reload` is executed.

---

## Requirements

- **Minecraft:** `1.21.1` (Fabric or NeoForge)
- **Cobblemon:** `1.8.4+`
- **CobbleUtils:** Required (provides permissions, economy, conditions, and file utilities)
- **CobblemonPatches 1.2.9+** *(optional, recommended)*: Required for full server-side TM unlock enforcement on Cobblemon 1.8.x.

---

## Configuration & Localization

All mod files are generated inside:
```text
config/cobbleutils/ultradatapacksplus/
├── config.json
├── WIKI.md
└── lang/
    └── en.json
```

### `config.json`
Toggle individual modules, customize command aliases, select language, or enable debug logging:

```json
{
  "debug": false,
  "lang": "en",
  "commands": [
    "ultradatapacksplus",
    "udp"
  ],
  "modules": {
    "tmObtainMethods": true,
    "fossils": true,
    "spawning": true,
    "interactions": true,
    "baits": true,
    "requirements": true,
    "molang": true,
    "berries": true
  }
}
```

### Localization (`lang/<lang>.json`)
All player-facing and admin-facing messages (prefix, reload/status output, fossil denial/failure/funds messages, interaction cooldown/denial messages) can be customized in `lang/en.json` or any language file matching `"lang"` in `config.json`.

---

## Admin Commands & Permissions

- **Permission node:** `ultradatapacksplus.admin` (fallback: OP level `2`)
- **Aliases:** `/ultradatapacksplus`, `/udp` (configurable in `config.json`)

| Command | Description |
| :--- | :--- |
| `/udp reload` | Reloads `config.json`, language files, active modules, and refreshes `WIKI.md`. |
| `/udp status` | Displays the count and enabled/disabled status of all 8 datapack modules. |

---

## Modules

### 1. TM Obtain Methods (`tm`)
Place overrides of Cobblemon TMs in `data/cobblemon/tms/<move>.json`.

Supported variants:
- `ultradatapacksplus:condition` (aliases: `ultradatapacksplus:conditions`, `cobbleutils:condition`, `cobbleutils:conditions`)
- `ultradatapacksplus:permission` (alias: `cobbleutils:permission`)

#### Example: Condition-Gated TM
```json
{
  "moveName": "seedbomb",
  "type": "grass",
  "recipe": [
    { "item": "minecraft:iron_ingot", "count": 5 }
  ],
  "obtainMethods": [
    {
      "variant": "ultradatapacksplus:condition",
      "passive": false,
      "conditions": [
        { "type": "PERMISSION", "permission": "server.tm.seedbomb" }
      ]
    }
  ]
}
```

#### Example: Permission-Gated TM
```json
{
  "variant": "ultradatapacksplus:permission",
  "passive": false,
  "permission": "server.tm.earthquake",
  "level": 2
}
```

---

### 2. Extended Fossils (`fossils`)
Extend any Cobblemon fossil without breaking client sync by adding JSON files in:
`data/<namespace>/fossil_extensions/<name>.json`

#### Fields
| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `fossil` | String | *(required)* | Target Cobblemon fossil ID (e.g. `"cobblemon:helix"`). |
| `conditions` | Object / Array | `null` | CobbleUtils conditions required to revive/extract the fossil. |
| `denyMessage` | String | Lang default | Custom message shown when conditions fail. |
| `results` | Array | `[]` | Weighted pool of `{ "properties": "...", "weight": 1.0 }` overriding the default Pokémon. |
| `reviveTimeTicks` | Integer | `-1` | Custom revival duration in ticks (`20` ticks = 1s). `<= 0` keeps Cobblemon's default. |
| `failChance` | Double | `0.0` | Chance (`0.0`–`1.0`) for revival to fail. |
| `failMessage` | String | Lang default | Custom message shown when revival fails. |
| `failCommands` | Array\<String\> | `[]` | Console commands executed when revival fails. |
| `commands` | Array\<String\> | `[]` | Console commands executed on success. |
| `economyCost` | Double | `0.0` | Cost charged upon extracting the revived Pokémon. |
| `economyId` | String | `"impactor"` | CobbleUtils economy provider ID. |
| `currency` | String | `"dollars"` | Currency name. |

**Placeholders in `commands` / `failCommands`:** `%player%`, `%fossil%`, `%pokemon%`.

#### Example
```json
{
  "fossil": "cobblemon:helix",
  "reviveTimeTicks": 1200,
  "economyCost": 500.0,
  "economyId": "impactor",
  "currency": "dollars",
  "failChance": 0.1,
  "failMessage": "&cThe Helix fossil cracked during revival!",
  "conditions": [
    { "type": "PERMISSION", "permission": "server.fossil.helix" }
  ],
  "results": [
    { "properties": "omanyte lvl=15", "weight": 85.0 },
    { "properties": "omanyte shiny=yes lvl=20", "weight": 15.0 }
  ],
  "commands": [
    "say %player% revived %pokemon% from %fossil%!"
  ],
  "failCommands": [
    "give %player% minecraft:bone_meal 2"
  ]
}
```

---

### 3. Spawning Appendage (`spawning`)
Add any of these fields directly inside a Cobblemon spawn JSON's `condition` object:

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `ultraConditions` | Object / Array | `null` | CobbleUtils conditions checked against the spawning player (or nearest player within radius). |
| `ultraPlayerRadius` | Double | `64.0` | Search radius (in blocks) for finding the nearest player when the spawn cause is not a player. |
| `ultraRealDateStart` | String | `null` | Inclusive real-world start date (`YYYY-MM-DD`). |
| `ultraRealDateEnd` | String | `null` | Inclusive real-world end date (`YYYY-MM-DD`). |
| `ultraDaysOfWeek` | Array\<String\> | `null` | Allowed real-world days (e.g. `["FRIDAY", "SATURDAY", "SUNDAY"]`). |

#### Example
```json
"condition": {
  "ultraRealDateStart": "2026-10-20",
  "ultraRealDateEnd": "2026-11-05",
  "ultraDaysOfWeek": ["FRIDAY", "SATURDAY", "SUNDAY"],
  "ultraPlayerRadius": 48.0,
  "ultraConditions": [
    { "type": "PERMISSION", "permission": "server.spawns.halloween" }
  ]
}
```

---

### 4. Pokémon Interactions (`interactions`)
Use these custom `InteractionEffect` variants inside `data/<namespace>/pokemon_interactions/*.json`:

#### `ultradatapacksplus:command`
Runs console commands with optional conditions, economy cost, and per-player cooldown.
- **Placeholders:** `%player%`, `%pokemon%` (display name), `%species%` (lowercase species name), `%uuid%` (Pokémon UUID).

```json
{
  "variant": "ultradatapacksplus:command",
  "cooldownSeconds": 60,
  "cooldownKey": "pet_reward",
  "economyCost": 100.0,
  "economyId": "impactor",
  "currency": "dollars",
  "denyMessage": "&cYou need the VIP rank to claim this!",
  "conditions": [
    { "type": "PERMISSION", "permission": "server.interact.reward" }
  ],
  "commands": [
    "give %player% minecraft:diamond 1"
  ]
}
```

#### `ultradatapacksplus:message`
Sends a formatted chat message to the interacting player.
- **Placeholders:** `%player%`, `%pokemon%`.

```json
{
  "variant": "ultradatapacksplus:message",
  "message": "&a%pokemon% looks happy to see you, %player%!"
}
```

#### `ultradatapacksplus:pokemon_modify`
Modifies the interacted Pokémon's traits directly.

```json
{
  "variant": "ultradatapacksplus:pokemon_modify",
  "setShiny": true,
  "scaleModifier": 1.25,
  "addFriendship": 10,
  "addLevels": 1,
  "addAspects": ["event-aura"]
}
```

---

### 5. Custom Bait Effects (`baits`)
Use these custom `SpawnBait.Effects` types in `data/<namespace>/spawn_bait_effects/*.json`:

| Effect Type | Fields Used | Behavior |
| :--- | :--- | :--- |
| `ultradatapacksplus:force_hidden_ability` | `chance` | Switches the spawned Pokémon to its Hidden Ability if available. |
| `ultradatapacksplus:scale_modifier` | `chance`, `value` | Multiplies the Pokémon's current scale by `value`. |
| `ultradatapacksplus:bonus_levels` | `chance`, `value` | Adds `value` (rounded, clamped 1–100) to the Pokémon's level. |
| `ultradatapacksplus:shiny_chance` | `chance` | Forces the spawned Pokémon to be shiny. |
| `ultradatapacksplus:add_aspect` | `chance`, `subcategory` | Adds the path of `subcategory` (e.g. `"ultradatapacksplus:radiant"` → `"radiant"`) to forced aspects. |

*(Note: A `chance` of `0.0` or less always triggers; values between `0.0` and `1.0` represent probability.)*

#### Example
```json
{
  "item": "minecraft:golden_carrot",
  "effects": [
    {
      "type": "ultradatapacksplus:shiny_chance",
      "chance": 0.05
    },
    {
      "type": "ultradatapacksplus:bonus_levels",
      "chance": 0.5,
      "value": 5
    },
    {
      "type": "ultradatapacksplus:add_aspect",
      "chance": 1.0,
      "subcategory": "ultradatapacksplus:golden"
    }
  ]
}
```

---

### 6. Evolution & Interaction Requirements (`requirements`)
Use these custom `Requirement` variants in Cobblemon evolution or interaction JSONs (safe for unmodified clients):

#### `ultradatapacksplus:condition`
```json
{
  "variant": "ultradatapacksplus:condition",
  "conditions": [
    { "type": "PERMISSION", "permission": "server.evo.special" }
  ]
}
```

#### `ultradatapacksplus:permission`
```json
{
  "variant": "ultradatapacksplus:permission",
  "permission": "server.evo.vip",
  "level": 2
}
```

---

### 7. Player MoLang Functions (`molang`)
Available anywhere Cobblemon evaluates player MoLang (NPCs, dialogues, scripts, interactions). Boolean functions return `1` (true) or `0` (false).

| Function | Description |
| :--- | :--- |
| `q.player.has_permission(node, level?)` | Checks permission `node` (default OP fallback `level`: `2`). |
| `q.player.has_money(amount, currency?, economyId?)` | Checks if player has at least `amount` (defaults: `'dollars'`, `'impactor'`). |
| `q.player.remove_money(amount, currency?, economyId?)` | Charges `amount` from the player; returns `1` on success, `0` otherwise. |
| `q.player.add_money(amount, currency?, economyId?)` | Deposits `amount` to the player; returns `1` on success, `0` otherwise. |
| `q.player.run_console_command(cmd)` | Runs a console command (supports `%player%`). |
| `q.player.send_message(msg)` | Sends a formatted message to the player. |
| `q.player.check_condition(conditionJson)` | Parses and evaluates a CobbleUtils condition JSON string against the player. |

#### Example
```molang
q.player.has_permission('vip.rank') && q.player.remove_money(500, 'dollars', 'impactor') ? {
  q.player.run_console_command('give %player% minecraft:emerald 1');
  q.player.send_message('&aReward claimed!');
} : {
  q.player.send_message('&cYou need VIP rank and $500!');
};
```

---

### 8. Berry Growth Factors (`berries`)
Add custom `GrowthFactor` entries to Cobblemon berry datapacks:

#### `ultradatapacksplus:time_of_day`
Grants bonus yield when the tree grows during a Minecraft tick window (`0`–`24000`). Supports overnight wrap-around (e.g. `minTime: 13000`, `maxTime: 23000` or `minTime: 18000`, `maxTime: 6000`).

```json
{
  "variant": "ultradatapacksplus:time_of_day",
  "minTime": 13000,
  "maxTime": 23000,
  "minBonus": 1,
  "maxBonus": 3
}
```

#### `ultradatapacksplus:real_season`
Grants bonus yield during configured real-world calendar months (`1` = January … `12` = December).

```json
{
  "variant": "ultradatapacksplus:real_season",
  "months": [10, 11, 12],
  "minBonus": 1,
  "maxBonus": 2
}
```
