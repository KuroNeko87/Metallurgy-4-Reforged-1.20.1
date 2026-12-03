# Metallurgy 4: Reforged (1.20.1 Forge): Integration Roadmap

Status: **Approved 2026-12-02 (all defaults). Phases 2–4 implemented; not yet compiled or tested in game.**
Date: 2026-12-02

## 0. Scope decision

The spec lists six integrations: JEI, Farmer's Delight, Legendary Survival Overhaul, Ponder, Epic Fight and Better Combat. KuroNeko87 said:

> "Ignore the epic fight compat, I dont think combat overhaul needs compat either"

KuroNeko87 later added: "ponder not needed either".

I read that as dropping **Ponder (spec phase 5)**, **Epic Fight (spec phase 6)** and **Better Combat (spec phase 7)**. They get no code, no dependencies, no data and no tests. In the `integration/` docs, their files become one-paragraph "not applicable" notes, so the numbering stays as the spec has it.

Three integrations remain in scope: **JEI, Farmer's Delight (FD) and Legendary Survival Overhaul (LSO).**

## 1. Upstream baseline (verified from source, not from memory)

| Mod | Source analysed | Commit | Licence | Mod id | Artifact to pin |
|---|---|---|---|---|---|
| JEI | mezz/JustEnoughItems `1.20.1` | `ee04bd0` | MIT | `jei` | already pinned: `mezz.jei:jei-1.20.1-*:15.20.0.130` |
| Farmer's Delight | vectorwing/FarmersDelight `1.20` | `e854d56` | MIT | `farmersdelight` | `curse.maven:farmers-delight-398521:7596353` (1.2.10). I will confirm the exact file id when implementing. |
| LSO | Alex-Hashtag/LegendarySurvivalOverhaul `1.20.1` | `165960e` | mods.toml says "GNU General Public License v3.1" (sic); the repo's LICENSE.txt is the Forge MDK text | `legendarysurvivaloverhaul` | `curse.maven:legendary-survival-overhaul-840254:7466352` (2.4), for runtime testing only |

None of these becomes a required dependency. Every integration is `compileOnly`, and the `-PwithIntegrations` flag adds it to the runtime classpath. This is the same pattern the Spartan and Tinkers integrations use today.

LSO's licence is GPL-family. **The LSO integration ships data only.** Metallurgy does not compile against LSO, link to it or copy any of its code, so no licence obligations carry over. I copy no code from FD or JEI either; both are MIT, so we may recolour FD's knife textures with attribution in `NOTICE.txt` and `META-INF/licenses`.

## 2. Metallurgy inventory relevant to integration

- **Metals:** 49 in `materials.json`. 36 have `tool_stats`, 38 have `armor_stats`. The ones with neither: alduorite, infuscolium, lemurite, manganese, meutoite, rubracium, tin, zinc (osmium and lutetium have armour stats only).
- **Effects:** 94 effect classes in the categories ALL, ARMOR, TOOL, WEAPON, HOE, PICKAXE and SWORD. `ExternalWeapons.register(item, metal)` already lets an external item count as a sword of a metal.
- **Machines:**
  - `metallurgy:alloyer` and `metallurgy:crusher`: `MachineBlock` with `FACING` and `LIT`, light level 8 when lit, 140 ticks per operation. Thermite dust doubles the speed and infused ignatius triples it.
  - `metallurgy:sublimation_chamber`: also has `LIT`.
  - Menus: `AlloyerMenu` and `CrusherMenu` (machine slots first, then the player inventory). Screens: `AlloyerScreen` and `CrusherScreen`.
- **Recipe types:** `alloying`, `crushing`, `sublimation`, plus the special crafting recipe `tartarite_paragon`.
- **Fuels:** `metallurgy:thermite_dust`, `metallurgy:ignatius_fuel`.
- **Existing compat:**
  - JEI: three categories, catalysts and 12 info pages.
  - Spartan Weaponry and Tinkers: content and data.
  - Mekanism, Thermal, Create and IE: recipes guarded by `forge:mod_loaded`.

## 3. Plan per integration

Each item is marked **[R] required interop** or **[P] proposed content/balance**. I need your yes or no on every [P] item.

### 3.1 JEI (Phase 2)

