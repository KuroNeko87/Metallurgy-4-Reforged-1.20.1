# 01: Functional parity matrix

Reference: the 1.12.2 source (`it.hurts.metallurgy_reforged`, resources under `assets/metallurgy`). Intentional changes are taken from `PORTING.md` and the decisions KuroNeko87 made during the port (raw ores, vanilla copper, iron/gold dust, optional integrations).

Status legend: **Ported** = same behaviour, **Changed** = deliberate, documented change, **Partial**, **Missing**, **Removed** = deliberately dropped, **N/A** = no 1.20.1 equivalent needed.

## 1. Matrix

### Materials and items

| Feature (1.12.2) | 1.20.1 status | Verification | Notes / finding |
|---|---|---|---|
| 49 metals (stats from `materials.json`, user override in `config/`) | Ported | Runtime (user, M1) | Same loader idea: `MaterialLoader`, `config/metallurgy/materials.json` |
| Ingots, nuggets, dusts per metal | Ported | Runtime (M1) | |
| Copper as a Metallurgy metal | Changed | Runtime | Vanilla copper ingot/ore/block used. Metallurgy keeps copper dust, nuggets, decorative blocks, tools and armour (KuroNeko87's decision) |
| Iron and gold dust | Changed (added) | Runtime | 1.12.2 had none. Added on request |
| Ores (stone, nether, end) | Changed | Runtime (M2) | Deepslate variants added. Ores drop raw ores like vanilla (KuroNeko87's decision), with silk touch and Fortune |
| Raw ores and raw ore blocks | Changed (added) | Runtime (M2.5) | Textures from Dynamic Raw Ores (LGPL) |
| Ore light level 5 for harvest ≥ 5 (`enableOreLight`) | Ported, not configurable | Static | `MetalOreBlock` L29. Config toggle dropped (PAR-010) |
| Ore particles (`enableOreParticles`, `ParticleOre`) | **Missing** | Static | **PAR-004** |
| Ore "Tier" tooltip | Ported | Static | |
| Ingot "Tier" tooltip, alloys use the max tier of their ingredients | **Partial** | Static | **PAR-006** (14 alloys show a different tier) |
| 7 decorative block types per metal (block, large bricks, engraved, crystal, hazard, reinforced glass, bricks…) | **Partial** | Runtime | Blocks exist. Large bricks and engraved blocks can't be crafted: **RES-001** |
| Bimetal structure block | Ported | Static | `block/scaffolding.json` loads cleanly |
| Tools (axe, hoe, pickaxe, shovel, sword) with 1.12.2 damage/speed | Ported | Static | `ToolType` reproduces the 1.12.2 final values. Tiers 5–7 use `TierSortingRegistry` and `metallurgy:needs_tier_*` tags |
| Armour (4 pieces) with 1.12.2 durability, reduction, toughness and enchantability | Ported | Static | `MetalArmorMaterial` keeps 1.12.2 slot order and multipliers |
| Anvil repair with ingots (`enableAnvilToolRepair/ArmorRepair`) | Ported, not configurable | Static | Vanilla `getRepairIngredient`. Toggles dropped (PAR-010) |
| Shift stats / Ctrl effects tooltips, `hideStatsTooltip` | Ported | Runtime (M4) | |
| Metal-coloured tooltip borders (`metalColoredTooltipBorders`) | **Missing** | Static | **PAR-005** |
| Creative tabs | Changed | Runtime | Rebuilt for 1.20.1 `CreativeModeTab` |
| In-game wiki item | Removed | N/A | Its book system has no port. The advancement icons were changed to ingots |
| Duplication token | Removed | N/A | It only existed for the TiC duplication trait. The trait was re-implemented in Tinkers 3 (M8) |

### Machines

| Feature | Status | Verification | Notes / finding |
|---|---|---|---|
| Alloyer (recipes, fuel, XP, GUI, sounds, hopper faces) | Ported | Runtime (M3) | Datapack type `metallurgy:alloying`. XP is now stored in the machine like a vanilla furnace |
| Crusher | Changed | Runtime (M3) | Raw ores crush to 2 dust |
| Sublimation chamber (metal → area potion effect) | Changed | Runtime (M3) | Keeps the effect amplifier (1.12.2 dropped it). Item-loss bug with automation: **PER-001** |
| Thermite / infused ignatius as machine fuels (×2/×3 speed) | Ported | Runtime | Furnace values in `metallurgy-common.toml` |
| Ore-dictionary crusher recipes for foreign ores (`enableOreDictCrusherRecipes`) | Changed | Static | Replaced by explicit datapack recipes. Foreign-mod ores are not crushed automatically (PAR-010) |

### Effects (`effect` package)

| Feature | Status | Verification | Notes / finding |
|---|---|---|---|
| 93 armour/weapon/tool/hoe/pickaxe/"all" effects, levels, config roster | Ported | Runtime (user testing M4a–c) | Registered on the Forge bus, roster in `metallurgy-effects.toml` |
| 4 deprecated 1.12.2 effects (AtlarusAxe, DeepIronShadowSteelWeapon, ShadowSteelTool, VulcaniteIgnatiusSword) | N/A | Static | They were not registered in 1.12.2 either |
| Block-drop effects (HarvestDropsEvent) | Changed | Runtime | Global loot modifier `metallurgy:tool_effects` |
| Progressive / networked effects (Krik, Amordrine, Celenegil, Electrum…) | Ported | Runtime (M4c) | Capability + `metallurgy:main` channel. Sync notes: **CS-004** |
| Ignatius armour water damage with custom death message | **Partial** | Static | **PAR-007** |
| Damascus Steel armour: Pier Knight | Changed | Runtime (M5b) | Owner tracked by UUID |
| Documented numerical changes (Midasium looting, Ceruclase slowness 127, Prometheum hoe, Celenegil/Vulcanite counters, Mithril arcane) | Changed | Static | Intentional bug fixes, listed in PORTING.md |
| Numerical parity of every effect constant | Partially verified | Static (spot checks) | 1.12.2 constants were transcribed during M4. This audit only spot-checked them, not all 93 classes (see 12_TESTING_RESULTS §4) |

### Gadgets and miscellaneous content

| Feature | Status | Verification | Notes |
|---|---|---|---|
| Sulfur / phosphorite / potash / tar ores and items | Changed | Runtime (M5a) | Deepslate variants and 0–2 XP added |
| Liquid tar, tar lakes, tar cooling into ore | Changed | Runtime | The cooling was commented out in 1.12.2 and now works. Tar bucket added |
| V.T.N.T., potash fertiliser, Flint & Ignatius/Vulcanite, phosphorus lantern | Ported | Runtime | |
| Bucklers, shields, gauntlet, brass knuckles, magnet, metal detector, goggles | Changed | Runtime (M5b) | Documented changes |
| Roads with a speed boost (`roadSpeed`) | Ported | Runtime | Now also applies to mobs |
| Mobs spawning with Metallurgy equipment (`SpawnHandler`, `mobsThatCanHaveEquipment`, `metalsThatCannotBeEquipped`) | **Missing** | Static | **PAR-001** |
| Midasium dust + any metal dust → 2 gold dust | **Missing** | Static | **PAR-002** |
| "Bucket from 3 ingots" compat recipes | N/A | Static | Pattern `["II","I"]` was invalid in 1.12.2, so they never worked. Not porting them preserves real behaviour |
| World-join GitHub "warning" chat message (`warning`) | Removed | Static | Informational, see PAR-010 |
| 65 advancements and custom criteria | Ported | Runtime (M6) | |
| JEI categories and info pages (1.12.2 JEI plugin) | Ported | Runtime (M6, JEI screenshot) | |

### Worldgen and configuration

| Feature | Status | Verification | Notes |
|---|---|---|---|
| Ore generation per metal (vein size, count, height, dimension) | Changed | Runtime (M2) | Data-driven. Some placement approximations are documented: see 05 |
| Special spawn rules (fortress-adjacent sanguinite, lava-adjacent rubracium, eximite 700+ blocks from 0,0) | Changed | Static | Approximated: see 05, WG-002 |
| Retrogen (`retrogen`) | **Missing** | Static | **PAR-008** |
| Worldgen config (per-metal vein settings, `tarLakePercentage`, dimension whitelist, `proofCheckBiomes`) | Changed | Static | Replaced by datapack overrides of `data/metallurgy/worldgen` and `forge/biome_modifier` |
| `GeneralConfig`, `GadgetsConfig`, `EffectTweaksConfig`, `EffectsRosterConfig` | Partial | Static | Coverage table in PAR-010 |

### Integrations (detail in 08)

| 1.12.2 integration | 1.20.1 status |
|---|---|
| Tinkers' Construct 2 (materials, traits, smeltery, molten fluids, fuel) | Ported to Tinkers 3 (M8). Missing: molten thermite fuel (**PAR-003**), "unnatural" trait, armour plating (CMP-004) |
| Construct's Armory | N/A: not on 1.20.1 (Tinkers 3 has no armour plating) |
| Spartan Weaponry | Ported (M7) |
| JEI | Ported |
| EnderIO alloy smelter (XML), Industrial Foregoing laser drill, ProjectE EMC, Chisel, CraftTweaker, Silent's Gems | Not ported: CMP-005 (Informational) |
| Mekanism, Thermal, Create, Immersive Engineering | New in M9 (they were not 1.12.2 integrations) |

---

## 2. Findings

### PAR-001: Mobs no longer spawn with Metallurgy armour and weapons
- **Severity:** High (missing functionality, on by default in 1.12.2) | **Confidence:** High | **Status:** Static
- **Affected:** no 1.20.1 equivalent of 1.12.2 `handler/SpawnHandler.onEntitySpawn`, `util/EventUtils.getRandomMetalBasedOnDifficulty` (L138-188), `metal_array`/`canMetalBeEquippedByMob` (L111-122), `GeneralConfig.mobsThatCanHaveEquipment` (L97-104), `metalsThatCannotBeEquipped` (L107). The only spawn handler in 1.20.1 is `misc/MiscEvents.denySpawn` (phosphorus lantern).
- **1.12.2 behaviour:** on `EntityJoinWorldEvent` (server side), zombies, skeletons, wither skeletons, strays and husks have a 0/5/10/15% chance (peaceful/easy/normal/hard) to get a random metal from all metals with an armour set, minus a blacklist. Empty armour slots get that metal's armour. If the metal has tools and the main hand is empty, they get an axe (25%) or a sword (75%). Because effects work on any living entity, these mobs also use the metal's armour/weapon effects.
- **1.20.1 behaviour:** the feature and both config options are absent.
- **Expected:** same behaviour, using the 1.20.1 hooks: `MobSpawnEvent.FinalizeSpawn` (natural/spawner spawns only, which avoids re-equipping on chunk reload; 1.12.2 used EntityJoinWorld, which also fired on reload, but only filled empty slots). Config options go in `metallurgy-common.toml`.
- **Evidence:** grep for `FinalizeSpawn|EntityJoinLevelEvent|setItemSlot` in `src/main/java`: no matches outside gadgets.
- **Root cause:** not included in any milestone.
- **Fix:** add `SpawnEquipmentHandler` (common, server-only logic) plus two config entries (`mob_equipment.mobs` as a list of entity IDs, `mob_equipment.metal_blacklist`). Set drop chances like vanilla (`setDropChance` default 0.085), as 1.12.2 used vanilla defaults.
- **Risks:** tier 6–7 armour on early mobs is a balance risk, but it is the 1.12.2 behaviour. FinalizeSpawn vs EntityJoinLevel changes when the handler fires: document it.
- **Depends on:** none.
- **Validation:** GameTest or manual test: `/difficulty hard`, spawn 200 zombies with `/summon` (FinalizeSpawn fires for `/summon`), and check that about 15% are equipped and that blacklisted metals never appear.

### PAR-002: Midasium "dust to gold" recipes are missing
- **Severity:** Medium (missing content, localised) | **Confidence:** High | **Status:** Static
- **Affected:** 1.12.2 `assets/metallurgy/recipes/generated/item/compat/midasium_to_gold_*.json` (49 files). `tools/generate_assets.py` never reads `generated/item/compat`.
- **1.12.2:** shapeless recipe: midasium dust + <metal> dust → 2 gold dust, for every metal with a dust (conditioned on dusts being registered).
- **1.20.1:** absent. Gold dust now exists (added in M2.5), so the recipes can be ported directly.
- **Expected:** `data/metallurgy/recipes/dust/midasium_to_gold_<metal>.json` using `forge:dusts/midasium` + `forge:dusts/<metal>` → `metallurgy:gold_dust` ×2.
- **Root cause:** converter scope (the folder was skipped together with the broken bucket recipes).
- **Fix:** extend the converter to process `midasium_to_gold_*` (skip `bucket_*`, see the matrix) and regenerate.
- **Risks:** with vanilla copper, `forge:dusts/copper` is still Metallurgy's copper dust, so this is fine. Check that recipe IDs don't collide with M9 compat recipes.
- **Validation:** JEI lookup of gold dust, plus a crafting test for 2–3 metals.

### PAR-003: Molten thermite (Tinkers smeltery fuel) is missing
- **Severity:** Medium | **Confidence:** High (missing), Medium (gameplay impact) | **Status:** Static
- **Affected:** 1.12.2 `fluid/ModFluids` (`molten_thermite`, colour 0xFFC44205, temperature 4000), the TiC integration `registerSmelteryFuel(molten_thermite 50 mB, 100 ticks)`, the thermite dust melting recipe, and the Thermal dynamo fuel. 1.20.1: `integration/tinkers/*`, `tools/tinkers.py`.
- **1.12.2:** thermite dust melts into molten thermite, which is the hottest smeltery fuel.
- **1.20.1:** no fluid and no fuel. Metallurgy melting temperatures are `500 + 100 × harvest level` (`MoltenMetals.temperature`), so tier 6 needs 1100 and tier 7 needs 1200, which is hotter than lava (1000 in Tinkers 3). Players need Tinkers' own hotter fuel (blazing blood). That route exists in Tinkers 3, but **its temperature was not verified in this audit**.
- **Expected:** a `metallurgy:molten_thermite` fluid (only when Tinkers is loaded), a `tconstruct:melting_fuel` recipe, and melting of `forge:dusts/thermite`.
- **Fix:** register the fluid in `MoltenMetals` (or a sibling), and generate the fuel and melting JSON in `tools/tinkers.py`. A Thermal dynamo fuel (`thermal:magmatic_fuel`, guarded with `mod_loaded`) is optional.
- **Risks:** low. The fuel format must match Tinkers 3.11 (`tconstruct:melting_fuel` with `fluid`, `duration` and `temperature`).
- **Validation:** smeltery with only thermite as fuel melts a tartarite ingot.

### PAR-004: Ore particles are not ported
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** 1.12.2 `block/BlockOre.randomDisplayTick` (L119-125), `particle/ParticleOre*`, `GeneralConfig.enableOreParticles`. 1.20.1 `block/MetalOreBlock` has no `animateTick`.
- **1.12.2:** ores emit metal-coloured particles client-side (toggleable).
- **Fix:** `animateTick` in `MetalOreBlock`, reusing the metal-coloured dust particle added in M4a, plus a client config toggle.
- **Validation:** visual check near an ore with the toggle on and off.

### PAR-005: Metal-coloured tooltip borders are not ported
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** 1.12.2 `gui/TooltipRenderHandler`, `GeneralConfig.metalColoredTooltipBorders` (default true).
- **Fix:** client handler for `RenderTooltipEvent.Color` (`setBorderStart/End`), plus a client config toggle.
- **Validation:** hover over a metal item.

### PAR-006: Alloy ingot "Tier" tooltip differs from 1.12.2 for 14 alloys
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `item/MetalItem.appendHoverText` L50-55 (with a leftover `TODO (alloyer milestone)`), `material/MetalStats.tier()` L28-33.
- **1.12.2 (`ItemMetal.addInformation` L50-65):** the alloy tier is the max *ore harvest level* of its two alloyer ingredients. If an ingredient is not a Metallurgy metal (vanilla iron/gold), the tier is 1.
- **1.20.1:** the alloy tier is the alloy's *tool harvest level*.
- **Evidence (computed from materials.json + alloying recipes):** angmallen 1→2, black steel 2→3, brass 1→2, bronze 1→2, celenegil 4→5, damascus steel 1→3, desichalkos 5→6, electrum 1→2, haderoth 5→6, hepatizon 2→3, shadow steel 5→6, steel 1→3, tartarite 6→7. Unchanged: amordrine, etherium, inolashite, krik, quicksilver.
- **Impact:** tooltip only. `tier()` is also used for the tier colour. Tinkers temperature uses `oreHarvest`/tool level separately and is not affected.
- **Fix:** compute the alloy tier from the alloying recipe inputs (cache it after recipes load), or keep the current values and document them as an intentional change. **This is KuroNeko87's decision.** The stale TODO should go either way.
- **Validation:** tooltips of steel (expected 1) and tartarite (expected 6).

### PAR-007: Ignatius armour water damage lost its custom death message
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `effect/armor/IgnatiusArmorEffect` L91 and L105 use `damageSources().drown()`. The lang key `message.metallurgy.water_damage_death` is still shipped but unused.
- **1.12.2:** `IgnatiusArmorEffect.WATER_DAMAGE` (L38-45) is a custom `DamageSource("waterDamage")` that bypasses armour (`setDamageBypassesArmor`) and has its own death message.
- **1.20.1:** drowning damage. It bypasses armour too, since `drown` is in `minecraft:bypasses_armor`, so the mechanics match. Only the death message (and death-message attribution) differs.
- **Fix:** a datapack damage type `metallurgy:water_damage` (`data/metallurgy/damage_type/water_damage.json`, `message_id` `metallurgy.water_damage`) added to `#minecraft:bypasses_armor`, used through a `ResourceKey<DamageType>`. Lang key `death.attack.metallurgy.water_damage`.
- **Validation:** die to Ignatius water damage and check the chat message.

### PAR-008: Retrogen is not ported
- **Severity:** Low | **Confidence:** High | **Status:** Static (already listed as "not ported yet" in PORTING.md)
- **1.12.2:** `WorldTickHandler` + `retrogen` config generated ores in existing chunks.
- **1.20.1:** adding the mod to an existing world gives ores only in new chunks. Upgrading 1.12.2 worlds is not a realistic path anyway, so this only matters for existing 1.20.1 worlds.
- **Fix (optional):** chunk-load retrogen keyed by a chunk capability/NBT flag. This is a non-trivial feature with its own corruption risk. **Recommend: document, don't implement** unless KuroNeko87 wants it.

### PAR-009: Effect constant parity was only spot-checked
- **Severity:** Informational | **Status:** Unverified
- This audit did not re-diff all 93 effect classes against 1.12.2. Values were transcribed during M4 and tested in game by the user. A systematic diff (script that extracts numeric literals per class pair) is recommended in 12_TESTING_RESULTS.

### PAR-010: 1.12.2 config options not carried over
- **Severity:** Informational (Low for `mobsThatCanHaveEquipment`, covered by PAR-001) | **Status:** Static

| 1.12.2 option | 1.20.1 |
|---|---|
| `roadSpeed`, `hideStatsTooltip`, gauntlet/brass knuckles/lantern/thermite/ignatius values, effect roster and tweaks | Ported (`metallurgy-common.toml`, `metallurgy-effects.toml`) |
| `enableOreLight`, `enableAnvilToolRepair`, `enableAnvilArmorRepair` | Behaviour ported, toggle dropped |
| `enableOreParticles`, `metalColoredTooltipBorders` | PAR-004, PAR-005 |
| `mobsThatCanHaveEquipment`, `metalsThatCannotBeEquipped` | PAR-001 |
| `enableOreDictCrusherRecipes` | Dropped: there's no ore dictionary. Explicit recipes plus tags instead |
| `warning` (join message) | Dropped |
| `enableCustomMaterialStatsConfig` | Always on (`config/metallurgy/materials.json`) |
| `tiCIntegration`, `tinkerMaterialsBlacklist`, `enableDuplicationTrait`, `spartanWeaponryIntegration`, `conarmIntegration`, `projectEIntegration`, `inForegoingIntegration`, `silentGemsIntegration`, `enableEnderIOAlloyConfig`, `enableMetallurgyTweaksUpdateReplace` | Integrations are now enabled by "mod present". There is no per-integration kill switch (Informational; a datapack can disable recipes) |
| `RegistrationConfig` (disable block/item categories) | Dropped. Registries can't be config-driven safely in 1.20.1 (registry sync between client and server) |
| Worldgen config | Datapack overrides (05) |
