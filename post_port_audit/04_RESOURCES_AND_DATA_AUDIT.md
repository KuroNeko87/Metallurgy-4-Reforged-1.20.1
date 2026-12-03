# 04: Resources and data audit

## 1. Automated validation

A validator (`/tmp/audit/validate.py`, run on the built jar's resources, which are byte-identical to `src/main/resources`) checked:

| Check | Files | Result |
|---|---|---|
| JSON syntax (all `assets` + `data`) | 9,559 | 0 errors |
| Blockstate → model references | 489 blockstates | 0 missing |
| Model parents and texture references (against vanilla 1.20 asset lists + our textures + Spartan/Tinkers namespaces) | all models | 0 missing |
| Item model overrides (active tools, detector, crossbows/bows) | all | 0 missing |
| Lang coverage of every registered item/block (en_us) | 2,690 keys | Complete. Spartan override sub-models showed up as hits but are not items (false positive) |
| Loot tables for every block | | 0 missing |
| `sounds.json` → `.ogg` | | 0 missing |
| Worldgen references (configured → placed → biome modifier) | 36 placed features + tar lake | 0 broken |
| Recipe item IDs against vanilla 1.20 item list (minecraft-data `pc/1.20`) | all recipes | 102 invalid → **RES-001** |
| Optional-mod recipes guarded with `forge:mod_loaded` | 1,615 (Tinkers 928, IE 231, Thermal 216, Mekanism 130, Create 110) + Spartan | 0 unguarded |
| Optional-mod tag entries (`metallurgy:molten_*` in `forge:` and `tconstruct:` tags) | all | All use `"required": false` |

Runtime confirmation: `latest.log` (29 Nov 2026, dev client with Tinkers 3.11.2.166, Spartan 3.2.1 and JEI) has 2,868 ERROR lines. Every one is either the 102 recipe parse errors (RES-001) or the 2,766 Spartan coating messages (RES-002). Nothing else is reported at ERROR level.

## 2. Findings

### RES-001: 102 decorative-block recipes fail to load (`minecraft:stonebrick`)
- **Severity:** High (content can't be obtained) | **Confidence:** High | **Status:** Runtime (log) + Static (root cause)
- **Affected:**
  - Files: `data/metallurgy/recipes/block/engraved_block_<metal>.json` and `large_bricks_<metal>.json` for the 49 metals, plus `block/iron_engraved_block`, `iron_large_bricks`, `gold_engraved_block` and `gold_large_bricks`. That is 102 files.
  - Generator: `tools/generate_assets.py`, `conv_ingredient`, L392-407 (the fallback branch, L406: `out = {"item": ing["item"]}`).
- **1.12.2:** `"C": {"item": "minecraft:stonebrick", "data": 3}` (chiseled stone bricks) for engraved blocks and `"data": 0` (stone bricks) for large bricks, both with a bimetal structure + 4 ingots → 32 blocks.
- **1.20.1:** the converter keeps `minecraft:stonebrick` and drops `data`. That ID doesn't exist after the flattening, so the recipe manager logs `JsonSyntaxException: Unknown item 'minecraft:stonebrick'` and skips each recipe.
- **Expected:** data 0 → `minecraft:stone_bricks`, data 3 → `minecraft:chiseled_stone_bricks`.
- **Evidence:** `latest.log` has 102 × `Parsing error loading recipe metallurgy:block/engraved_block_*|large_bricks_*`, e.g. 00:35:21.373 `engraved_block_meutoite`.
- **Root cause:** the generic converter never maps 1.12.2 `item + data` pairs to flattened IDs. No other converted recipe used `data`: `coal:1` and `dye:4` were in hand-written recipes and were mapped correctly; the tartarite wildcard (`32767`) recipe was replaced by the `tartarite_paragon` special recipe.
- **Fix:** add a flattening map in `conv_ingredient` (`(minecraft:stonebrick, 0) → stone_bricks`, `(…, 3) → chiseled_stone_bricks`, plus the generic case), and make it **raise** on any unmapped `data` value so this can't happen silently again. Then regenerate.
- **Risks:** none to other content. The two recipes per metal differ only by ingredient, so after the fix they don't conflict.
- **Depends on:** none.
- **Validation:** start a client, check the log for 0 recipe parse errors, and craft both blocks for one metal and for iron/gold. Optional GameTest: `level.getRecipeManager().byKey(...)` is present for all 102 IDs.

### RES-002: Spartan Weaponry logs 2,766 "Couldn't resolve Coating textures" errors
- **Severity:** Low (log noise; no visual defect seen) | **Confidence:** High | **Status:** Runtime (log)
- **Affected:** generated Spartan item models (`tools/spartan.py`, `assets/metallurgy/models/item/<metal>_<weapon>*.json`).
- **Evidence:** by namespace, the messages are 1,782 `metallurgy:item/...` (e.g. 00:35:08.577 `metallurgy:item/celenegil_scythe_throwing`), 978 `spartanweaponry:item/...` (**Spartan Weaponry's own** models) and 6 `minecraft:`. Spartan's `OilCoatedItemModel` logs this whenever a model has no `coating` texture, and our models follow Spartan's own pattern.
- **Impact:** a ~2,800-line log at every resource load. It hides real errors and makes bug reports from users harder to read.
- **Correction (2 Dec 2026, during remediation):** the fix proposed in the first version of this report (add a `coating` texture) was wrong. Our generated models already carry Spartan's `coating` texture, copied from Spartan's own iron models, and Spartan's own models with that same texture produce the same message (54 of them are `spartanweaponry:item/iron_*`). The message therefore comes from Spartan Weaponry 3.2.1 itself and can't be silenced from Metallurgy's data.
- **Status:** no change. It's documented in PORTING.md as Spartan Weaponry's message.

### RES-003: Licence texts are not shipped with the bundled third-party assets
- Owned by **BLD-002** (jar contents). The source tree has the files (`tools/dynaores/LICENSE-LGPL-2.1.txt`, `tools/spartan/LICENSE-SpartanWeaponry`, `tools/tinkers/LICENSE-TinkersConstruct`, root `LICENSE`).

### RES-004: Stale and untranslated lang keys
- **Severity:** Informational | **Status:** Static
- `en_us` is complete. The 7 other locales carry 1,192–1,545 of 2,690 keys: everything new since 1.12.2 (raw ores, deepslate ores, gadgets renamed, Spartan, Tinkers, M9, JEI text) falls back to English. They also keep 48–49 keys for removed content (Metallurgy copper, the wiki, TiC `molten_*`, iron/gold nuggets, etc.), plus `message.metallurgy.water_damage_death` (PAR-007).
- **Fix (optional):** remove dead keys in the generator. Translations need contributors.
