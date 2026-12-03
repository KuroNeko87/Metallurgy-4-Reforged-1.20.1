# 03: Registry, flattening and content integrity

## 1. Method
- Listed every 1.12.2 registry name: `ModBlocks`, `ModItems`, the metal item/block generators, the gadget/misc registrations and the 1.12.2 lang file.
- Mapped each name to its 1.20.1 ID (flattened, `metallurgy:` namespace kept).
- Checked the 1.20.1 side against the built jar (`assets/metallurgy/blockstates`: 489, `models/item`: 3,433 including Spartan and Tinkers buckets, `en_us.json`: 1,393 item and 504 block keys).
- Checked `latest.log` for registry errors. There were none; the ID-shift warnings in a dev world are expected.

## 2. Results

| Check | Result | Status |
|---|---|---|
| Every 1.12.2 block/item has a 1.20.1 counterpart or a documented removal | Yes. Removals: Metallurgy copper ingot/ore/block (→ vanilla), wiki book, duplication token, Spartan "templates", TiC molten fluids (re-created under Tinkers 3 in M8) | Static |
| Metadata sub-items flattened to separate IDs | Yes (`<metal>_ingot`, `<metal>_large_bricks`, `<metal>_engraved_block`…) | Static |
| Namespace / ID casing (lowercase, no spaces) | All 1.20.1 IDs are valid `ResourceLocation`s (registration would fail otherwise; the log shows none) | Runtime |
| Deferred registers attached to the mod bus | Yes (02) | Static |
| Optional-mod content registered only with the mod present | Spartan weapons (`SpartanWeapons.init` → `SpartanIntegration`), Tinkers fluids (`TinkersCompat.init`). Both are guarded by `ModList.isLoaded` | Static |
| Registry difference between installs with and without Spartan/Tinkers | Expected. Both mods are `side = "BOTH"` and have their own network channels, so Forge already refuses a client/server mismatch | Static (by design) |
| Blocks have loot tables | Every block with a blockstate has a loot table or is a fluid block (validator: 0 missing) | Static |
| Mining tool and tier tags | All blocks are `mineable/pickaxe` except `vulcanite_tnt` (instant break, like TNT). Tier tags: `needs_stone/iron/diamond_tool`, `forge:needs_netherite_tool` (9), `metallurgy:needs_tier_5` (8), `metallurgy:needs_tier_6` (6). No tier-7 ore exists, so there is no `needs_tier_7` tag. That matches 1.12.2 | Static |
| Content obtainability | Every item has a recipe, loot or worldgen source, **except the large bricks and engraved blocks of 49 metals + iron + gold (RES-001)** | Runtime (log) |
| Creative tabs list all items | Yes, including Tinkers buckets when present (`ModTabs` L103; `MoltenMetals.all()` is empty without Tinkers) | Static |

## 3. Findings

No registry-level defects were found. The obtainability gap is a data problem, owned by **RES-001**. Missing 1.12.2 content is tracked in 01 (PAR-001, PAR-002, PAR-003).

### REG-001: Existing-world ID remapping is not applicable
- **Severity:** Informational | **Status:** N/A
- 1.12.2 worlds cannot be loaded in 1.20.1 (Mojang does not support upgrading pre-1.13 worlds through mod content). No `MissingMappingsEvent` remaps are needed. If a later 1.20.1 release renames an ID, add a `MissingMappingsEvent` handler then.
