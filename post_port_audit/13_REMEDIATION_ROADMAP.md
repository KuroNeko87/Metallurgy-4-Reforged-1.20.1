# 13: Remediation roadmap

**Status: approved by KuroNeko87 on 2 Dec 2026 (all phases; WG-003 "port the rule"; PAR-001 "when the mob is spawned"; issue tracker https://github.com/KuroNeko87). Implemented; see 14_REMEDIATION_RESULTS.md.**

"Mandatory" means a defect, a loss of original functionality, a licence obligation, or a test that has to pass before calling the port release-ready. "Optional" means improvements, modernisation, or low-impact parity that KuroNeko87 may choose to skip. Effort: S = under an hour, M = a few hours, L = a day or more (including testing).

## Phase 0: Test baseline (mandatory, no gameplay code)

Do these first, so later fixes can be judged against a known state.

| # | Item | Type | Effort | Notes |
|---|---|---|---|---|
| 0.1 | **BLD-001**: optional mods become `compileOnly`, with runtime only behind `-PwithIntegrations` | build change | S | Needed for T-01/T-03 to mean anything |
| 0.2 | T-01 / T-02: dedicated server with and without integrations (**CS-001**, covers CS-002/003/006) | test | M | Anything found here becomes a new Critical/High item at the top of Phase 1 |
| 0.3 | T-03: client without integrations (**CMP-002**) | test | S | |
| 0.4 | T-07: M9 recipes with each mod (**CMP-001**) | test | M | Fix any parse errors in `tools/machines_compat.py` |
| 0.5 | T-04 log baseline, T-05 save/reload, T-06 `/reload` | test | S | |

## Phase 1: Mandatory corrections

| Order | ID | Severity | Fix | Effort | Depends on |
|---|---|---|---|---|---|
| 1 | **RES-001** | High | Flatten `item + data` in `conv_ingredient` (stonebrick 0 → `stone_bricks`, 3 → `chiseled_stone_bricks`), fail on unmapped metadata, regenerate | S | – |
| 2 | **CQ-001** (validator part) | Low | `tools/validate_data.py` run by the generator (unknown vanilla IDs, missing models/loot, duplicate recipe IDs) | M | 1 (so it passes) |
| 3 | **PER-001** | Medium | Sublimation chamber: limit the metal slot to the recipe amount for automation, and consume only the recipe amount. Note it in PORTING.md as a bug fix relative to 1.12.2 | S | – |
| 4 | **BLD-002** | Medium | Ship `LICENSE` + third-party licences + NOTICE in `META-INF/` | S | – |
| 5 | **PAR-001** | High | Port mob spawn equipment (`MobSpawnEvent.FinalizeSpawn`, 0/5/10/15% by difficulty, zombie/skeleton/wither skeleton/stray/husk by default, metal blacklist) + 2 config entries | M | – |
| 6 | **PAR-002** | Medium | Generate the 49 midasium + metal dust → 2 gold dust recipes | S | 1 (same converter) |
| 7 | **PAR-003** | Medium | Molten thermite fluid (only with Tinkers) + smeltery fuel + thermite dust melting | M | – |
| 8 | **BLD-003**, **BLD-004**, **BLD-006** | Low | `mods.toml` ranges `[1.20.1,1.20.2)`, `forge [47.3,)`, `tconstruct [3.11,4)`, `spartanweaponry [3.2,4)`; issue tracker URL | S | – |
| 9 | **CQ-002** | Low | Bring PORTING.md up to date, including the accepted known gaps | S | after the decisions below |
| 10 | Re-run Phase 0 tests + T-08, T-10 | test | | M | all of the above |

## Phase 2: Recommended (parity and correctness, lower impact)

| ID | Severity | Fix | Effort |
|---|---|---|---|
| CS-004 | Low | Sync the Krik level to the client on login/respawn/dimension change | S |
| PER-002 | Low | Allow extracting empty buckets from the fuel slot (DOWN face), like the vanilla furnace | S |
| PAR-007 | Low | `metallurgy:water_damage` damage type with the original death message | S |
| PAR-004 | Low | Ore particles + client toggle | S |
| PAR-005 | Low | Metal-coloured tooltip borders + client toggle | S |
| PAR-006 | Low | Alloy tier tooltip, **decision needed** (below) | S |
| CS-003 | Low | Side-safe modifier-key check in `MetalTooltips` | S |
| API-003 | Low | Clear error for a broken `materials.json` override; document that mining tiers are tag-driven | S |
| RES-002 | Low | ~~Add the `coating` texture~~: not possible, the message is Spartan Weaponry's own (see 04, correction) | – |
| WG-003 | Low | Sanguinite near fortresses, **decision needed** | M–L |

## Phase 3: Optional improvements

| ID | Fix | Effort |
|---|---|---|
| API-001 | `event.addListener(optional::invalidate)` | S |
| CS-002 | Explicit dist guard for the client machine ticker | S |
| CS-005 | SERVER-synced effect roster / materials hash check | M |
| PRF-002 | Transient gadget flags out of `getPersistentData()` | S–M |
| PRF-003 + PER-004 | Chunk-indexed lamp registry that checks the lamp still exists | S |
| PRF-005 | Cache the last machine recipe | S |
| PER-003 | Keep the Krik level across death | S |
| CQ-003, CQ-004, CQ-005 | Imports, fail-fast metal fields, record the 1.12.2 commit used by the generator | S |
| BLD-005 | Move the JDK path to the user-level gradle.properties | S |
| API-002 | Scaled burn-time sync | S |
| RES-004 | Remove dead lang keys | S |

## Phase 4: Measure first, then decide

| ID | Measurement | Act if |
|---|---|---|
| WG-001 | T-09 ore counts + chunk-gen timing | Density clearly above 1.12.2 or chunk gen > +20% |
| PRF-001 | Spark, 300-mob farm | `metallurgy` above about 2% of tick time |
| PRF-004 | FPS with goggles in a dense redstone build | Noticeable drop |
| PAR-009 | Scripted diff of numeric literals in the 93 effect class pairs | Any unexplained difference |

## Not recommended

| ID | Reason |
|---|---|
| PAR-008 (retrogen) | Complex, its own world-corruption risk, and little value for a new 1.20.1 port. Document instead |
| CMP-004 (EnderIO, IF, ProjectE, Chisel, CraftTweaker, Silent's Gems) | Not needed for core gameplay. Each can be added later as data-only, optional recipes |
| REG-001 | 1.12.2 worlds can't be upgraded. Nothing to remap |

## Decisions needed from KuroNeko87

1. **PAR-006:** should the alloy "Tier" tooltip match 1.12.2 (max ore tier of the ingredients: steel 1, tartarite 6) or keep the current tool-tier values (steel 3, tartarite 7)?
2. **WG-003:** implement the 1.12.2 "sanguinite near fortresses" rule (a custom placement modifier), or accept flat Nether-wide sanguinite and document it?
3. **PAR-001:** apply mob equipment only to natural/spawner/summon spawns (`FinalizeSpawn`, recommended), or also on chunk reload like 1.12.2 (`EntityJoinLevelEvent`; fills empty slots only)?
4. **PER-001:** OK to fix the chamber item loss even though 1.12.2 had the same bug? (Recommended: yes.)
5. **BLD-006:** which URL should the issue tracker point to?
6. **Scope:** approve Phase 0 + Phase 1, and pick any of Phases 2–3.
