# 08: Mod compatibility audit

## 1. Integration inventory

| Mod | Declared in mods.toml | How it's linked | Runtime evidence |
|---|---|---|---|
| JEI 15.20.0.130 | optional, `[15.20,)`, CLIENT | `@JeiPlugin`, compile against the API only | Runtime: categories/info pages confirmed by the user (M6). Loaded in the 29 Nov log |
| Spartan Weaponry 1.20.1-3.2.1 | optional, `[3.2,)`, BOTH | Items registered only if loaded (`SpartanWeapons.init` → `SpartanIntegration`). Recipes guarded with `forge:mod_loaded` and `spartanweaponry:type_disabled` | Runtime: confirmed by the user (M7, "worked wonderfully") |
| Tinkers' Construct 3.11.2.166 + Mantle 1.11.97 | optional, `[3.11,)`, BOTH | Fluids/modifiers registered only if loaded (`TinkersCompat.init`). Materials, melting, casting and alloys are data under `data/metallurgy/tinkering` and `recipes/tinkers` (all `mod_loaded`-guarded). Fluid tags use `required: false` | Runtime (partial): the log shows 112 materials and 218 dynamic modifiers loaded with no errors, and the world joined. **Gameplay with the integration (smeltery, casting, part building, the three code traits) was not confirmed by the user** |
| Mekanism, Thermal Expansion, Create, Immersive Engineering | not declared (data only) | 687 recipes under `data/metallurgy/recipes/compat/*`, each `forge:mod_loaded`-guarded | **None.** CMP-001 |
| Any mod using Forge tags | | `forge:ingots|nuggets|dusts|ores|ores_in_ground|raw_materials|storage_blocks/<metal>`, `forge:tar`, `forge:glass` | Static: tags present and complete |

Guarding: the static check found 0 optional-mod recipes without a `mod_loaded` condition (04). Integration classes that touch optional-mod classes are only reached through `ModList.isLoaded` (`SpartanWeapons` L29-39, `TinkersCompat` L23-37). `ModTabs` and `ClientSetup` call `MoltenMetals.all()`, which has no Tinkers imports and returns an empty list without Tinkers.

## 2. Findings

### CMP-001: M9 machine recipes have never been loaded by the target mods
- **Severity:** Medium | **Confidence:** Medium | **Status:** Unverified
- **Affected:** `tools/machines_compat.py`, `data/metallurgy/recipes/compat/{mekanism(130), thermal(216), create(110), immersiveengineering(231)}`.
- **Current:** the formats were written from each mod's 1.20.1 source. No game session has had any of these mods installed.
- **Risks:**
  - A format mistake produces recipe parse errors when that mod is installed. That's not a crash; the recipe is skipped, the same way as RES-001.
  - Semantic mistakes are also possible: wrong energy, wrong time, or a Create heat requirement that's too strict.
- **Validation (mandatory before claiming M9 works):** for each mod separately, run a dev client with the mod added as `runtimeOnly`, check the log for `Parsing error loading recipe metallurgy:compat/…`, and check 2–3 recipes per machine in JEI and in the machine itself.
- **Fix:** none until tested.

### CMP-002: The "integration absent" configuration is untested
- **Severity:** Medium | **Confidence:** Medium | **Status:** Probable but requires testing
- The dev runs always include Spartan and Tinkers, because they are `implementation` dependencies (**BLD-001**). The guards look correct statically, but the configuration that most players will run (no Tinkers, no Spartan) has no runtime evidence since M7.
- **Validation:** see BLD-001 and 12_TESTING_RESULTS, test T-03.

### CMP-003: Tinkers integration gaps compared with 1.12.2
- **Severity:** Low | **Status:** Static
- Molten thermite fuel: **PAR-003**.
- Alduorite's "unnatural" trait was not ported (Tinkers 3 has no equivalent hook; documented in PORTING.md).
- Construct's Armory plating stats: N/A (that mod and armour plating don't exist for Tinkers 3 on 1.20.1).
- Tinkers melting recipes are generated for alloys that have no ores. They are inert (`tag_filled`-guarded), so this is Informational.

### CMP-004: 1.12.2 integrations with no 1.20.1 counterpart in the port
- **Severity:** Informational | **Status:** Static
- The spec says not to add new mandatory dependencies, and none of these is needed for core gameplay. Each one could be added later as data-only, `mod_loaded`-guarded recipes, the same way as M9.

| 1.12.2 integration | 1.20.1 status of the other mod | Effort if wanted |
|---|---|---|
| EnderIO alloy smelter (XML) | EnderIO exists for 1.20.1 | Data recipes (alloy smelting), like M9 |
| Industrial Foregoing laser drill | IF exists for 1.20.1 | Data recipes for the laser drill ore entries |
| ProjectE EMC values | ProjectE exists for 1.20.1 | Custom EMC data file |
| Chisel | Chisel (and alternatives) exist for 1.20.1 with different data formats | Low value |
| CraftTweaker | CraftTweaker can already edit vanilla-type recipes. Our custom machine types would need ZenCode handlers | Optional |
| Silent's Gems | Different mod structure on 1.20.1 | Low value |
| Construct's Armory | N/A | N/A |

These are **not** recommended as mandatory work.

### CMP-005: Open-ended `versionRange` for Tinkers and Spartan
- Owned by **BLD-004**.