Everything happens inside the existing `MetallurgyJeiPlugin`, which JEI already loads only when JEI is present.

- **[R] Recipe click areas** on the alloyer and crusher screens, at the progress arrow, using `IGuiHandlerRegistration.addRecipeClickArea`.
- **[R] Recipe transfer ("+" button)** for alloying and crushing, using `IRecipeTransferRegistration.addRecipeTransferHandler(menuClass, menuType, recipeType, slotStart, slotCount, invStart, invCount)`. The slot indices come from `MachineMenu`.
- **[R] Processing info in the categories:** "7 s (140 ticks), faster with thermite ×2 / infused ignatius ×3". This is drawn text only; the values come from `FueledMachineBlockEntity.TOTAL_PROCESS_TIME`, not hard-coded.
- **[R] Tartarite Paragon display:**
  - JEI cannot see the special crafting recipe today.
  - I will show it as an example crafting recipe, built in code from the same item list `TartariteParagonRecipe` matches, so the two cannot drift apart.
- **[P] Anvil repair recipes** for Metallurgy gear (item plus its ingot), using `IVanillaRecipeFactory.createAnvilRecipe`. With 36 metals this could add up to about 400 entries, so I would collapse them to one entry per metal: every item of the metal on the left, its ingot on the right. Default: **include**.
- **[P] Per-metal info pages** (ore level, stats, effect names). Default: **skip**, because the item tooltips already show this.

### 3.2 Farmer's Delight (Phase 3)

- **[R] Knife interop:** Metallurgy knives count as real FD knives.
  - Each knife extends `vectorwing.farmersdelight.common.item.KnifeItem(tier, 0.5F, -2.0F, props)`, the same numbers FD uses for its own knives.
  - Because it is a subclass, the knockback reduction, the Backstabbing enchantment and the `knife_dig` tool action all work.
  - Knives are registered only when `ModList.isLoaded("farmersdelight")`, in an FD-only class, following the Spartan pattern.
  - Tags: `forge:tools/knives` and `farmersdelight:tools/knives`.
  - Crafting recipe: FD's shape, an ingot plus a stick, guarded by `forge:mod_loaded`.
  - Models, lang entries, and textures recoloured from FD's iron knife (MIT, attributed).
