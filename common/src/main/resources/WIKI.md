# UltraDatapacksPlus — Complete Usage Wiki & JSON Reference

This guide covers every configuration file, command, core mechanic, and native Cobblemon datapack extension provided by **UltraDatapacksPlus** (`Minecraft 1.21.1`, `Cobblemon 1.8.4+`, **100% server-side**).

> **Auto-Generated File:** This `WIKI.md` is extracted automatically to `config/cobbleutils/ultradatapacksplus/WIKI.md` on server startup and whenever `/udp reload` is executed.

---

## Table of Contents

1. [Mod Folder & Configuration](#mod-folder--configuration)
   - [`config.json`](#configjson)
   - [`defaults.json`](#defaultsjson)
   - [`lang/en.json`](#langenjson)
2. [Admin Commands & Live Module Toggling](#admin-commands--live-module-toggling)
3. [Where Files Go in Your Datapack](#where-files-go-in-your-datapack)
4. [Core Mechanics](#core-mechanics)
   - [CobbleUtils `conditions` Format](#cobbleutils-conditions-format)
   - [Composable Rules (`rules`) & Action Hooks](#composable-rules-rules--action-hooks)
   - [In-Game Minecraft Calendar](#in-game-minecraft-calendar)
   - [Placeholders Quick Reference](#placeholders-quick-reference)
5. [Native Module Reference (11 Modules)](#native-module-reference-11-modules)
   - [1. TM Obtain Methods (`tm`)](#1-tm-obtain-methods-tm)
   - [2. Extended Fossils (`fossils`)](#2-extended-fossils-fossils)
   - [3. Spawning Appendage (`spawning`)](#3-spawning-appendage-spawning)
   - [4. Spawn Rule Components (`spawn_rules`)](#4-spawn-rule-components-spawn_rules)
   - [5. Conditional Drops (`drops`)](#5-conditional-drops-drops)
   - [6. Pokémon Interactions (`interactions`)](#6-pokémon-interactions-interactions)
   - [7. Custom Bait Effects (`baits`)](#7-custom-bait-effects-baits)
   - [8. Evolution & Interaction Requirements (`requirements`)](#8-evolution--interaction-requirements-requirements)
   - [9. Native Dialogues (`dialogues`)](#9-native-dialogues-dialogues)
   - [10. Player MoLang Functions (`molang`)](#10-player-molang-functions-molang)
   - [11. Berry Growth Factors (`berries`)](#11-berry-growth-factors-berries)
6. [Troubleshooting & FAQ](#troubleshooting--faq)

---

## Mod Folder & Configuration

Generated automatically inside:

```text
config/cobbleutils/ultradatapacksplus/
├── config.json      # Module toggles, command aliases, Minecraft calendar, language
├── defaults.json    # Fallback ActionHooks (messages + sounds) when datapacks omit hooks
├── WIKI.md          # This guide (refreshed on startup & /udp reload)
└── lang/
    └── en.json      # Admin & command messages
```

### `config.json`

```json
{
  "debug": false,
  "lang": "en",
  "commands": [
    "ultradatapacksplus",
    "udp"
  ],
  "calendar": {
    "daysPerMonth": 30,
    "monthsPerYear": 12
  },
  "modules": {
    "tmObtainMethods": true,
    "fossils": true,
    "spawning": true,
    "spawnRules": true,
    "drops": true,
    "interactions": true,
    "baits": true,
    "requirements": true,
    "dialogues": true,
    "molang": true,
    "berries": true
  }
}
```

### `defaults.json`

Whenever a datapack rule omits its reaction hook (`onDeny`, `onInsufficientFunds`, `onCooldown`, `onFail`, or `onSuccess`), UltraDatapacksPlus logs a clear warning in the server console and automatically executes the matching fallback hook below:

```json
{
  "onDeny": {
    "messages": ["&cYou do not meet the requirements to do this."],
    "commands": [],
    "sound": "minecraft:entity.villager.no",
    "soundVolume": 1.0,
    "soundPitch": 1.0,
    "economyReward": 0.0,
    "economyId": "impactor",
    "currency": "dollars",
    "chance": 1.0
  },
  "onInsufficientFunds": {
    "messages": ["&cYou do not have enough funds (%cost% %currency%)."],
    "commands": [],
    "sound": "minecraft:entity.villager.no",
    "soundVolume": 1.0,
    "soundPitch": 1.0,
    "economyReward": 0.0,
    "economyId": "impactor",
    "currency": "dollars",
    "chance": 1.0
  },
  "onCooldown": {
    "messages": ["&eYou must wait &f%seconds%s &ebefore doing this again."],
    "commands": [],
    "sound": "minecraft:block.note_block.bass",
    "soundVolume": 1.0,
    "soundPitch": 1.0,
    "economyReward": 0.0,
    "economyId": "impactor",
    "currency": "dollars",
    "chance": 1.0
  },
  "onFail": {
    "messages": ["&cThe action failed!"],
    "commands": [],
    "sound": "minecraft:entity.item.break",
    "soundVolume": 1.0,
    "soundPitch": 1.0,
    "economyReward": 0.0,
    "economyId": "impactor",
    "currency": "dollars",
    "chance": 1.0
  },
  "onSuccess": {
    "messages": ["&aAction completed successfully!"],
    "commands": [],
    "sound": "minecraft:entity.experience_orb.pickup",
    "soundVolume": 1.0,
    "soundPitch": 1.0,
    "economyReward": 0.0,
    "economyId": "impactor",
    "currency": "dollars",
    "chance": 1.0
  }
}
```

### `lang/en.json`

```json
{
  "prefix": "&7[&bUltraDatapacks+&7] ",
  "reloadSuccess": "&aUltraDatapacksPlus reloaded successfully! Active modules: &f%modules%",
  "statusHeader": "&bUltraDatapacksPlus Status &7(&f%count% active modules&7):",
  "statusEntry": " &7- &f%module%&7: %state%",
  "stateEnabled": "&aENABLED",
  "stateDisabled": "&cDISABLED",
  "moduleToggled": "&aModule &f%module% &ais now %state%&a.",
  "moduleNotFound": "&cUnknown module '&f%module%&c'. Available: &f%available%",
  "noPermission": "&cYou do not have permission to use this command."
}
```

---

## Admin Commands & Live Module Toggling

- **Permission:** `ultradatapacksplus.admin` *(fallback: OP level `2`)*
- **Aliases:** `/ultradatapacksplus`, `/udp` *(configurable in `config.json`)*

| Command | Description |
| :--- | :--- |
| `/udp reload` | Reloads `config.json`, `defaults.json`, `lang/<lang>.json`, syncs module states, refreshes `WIKI.md`, and logs the module status summary to console. |
| `/udp status` | Lists all 11 modules and their current `ENABLED` / `DISABLED` state. |
| `/udp toggle <module>` | Enables or disables a module live (`tm`, `fossils`, `spawning`, `spawn_rules`, `drops`, `interactions`, `baits`, `requirements`, `dialogues`, `molang`, `berries`), saves `config.json`, and applies immediately without restarting. |
| `/udp example` *(alias: `/udp importexample`)* | Exports a ready-to-test example datapack (`ultradatapacksplus_example`) into your active world's `datapacks/` folder showcasing all 11 modules (run `/reload` afterward). |

### Console Status Summary
Printed automatically on startup and reload:
```text
[Initialization] Module Status (10/11 active) | ACTIVE: [tm, fossils, spawning, spawn_rules, drops, interactions, baits, requirements, dialogues, molang] | DISABLED: [berries]
```

> **Tip:** To reload datapack JSON files themselves, run Minecraft's `/reload` command.

---

## Where Files Go in Your Datapack

All extensions plug directly into Cobblemon's native datapack folders inside `world/datapacks/<your_pack>/`:

```text
<your_pack>/
├── pack.mcmeta
└── data/
    ├── cobblemon/
    │   └── tms/
    │       └── <move>.json                    # 1. TM Obtain Methods
    └── <your_namespace>/
        ├── fossil_extensions/
        │   └── <name>.json                    # 2. Extended Fossils
        ├── spawn_pool_world/
        │   └── <name>.json                    # 3. Spawning Appendage (inside condition)
        ├── spawn_rules/
        │   └── <name>.json                    # 4. Spawn Rule Components (inside components)
        ├── species_additions/
        │   └── <species>.json                 # 5. Conditional Drops & 8. Evolution Requirements
        ├── pokemon_interactions/
        │   └── <name>.json                    # 6. Pokémon Interactions
        ├── spawn_bait_effects/
        │   └── <name>.json                    # 7. Custom Bait Effects
        ├── dialogues/
        │   └── <name>.json                    # 9. Native Dialogues (predicates & actions)
        └── berries/
            └── <berry>.json                   # 11. Berry Growth Factors (inside growthFactors)
```

---

## Core Mechanics

### CobbleUtils `conditions` Format (All 37 Built-In Conditions)

Every field named `conditions` (or `ultraConditions`) accepts either a **single CobbleUtils condition object** or an **array of conditions** (all must pass). You can nest `AND`, `OR`, and `NOT` to build arbitrarily complex boolean rules.

#### 1. Logic Combinators
| `"type"` | Fields | Description |
| :--- | :--- | :--- |
| `AND` | `conditions` (Array\<Condition\>) | Passes only if **all** child conditions pass. |
| `OR` | `conditions` (Array\<Condition\>) | Passes if **at least one** child condition passes. |
| `NOT` | `condition` (Condition) | Inverts the result of a single child condition. |

#### 2. Player, Permissions & Stats
| `"type"` | Fields | Description |
| :--- | :--- | :--- |
| `PERMISSION` | `permission` (String) | Checks a LuckPerms / permission node. |
| `GAME_MODE` | `gameModes` (Array\<String\>) | Matches player game mode (`SURVIVAL`, `CREATIVE`, `ADVENTURE`, `SPECTATOR`). |
| `EXPERIENCE_LEVEL` | `minLevel`, `maxLevel` (Int) | Checks player XP level range. |
| `HEALTH` | `minHealth`, `maxHealth` (Float) | Checks player health range. |
| `HUNGER` | `minHunger`, `maxHunger` (Int) | Checks player hunger range (`0`–`20`). |
| `EFFECT` | `effects` (Array\<String\>), `minAmplifier` (Int) | Requires active status effect(s) (e.g. `"minecraft:luck"`). |
| `IN_WATER` | `requiresInWater` (Boolean) | Checks whether the player is in water. |
| `ON_FIRE` | `requiresOnFire` (Boolean) | Checks whether the player is on fire. |
| `SNEAKING` | `requiresSneaking` (Boolean) | Checks whether the player is sneaking. |
| `STATS` | `typeId`, `statId` (String), `requiredValue` (Int) | Checks a Minecraft player statistic threshold. |
| `SERVER` | `servers` (Array\<String\>) | Restricts to specific server names (multi-server networks). |

#### 3. Inventory & Items
| `"type"` | Fields | Description |
| :--- | :--- | :--- |
| `HAS_ITEM` | `itemIds` (Array\<String\>), `minAmount` (Int) | Requires at least `minAmount` of matching item(s) in inventory. |
| `HOLDING_ITEM` | `itemIds` (Array\<String\>), `mainHand` (Boolean), `offHand` (Boolean) | Requires holding matching item(s) in main hand and/or off hand. |

#### 4. Cobblemon Party & MoLang
| `"type"` | Fields | Description |
| :--- | :--- | :--- |
| `HAS_POKEMON_PARTY` | `filter` (CobbleUtils `PokemonBlackList`) | Checks if the player's party contains a matching Pokémon. |
| `HAS_POKEMON_PARTY_AMOUNT` | `filter` (`PokemonBlackList`), `size` (Int) | Checks if the player has at least `size` matching Pokémon in party. |
| `POKEMON_LEVEL` | `minLevel`, `maxLevel` (Int), `anyInParty` (Boolean) | Checks Pokémon level in party (any or all). |
| `MOLANG` | `expression` (Array\<String\>) | Evaluates custom MoLang expression(s) against the player. |

#### 5. World, Location & Environment
| `"type"` | Fields | Description |
| :--- | :--- | :--- |
| `WORLD` | `worlds` (Array\<String\>) | Matches dimension IDs (e.g. `["minecraft:overworld"]`). |
| `BIOME` | `biomes` (Array\<String\>) | Matches biome IDs (e.g. `["minecraft:plains"]`). |
| `STRUCTURE` | `structures` (Array\<String\>) | Requires the player to be inside matching structure(s). |
| `HEIGHT` | `minHeight`, `maxHeight` (Int) | Checks player Y-coordinate range. |
| `LIGHT_LEVEL` | `minLight`, `maxLight` (Int), `lightType` (String) | Checks block/sky light level (`0`–`15`). |
| `NEAR_BLOCK` | `blockIds` (Array\<String\>), `radius` (Int) | Requires matching block(s) within `radius` blocks of the player. |
| `WEATHER` | `requiresRaining` (Boolean), `requiresThundering` (Boolean) | Checks world weather state. |
| `ZONE` | `zone` (CobbleUtils `ZoneShape`) | Checks if the player is inside a custom cuboid/sphere/cylinder/polygon zone. |

#### 6. Time, Calendar & Probability
| `"type"` | Fields | Description |
| :--- | :--- | :--- |
| `TIME_OF_DAY_MINECRAFT` | `minTime`, `maxTime` (Long) | Checks Minecraft tick time (`0`–`24000`). |
| `REAL_TIME` | `minTime`, `maxTime` (String, `HH:mm`) | Checks real-world clock window. |
| `DATE_RANGE` | `startDate`, `endDate` (String, `YYYY-MM-DD`) | Checks real-world date window. |
| `DAY_OF_WEEK` | `days` (Array\<String\>) | Checks real-world days (`MONDAY` … `SUNDAY`). |
| `DAY_OF_MONTH` | `days` (Array\<Int\>) | Checks real-world day of month (`1`–`31`). |
| `WEEK_OF_YEAR` | `minWeek`, `maxWeek` (Int) | Checks real-world ISO week number (`1`–`53`). |
| `MONTH` | `months` (Array\<Int\>) | Checks real-world month (`1`–`12`). |
| `YEAR` | `years` (Array\<Int\>) | Checks real-world year (e.g. `[2026]`). |
| `RANDOM_CHANCE` | `chance` (Double) | Passes randomly with probability `chance` (`0.0`–`1.0`). |

#### Example: Nested CobbleUtils Conditions (`OR` + `NOT` + `HAS_ITEM` + `WEATHER`)
```json
"conditions": [
  {
    "type": "OR",
    "conditions": [
      { "type": "PERMISSION", "permission": "server.vip" },
      { "type": "HAS_ITEM", "itemIds": ["minecraft:nether_star"], "minAmount": 1 }
    ]
  },
  {
    "type": "WEATHER",
    "requiresRaining": true,
    "requiresThundering": false
  },
  {
    "type": "NOT",
    "condition": { "type": "GAME_MODE", "gameModes": ["SPECTATOR"] }
  }
]
```

---

### Composable Rules (`rules`) & Action Hooks

Modules that execute player actions (**Fossils**, **Drops**, **Interactions**, **Dialogues**) accept a `rules` array (`List<DatapackRule>`). Stack as many rules as you need—every reaction hook is optional (`null` falls back to `defaults.json` with a console warning).

#### Transactional Evaluation Order
Players are **never** charged currency or given a cooldown if a condition fails—and by default (`chargeOnFail: false`, `applyOnFail: false`), they are **not** charged or put on cooldown if `fail_chance` rolls a failure either (opt in with `"chargeOnFail": true` / `"applyOnFail": true` for gambling/money-sink mechanics):

```text
1. All `condition` rules    ──(any fails)──► `onDeny` (or defaults.onDeny) & STOP
2. All `cooldown` checks    ──(on cooldown)► `onCooldown` (or defaults.onCooldown) & STOP
3. All `economy` balances   ──(too poor)───► `onInsufficientFunds` (or defaults) & STOP
4. All `fail_chance` rolls  ──(any fails)──► apply ONLY rules with chargeOnFail/applyOnFail=true, run `onFail` & STOP
5. Charge all `economy`     ──(charged)────► proceed
6. Apply all `cooldown`     ──(timers set)─► proceed
7. All `on_success` hooks   ──(succeeded)──► `onSuccess` (or defaults.onSuccess)
```

#### Rule Types

| `type` | Fields | Reaction Hook | Fallback in `defaults.json` |
| :--- | :--- | :--- | :--- |
| `condition` | `conditions` (CobbleUtils `Condition` or array) | `onDeny` | `defaults.onDeny` |
| `economy` | `cost`, CobbleUtils `economy` (`{ "economyId": "impactor", "currency": "dollars" }`) *(or flat `economyId`/`currency`)*, `chargeOnFail` (`false`) | `onInsufficientFunds` | `defaults.onInsufficientFunds` |
| `cooldown` | CobbleUtils `duration` (`"30s"`, `"5m"`, `"1h"`) *or* `seconds`, `key` *(optional)*, `applyOnFail` (`false`) | `onCooldown` | `defaults.onCooldown` |
| `fail_chance` | `chance` (`0.0`–`1.0`) | `onFail` | `defaults.onFail` |
| `on_success` | — | `onSuccess` | `defaults.onSuccess` |

#### Action Hook Fields (Powered by CobbleUtils)

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `messages` | Array\<String\> | `[]` | Formatted chat messages sent to the player. |
| `commands` | Array\<String\> | `[]` | Console commands by default; prefix `player:` to run as the player, or `console:` explicitly. |
| `sound` | String / CobbleUtils `Sound` | `null` | Plain sound ID (`"minecraft:entity.player.levelup"`) or full CobbleUtils `Sound` object (`sound`, `volume`, `pitch`, `variousPlayers`, `range`). |
| `particle` | String / CobbleUtils `Particle` | `null` | Plain particle ID or full CobbleUtils `Particle` object (`particle`, `numberParticles`, `offsetX/Y/Z`, `speed`, `radius`). |
| `rewards` | CobbleUtils `AdvancedItemChance` | `null` | Full CobbleUtils `AdvancedItemChance` loot table (items, Pokémon rewards, commands, animations, GUI, permission-scaled reward amounts). |
| `economyReward` | Double | `0.0` | Currency deposited to the player when this hook runs. |
| `economy` | CobbleUtils `EconomyUse` | `impactor` / `dollars` | `{ "economyId": "impactor", "currency": "dollars" }`. |
| `chance` | Double | `1.0` | Probability (`0.0`–`1.0`) for this hook to execute (`1.0` = always). |

---

### In-Game Minecraft Calendar

Calculated directly from `world.getTimeOfDay() / 24000` (zero external mods, O(1) bitmask checks):

```text
minecraftDay   = floor(world.getTimeOfDay() / 24000)
minecraftMonth = ((minecraftDay / daysPerMonth) % monthsPerYear) + 1
```

- **Default (`daysPerMonth: 30`, `monthsPerYear: 12`):** Every 30 Minecraft days advances 1 month (`1`–`12`).
- **4-Season setup (`daysPerMonth: 15`, `monthsPerYear: 4`):** `1` = Spring, `2` = Summer, `3` = Autumn, `4` = Winter.

Usable in **Spawning** (`ultraMinecraftMonths`), **Spawn Rules** (`minecraftMonths`), **Requirements** (`ultradatapacksplus:minecraft_month`), **Dialogues** (`minecraftMonths`), **Berries** (`ultradatapacksplus:minecraft_season`), and **MoLang** (`q.player.minecraft_month()`, `q.player.minecraft_day()`).

---

### Placeholders Quick Reference

| Placeholder | Available In | Replaced With |
| :--- | :--- | :--- |
| `%player%` | All hooks, commands, messages, MoLang | Player username |
| `%fossil%` | Extended Fossils (`rules`) | Target fossil ID (e.g. `cobblemon:helix`) |
| `%pokemon%` | Fossils (`on_success`), Drops, Interactions | Pokémon species display name |
| `%species%` | Drops, Interactions (`ultradatapacksplus:command`) | Lowercase species name |
| `%uuid%` | Interactions (`ultradatapacksplus:command`) | Pokémon UUID |
| `%input%` | Dialogues (`ultradatapacksplus:action`) | Player dialogue input text |
| `%cost%` | Any `economy` rule (`onInsufficientFunds`) | Required cost amount |
| `%currency%` | Any `economy` rule (`onInsufficientFunds`) | Currency name |
| `%seconds%` | Any `cooldown` rule (`onCooldown`) | Remaining cooldown in seconds |

---

## Native Module Reference (11 Modules)

### 1. TM Obtain Methods (`tm`)

Place overrides in `data/cobblemon/tms/<move>.json`.
Supported variants: `ultradatapacksplus:condition` *(aliases: `ultradatapacksplus:conditions`, `cobbleutils:condition`, `cobbleutils:conditions`)* and `ultradatapacksplus:permission` *(alias: `cobbleutils:permission`)*.

> **Tip:** Install **CobblemonPatches 1.2.9+** for full server-side TM unlock enforcement on Cobblemon 1.8.x.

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

Permission variant:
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

Extend any Cobblemon fossil without altering client sync packets in `data/<namespace>/fossil_extensions/<name>.json`.

> **Custom Items with CustomModelData & NBT:** Cobblemon 1.8.4 natively parses `data/<namespace>/fossils/*.json` using Minecraft 1.21.1's `ItemPredicate`, so you can require custom items with `minecraft:custom_model_data` and `minecraft:custom_data` right in your native fossil JSON, then pair it with a `fossil_extensions` file:
> ```json
> {
>   "result": "mewtwo lvl=50",
>   "fossils": [
>     {
>       "items": "minecraft:paper",
>       "components": { "minecraft:custom_model_data": 1001 },
>       "predicates": { "minecraft:custom_data": "{custom_fossil:\"mewtwo_dna\"}" }
>     }
>   ]
> }
> ```

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `fossil` | String | *(required)* | Target Cobblemon fossil ID (e.g. `"cobblemon:helix"`). |
| `reviveTimeTicks` | Integer | `-1` | Custom revival duration in ticks (`20` ticks = 1s). `<= 0` keeps default. |
| `results` | Array | `[]` | Weighted pool `{ "properties": "...", "weight": 1.0 }` overriding the default Pokémon. |
| `rules` | Array\<DatapackRule\> | `[]` | Composable `condition`, `economy`, `cooldown`, `fail_chance`, `on_success` rules. |

```json
{
  "fossil": "cobblemon:helix",
  "reviveTimeTicks": 1200,
  "results": [
    { "properties": "omanyte lvl=15", "weight": 85.0 },
    { "properties": "omanyte shiny=yes lvl=20", "weight": 15.0 }
  ],
  "rules": [
    {
      "type": "condition",
      "conditions": [
        { "type": "PERMISSION", "permission": "server.fossil.helix" }
      ],
      "onDeny": {
        "messages": ["&cYou need the Helix research permit to revive this fossil."]
      }
    },
    {
      "type": "economy",
      "cost": 500.0,
      "economyId": "impactor",
      "currency": "dollars"
    },
    {
      "type": "fail_chance",
      "chance": 0.1,
      "onFail": {
        "messages": ["&cThe Helix fossil cracked during revival!"],
        "commands": ["give %player% minecraft:bone_meal 2"],
        "sound": "minecraft:entity.item.break"
      }
    },
    {
      "type": "on_success",
      "onSuccess": {
        "messages": ["&aYou revived &f%pokemon%&a!"],
        "commands": ["say %player% revived %pokemon% from %fossil%!"],
        "sound": "minecraft:entity.player.levelup"
      }
    }
  ]
}
```

---

### 3. Spawning Appendage (`spawning`)

Add directly inside **any** Cobblemon spawn JSON's `condition` object:

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `ultraConditions` | Object / Array | `null` | CobbleUtils conditions evaluated against the spawning or nearest player. |
| `ultraPlayerRadius` | Double | `64.0` | Search radius (blocks) to locate the nearest player. |
| `ultraRealDateStart` | String | `null` | Inclusive real-world start date (`YYYY-MM-DD`). |
| `ultraRealDateEnd` | String | `null` | Inclusive real-world end date (`YYYY-MM-DD`). |
| `ultraDaysOfWeek` | Array\<String\> | `null` | Allowed real-world days (`MONDAY` … `SUNDAY`). |
| `ultraMinecraftMonths` | Array\<Integer\> | `null` | Allowed 1-indexed in-game Minecraft months. |

```json
"condition": {
  "biomes": ["#cobblemon:is_spooky"],
  "ultraRealDateStart": "2026-10-20",
  "ultraRealDateEnd": "2026-11-05",
  "ultraDaysOfWeek": ["FRIDAY", "SATURDAY", "SUNDAY"],
  "ultraMinecraftMonths": [10, 11],
  "ultraPlayerRadius": 48.0,
  "ultraConditions": [
    { "type": "PERMISSION", "permission": "server.spawns.halloween" }
  ]
}
```

---

### 4. Spawn Rule Components (`spawn_rules`)

Use `"type": "ultradatapacksplus:condition"` inside Cobblemon's native `data/<namespace>/spawn_rules/*.json` → `components[]`.

- If `weightMultiplier` is **omitted**, the component acts as a strict allow/deny spawn gate.
- If `weightMultiplier` is **set** (e.g. `2.5`), matching spawns get their weight multiplied instead of being blocked.

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `conditions` | Object / Array | `null` | CobbleUtils conditions checked against the spawning/nearest player. |
| `playerRadius` | Double | `64.0` | Nearest-player search radius (blocks). |
| `realDateStart` / `realDateEnd` | String | `null` | Inclusive real-world date range (`YYYY-MM-DD`). |
| `daysOfWeek` | Array\<String\> | `null` | Allowed real-world days (`MONDAY` … `SUNDAY`). |
| `minecraftMonths` | Array\<Integer\> | `null` | Allowed 1-indexed in-game Minecraft months. |
| `weightMultiplier` | Float | `null` | Optional spawn weight multiplier when conditions pass. |

```json
{
  "enabled": true,
  "neededInstalledMods": [],
  "neededUninstalledMods": [],
  "selector": {
    "buckets": ["ultra-rare"]
  },
  "components": [
    {
      "type": "ultradatapacksplus:condition",
      "daysOfWeek": ["SATURDAY", "SUNDAY"],
      "weightMultiplier": 2.0,
      "conditions": [
        { "type": "PERMISSION", "permission": "server.vip" }
      ]
    }
  ]
}
```

---

### 5. Conditional Drops (`drops`)

Use `"type": "ultradatapacksplus:action"` directly inside Cobblemon's native `species/*.json` or `species_additions/*.json` → `drops.entries[]`.

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `percentage` | Float | `100.0` | Drop roll percentage (`0.0`–`100.0`). |
| `quantity` | Integer | `1` | Quantity of `item` dropped if specified. |
| `maxSelectableTimes` | Integer | `1` | Max times Cobblemon can select this entry in one roll. |
| `item` | String | `null` | Optional Minecraft/mod item ID dropped at the Pokémon's position when rules pass. |
| `rules` | Array\<DatapackRule\> | `[]` | Composable rules (`condition`, `economy`, `cooldown`, `fail_chance`, `on_success`). |

```json
{
  "target": "cobblemon:mewtwo",
  "drops": {
    "amount": 1,
    "entries": [
      {
        "type": "ultradatapacksplus:action",
        "percentage": 100.0,
        "item": "minecraft:nether_star",
        "quantity": 1,
        "rules": [
          {
            "type": "condition",
            "conditions": [
              { "type": "PERMISSION", "permission": "server.boss.drops" }
            ]
          },
          {
            "type": "on_success",
            "onSuccess": {
              "messages": ["&aYou claimed a bonus boss drop from &f%pokemon%&a!"],
              "economyReward": 500.0,
              "sound": "minecraft:entity.player.levelup"
            }
          }
        ]
      }
    ]
  }
}
```

---

### 6. Pokémon Interactions (`interactions`)

Use inside `data/<namespace>/pokemon_interactions/*.json` → `effects[]`:

#### `ultradatapacksplus:command`
Runs `commands` backed by composable `rules` (`%player%`, `%pokemon%`, `%species%`, `%uuid%`, `%seconds%`, `%cost%`, `%currency%`).
```json
{
  "variant": "ultradatapacksplus:command",
  "commands": ["give %player% minecraft:diamond 1"],
  "rules": [
    {
      "type": "condition",
      "conditions": [
        { "type": "PERMISSION", "permission": "server.interact.reward" }
      ],
      "onDeny": {
        "messages": ["&cYou need the VIP rank to claim this!"]
      }
    },
    {
      "type": "cooldown",
      "seconds": 60,
      "key": "pet_reward"
    },
    {
      "type": "economy",
      "cost": 100.0,
      "economyId": "impactor",
      "currency": "dollars"
    },
    {
      "type": "on_success",
      "onSuccess": {
        "messages": ["&aYou claimed a reward from &f%pokemon%&a!"],
        "sound": "minecraft:entity.experience_orb.pickup"
      }
    }
  ]
}
```

#### `ultradatapacksplus:message`
```json
{
  "variant": "ultradatapacksplus:message",
  "message": "&a%pokemon% looks happy to see you, %player%!"
}
```

#### `ultradatapacksplus:pokemon_modify`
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

### 7. Custom Bait Effects (`baits`)

Use inside `data/<namespace>/spawn_bait_effects/*.json` → `effects[]`:

| Effect Type | Fields Used | Behavior |
| :--- | :--- | :--- |
| `ultradatapacksplus:force_hidden_ability` | `chance` | Switches the spawned Pokémon to its Hidden Ability if available. |
| `ultradatapacksplus:scale_modifier` | `chance`, `value` | Multiplies scale by `value` (clamped `0.1`–`10.0`). |
| `ultradatapacksplus:bonus_levels` | `chance`, `value` | Adds `value` (rounded, clamped `1`–`100`) to level. |
| `ultradatapacksplus:shiny_chance` | `chance` | Forces the spawned Pokémon shiny. |
| `ultradatapacksplus:add_aspect` | `chance`, `subcategory` | Adds the path of `subcategory` (e.g. `"ultradatapacksplus:radiant"` → `"radiant"`) to forced aspects. |

```json
{
  "item": "minecraft:golden_carrot",
  "effects": [
    { "type": "ultradatapacksplus:shiny_chance", "chance": 0.05 },
    { "type": "ultradatapacksplus:bonus_levels", "chance": 0.5, "value": 5 },
    { "type": "ultradatapacksplus:add_aspect", "chance": 1.0, "subcategory": "ultradatapacksplus:golden" }
  ]
}
```

---

### 8. Evolution & Interaction Requirements (`requirements`)

Use inside any Cobblemon evolution or interaction `requirements[]` array (safe vanilla wire fallback included):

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

#### `ultradatapacksplus:minecraft_month`
Optional per-requirement `daysPerMonth` and `monthsPerYear` overrides supported:
```json
{
  "variant": "ultradatapacksplus:minecraft_month",
  "months": [12, 1, 2]
}
```

#### `ultradatapacksplus:real_date`
```json
{
  "variant": "ultradatapacksplus:real_date",
  "startDate": "2026-10-20",
  "endDate": "2026-11-05",
  "daysOfWeek": ["FRIDAY", "SATURDAY", "SUNDAY"]
}
```

---

### 9. Native Dialogues (`dialogues`)

Use directly inside Cobblemon's native `data/<namespace>/dialogues/*.json` without writing MoLang by hand:

#### Dialogue Predicate (`ultradatapacksplus:condition`)
Supports `conditions` (CobbleUtils), `realDateStart`, `realDateEnd`, `daysOfWeek`, and `minecraftMonths`:
```json
{
  "type": "ultradatapacksplus:condition",
  "minecraftMonths": [12],
  "conditions": [
    { "type": "PERMISSION", "permission": "server.quest.winter" }
  ]
}
```

#### Dialogue Action (`ultradatapacksplus:action`)
Supports composable `rules` (`%player%`, `%input%`, `%cost%`, `%currency%`, `%seconds%`):
```json
{
  "type": "ultradatapacksplus:action",
  "id": "winter_shop_trade",
  "rules": [
    {
      "type": "economy",
      "cost": 250.0,
      "economyId": "impactor",
      "currency": "dollars"
    },
    {
      "type": "cooldown",
      "seconds": 86400,
      "key": "winter_daily"
    },
    {
      "type": "on_success",
      "onSuccess": {
        "messages": ["&aEnjoy your daily winter crate!"],
        "commands": ["give %player% minecraft:emerald 5"],
        "sound": "minecraft:entity.player.levelup"
      }
    }
  ]
}
```

---

### 10. Player MoLang Functions (`molang`)

Available anywhere Cobblemon evaluates player MoLang (NPCs, dialogues, scripts, interactions). Boolean functions return `1` (true) or `0` (false).

| Function | Description |
| :--- | :--- |
| `q.player.has_permission(node, level?)` | Checks permission `node` (default OP fallback `level`: `2`). |
| `q.player.has_money(amount, currency?, economyId?)` | Checks if player has at least `amount` (defaults: `'dollars'`, `'impactor'`). |
| `q.player.remove_money(amount, currency?, economyId?)` | Charges `amount`; returns `1` on success, `0` otherwise. |
| `q.player.add_money(amount, currency?, economyId?)` | Deposits `amount`; returns `1` on success, `0` otherwise. |
| `q.player.run_console_command(cmd)` | Runs a console command (`%player%`; prefix `player:` to run as player). |
| `q.player.send_message(msg)` | Sends a formatted message to the player. |
| `q.player.check_condition(conditionJson)` | Evaluates a CobbleUtils condition JSON string (cached for performance). |
| `q.player.minecraft_month()` | Returns the current 1-indexed in-game Minecraft month (`1..monthsPerYear`). |
| `q.player.minecraft_day()` | Returns the current total in-game Minecraft day (`world.getTimeOfDay() / 24000`). |

```molang
q.player.minecraft_month() == 12 && q.player.has_permission('vip.rank') && q.player.remove_money(500, 'dollars', 'impactor') ? {
  q.player.run_console_command('give %player% minecraft:emerald 5');
  q.player.send_message('&aWinter VIP bundle claimed!');
} : {
  q.player.send_message('&cAvailable in Minecraft Month 12 for VIPs ($500)!');
};
```

---

### 11. Berry Growth Factors (`berries`)

Add inside any Cobblemon berry JSON's `growthFactors[]` array:

#### `ultradatapacksplus:time_of_day`
Tick window (`0`–`24000`), supports overnight wrap-around:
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
Real-world calendar months (`1` = January … `12` = December):
```json
{
  "variant": "ultradatapacksplus:real_season",
  "months": [10, 11, 12],
  "minBonus": 1,
  "maxBonus": 2
}
```

#### `ultradatapacksplus:minecraft_season`
In-game Minecraft calendar months (uses `config.calendar` with optional per-berry `daysPerMonth` / `monthsPerYear` overrides):
```json
{
  "variant": "ultradatapacksplus:minecraft_season",
  "months": [1, 2, 3],
  "daysPerMonth": 10,
  "monthsPerYear": 12,
  "minBonus": 1,
  "maxBonus": 3
}
```

---

## Troubleshooting & FAQ

- **How do I test everything quickly?**
  Run `/udp example` (or `/udp importexample`) and then `/reload`. It creates `world/datapacks/ultradatapacksplus_example/` with 11 ready-to-test files covering every module (including a custom `mewtwo_dna` fossil using `CustomModelData` + `custom_data` NBT, `aguav_berry.json` with all 3 custom growth factors, TM `seedbomb`, spawns, spawn rules, conditional drops, evolution requirements, interactions, baits, and dialogues). To test the custom fossil item:
  ```mcfunction
  /give @p minecraft:paper[minecraft:custom_model_data=1001,minecraft:custom_data={custom_fossil:"mewtwo_dna"}]
  ```
- **My datapack edits didn't apply after `/udp reload`.**
  `/udp reload` reloads UltraDatapacksPlus configs (`config.json`, `defaults.json`, `lang/*.json`, `WIKI.md`). Run Minecraft's `/reload` to reload datapack JSON files.
- **I see a console warning about a missing `onFail` / `onDeny` / `onSuccess` hook.**
  This is intentional—your datapack rule omitted that hook, so UltraDatapacksPlus fell back to `config/cobbleutils/ultradatapacksplus/defaults.json`. Either add the hook in your datapack or customize the global fallback in `defaults.json`.
- **Do players need UltraDatapacksPlus on their client?**
  No. All 11 modules are 100% server-side and use safe vanilla wire fallbacks.
- **Can I disable a module without deleting datapacks?**
  Yes! Run `/udp toggle <module>` or set it to `false` in `config.json` and run `/udp reload`.