- **[P] Which metals get knives.** The spec says suitable metals only. Proposal, one or two per tier, picked from metals you would want a blade from and with sensible durability:

  | Tier | Metals |
  |---|---|
  | 2 | bronze, silver, electrum |
  | 3 | steel, damascus steel, black steel |
  | 4 | platinum, orichalcum |
  | 5 | mithril |
  | 6 | adamantine |

  That is 10 knives. Excluded on purpose: copper (120 uses, which is worse than FD's flint knife), glass-cannon metals such as haderoth (80 uses), and the gimmick metals.
- **[P] Metal effects on knives.** Default: **none**. A knife is not registered in `ExternalWeapons`, so it carries no Metallurgy effects. The alternative is to register knives as swords so weapon effects apply, which would mean, for example, an orichalcum knife getting the 2× full-health hit.
- **[P] Machines as FD heat sources.** Add `metallurgy:alloyer` and `metallurgy:crusher` to `farmersdelight:heat_sources`. FD already respects the `LIT` property, so a cooking pot placed on a running alloyer cooks. I would leave out the sublimation chamber, which is not a furnace. Default: **include**.
- **[R] Cutting board:** no recipes.
  - Metallurgy has no food or wood, so nothing needs cutting.
  - Adding metal→nugget style cutting recipes would only create duplication and recycling paths, which the spec forbids.
- **[P] Metal cooking pots, skillets and stoves.** Default: **do not add**.
  - FD's own versions use only `forge:ingots/iron` and work fine with Metallurgy installed.
  - Metal variants would be about 100 reskinned block entities with no gameplay difference.
  - I will not add Metallurgy metals to `forge:ingots/iron`.

### 3.3 Legendary Survival Overhaul (Phase 4)

LSO is fully data-driven, so this integration is **JSON only, with no Java and no compile dependency**.

- **Where the data goes:** LSO reads `data/<item namespace>/legendarysurvivaloverhaul/temperature/...`. Our files live under `data/metallurgy/...` and LSO applies them only when LSO is installed. Without LSO the files are inert.
- **Who does the work:** LSO's own `ItemAttributeModifierEvent` handles the item values and LSO does all the calculations. Metallurgy runs no tick scans and grants no immunity.
- **[R] Block heat:**
  - `temperature/blocks/alloyer.json` and `crusher.json`: `[{"temperature": 6.0, "properties": {"lit": "true"}}]`. This is the value LSO uses for a lit vanilla furnace.
  - The sublimation chamber is left out.
- **[P] Machine fuels as LSO heater fuel** (`fuel_items`, `thermal_type: heating`): thermite dust and infused ignatius. Default: **include**. Durations would scale from LSO's coal entry by the same ×2 and ×3 multipliers the machines use; I will read the coal value from LSO's data before writing these.
- **[P] Armour temperature resistance.** These are LSO's own vanilla numbers per piece (helmet / chest / legs / boots):

  | Material | Heat | Cold |
  |---|---|---|
  | Iron | 0.5/1/1/0.5 | none |
  | Diamond | 0.5/1.5/1/1 | none |
  | Gold | none | 0.5/1/1/0.5 |
  | Leather | none | 1/1.5/1/0.5 |
  | Netherite | none | 1/2/1.5/1.5 |

  Proposal: only metals whose *theme* is temperature get values, using those same ranges.

  | Metal | Resistance | Values | Reason |
  |---|---|---|---|
  | Ignatius | heat | iron values | fire metal; its set already heals in fire |
  | Vulcanite | heat | diamond values | volcanic metal; its armour grants fire resistance |
  | Ceruclase | cold | gold values | ice metal ("Blizzard") |
  | Deep Iron | cold | 0.5 per piece | aquatic set; deep and cold water |
  | Haderoth | heat | none extra | its Metamorph chestplate already gives fire resistance; no double-dipping |

  All other armour gets **no entry**. This keeps the balance changes small and themed rather than assigning 38 arbitrary values. If you would rather treat precious metals like gold and ferrous metals like iron across the board, say so.
- **[P] Body damage resistances:** skip.

### 3.4 Ponder: excluded

KuroNeko87 said "ponder not needed either". There will be no plugin, no schematics and no Ponder or Flywheel dependency.

## 4. Phases and checkpoints

| Phase | Content | Git checkpoint |
|---|---|---|
| 1 | Analysis + this roadmap | `docs: integration roadmap` |
| 2 | JEI enhancements | `jei: click areas, transfer, paragon, anvil` |
| 3 | FD knives + tags + heat sources | `fd: knives and heat sources` |
| 4 | LSO data | `lso: temperature data` |
| 5/6/7 | Ponder, Epic Fight, Better Combat | not applicable (KuroNeko87's decision) |
| final | `integration/00–15` docs, NOTICE, validate_data.py extended for the new JSON | `docs: integration docs` |

The `integration/` docs are numbered 00–15 as the spec asks. The Ponder, Epic Fight and Better Combat files will contain only a "not applicable, excluded by maintainer" note.

## 5. Test matrix (what I can and cannot verify)

I can do the following here:
- Java parse checks.
- JSON schema checks against the upstream readers (`validate_data.py` will be extended).
- Texture generation.

I cannot do the following here, because the Forge and Mojang mavens are blocked from this workspace:
- compile
- run the client
- load any of these mods

**Nothing in this roadmap will be reported as tested until it runs on your machine.**

| Config | Expectation |
|---|---|
| Metallurgy alone | Boots; no FD classes loaded; no knife items; LSO/FD JSON is inert |
| + JEI | Click areas, + button, paragon and anvil entries visible |
| + FD | 10 knives craftable; cut on cutting board; Backstabbing applies; pot heats on a lit alloyer |
| + LSO | Standing near a lit alloyer warms you; themed armour shows resistance attributes |
| All together | No log errors from Metallurgy data |

## 6. Decisions needed

1. Knife metal list (3.2): approve, edit or replace.
2. Knives carry Metallurgy weapon effects? (default: no)
3. Alloyer and crusher as FD heat sources? (default: yes)
4. LSO armour: themed-only table (default) or a broad precious/ferrous mapping?
5. LSO heater fuels for thermite and ignatius? (default: yes)
6. JEI anvil repair entries? (default: yes, one per metal)
