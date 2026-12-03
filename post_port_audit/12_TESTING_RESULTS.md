# 12: Testing results

## 1. What this environment can and can't do

The audit ran in a Linux cloud workspace that:
- **can** read the source, the 1.12.2 reference, the built jar and the logs/config files staged from KuroNeko87's machine, and run Python validators and a Java *parser*;
- **cannot** run Minecraft, Gradle with ForgeGradle, a dedicated server or GameTests (no game runtime, and the network is limited to package registries).

So, as the spec requires, **no runtime test was performed by the auditor.** Every "Runtime" status in these reports comes from one of two sources:
1. **Log evidence** from KuroNeko87's dev client: `run/logs/latest.log` and `debug.log` of 29 Nov 2026, 00:34–00:48, Forge 47.3.0, with JEI 15.20.0.130, Spartan Weaponry 3.2.1, Tinkers' Construct 3.11.2.166 and Mantle 1.11.97, the M8 build; plus `2026-11-29-1.log.gz`.
2. **KuroNeko87's manual in-game testing** reported during the milestones (M1–M7 confirmed; specific bug reports fixed along the way).

## 2. Log analysis (`latest.log`, M8 build)

| Item | Result |
|---|---|
| Mod loading | Successful; no mod-loading errors or missing-dependency screens |
| ERROR lines | 2,868 in total = 102 recipe parse errors (**RES-001**) + 2,766 Spartan "Couldn't resolve Coating textures" (**RES-002**). Nothing else |
| WARN (1,550 total) | 1,449 registry ID-shift warnings (item 694, block 464, fluid 220, sound 32, mob_effect 24, entity 15). These are expected when a dev world is reopened after content was added. The rest: Tinkers/Mantle config auto-corrections (their own files), FML language-provider notices, JEI "Operator Utilities" tab empty (vanilla), and 2 sprite warnings for small Metallurgy textures (`block/lamp_white` 8×8, `item/gadgets/metal_detector_led2` 4×4 limit mipmapping; harmless, Informational) |
| Tinkers | 112 materials and 218 dynamic modifiers loaded, no material/modifier parse errors |
| World | Single-player world created/joined successfully |
| Missing models/textures | None reported (consistent with the static validator) |

Limit: this log predates **M9** (the build that added `recipes/compat/*`). M9 data has been statically validated but never loaded by a game. Without Mekanism/Thermal/Create/IE installed, those recipes are skipped by their `mod_loaded` conditions anyway.

## 3. Coverage table (spec §14)

| Test area | Status | Evidence / gap |
|---|---|---|
| Client startup | Runtime | latest.log |
| Dedicated server startup | **Not tested** | CS-001 |
| Multiplayer synchronisation | **Not tested** | CS-001, CS-004 |
| Block placement / destruction, inventories | Runtime (manual, M1–M5) | User confirmations |
| Crafting / smelting / machine recipes | Runtime (partial) | M1–M3 confirmed. RES-001 found in the log. Midasium recipes missing (PAR-002) |
| Effects (armour/tools) | Runtime (manual, M4) | Several effect bugs were reported and fixed (Inolashite, Amordrine, Krik HUD) |
| Gadgets, entities, fluids | Runtime (manual, M5) | Tar bucket tint fixed after a report |
| Advancements, JEI | Runtime (manual, M6) | JEI screenshot |
| Spartan Weaponry integration | Runtime (manual, M7) | "worked wonderfully" |
| Tinkers integration | Runtime (load only) | Data loads cleanly. Smeltery, casting, tool building and the 3 code traits are not confirmed in play |
| M9 machine recipes | **Not tested** | CMP-001 |
| Running without optional mods | **Not tested since M7** | BLD-001, CMP-002 |
| World generation | Runtime (manual, M2) | Density not measured (WG-001) |
| Save / reload | Informal only | No targeted test of machine state or effect data (07) |
| Resource reload (F3+T) | Not tested | |
| Datapack reload (`/reload`) | Not tested | Custom recipe types and the loot modifier should survive `/reload` |
| Configuration changes | Not tested | Effect roster toggles, common config values |
| Performance | Not tested | No profiler data (09) |
| Effect numeric parity (93 classes) | Spot-checked | PAR-009 |

## 4. Static checks that were performed

- JSON validity and cross-references for 9,559 resource files (04 §1).
- Recipe IDs against vanilla 1.20 items, and optional-mod condition guards.
- A 1.12.2 → 1.20.1 registry-name mapping (03).
- Class-by-class review of the networking, capability, machines, gadgets' persistent data, worldgen data, side separation and build files.
- Comparison of every 1.12.2 config option and handler with its port (01, PAR-010).
- An alloy tier comparison computed from materials.json and the alloy recipes (PAR-006).
- Java syntax parse of the changed sources (compilation itself was done by KuroNeko87's Gradle build).

## 5. Proposed test plan (to run on KuroNeko87's machine)

These are ordered by value. T-01 to T-04 should run **before** any remediation, to give a baseline, and again after.

| ID | Test | How | Covers |
|---|---|---|---|
| T-01 | Dedicated server, no optional mods | `gradlew runServer` (after BLD-001: no flag), connect a client, run the CS-001 checklist | CS-001/002/003 |
| T-02 | Dedicated server with Tinkers + Spartan | same, `-PwithIntegrations` | CS-006, integrations |
| T-03 | Client without optional mods | `gradlew runClient`, new world, open creative tabs and JEI | BLD-001, CMP-002 |
| T-04 | Log-clean startup | grep `latest.log` for `ERROR` and `Parsing error`. Target: 0 Metallurgy errors | RES-001, RES-002 |
| T-05 | Save/reload | run each machine mid-process, set Krik level 3, quit and reload, check that the state is kept | 07, CS-004 |
| T-06 | `/reload` | after `/reload`: machine recipes still work, tool-effect drops still apply | recipes, GLM |
| T-07 | M9 per mod | add each of Mekanism / Thermal / Create / IE as `runtimeOnly`, check the log and JEI | CMP-001 |
| T-08 | Tinkers gameplay | smeltery: melt a Metallurgy ore and ingot, alloy in the smeltery, cast, build a tool with a Metallurgy head, check that the life steal / king's dice / duplication traits trigger | M8 |
| T-09 | Worldgen density | fixed seed, sample chunks, count ores, Spark chunk-gen timing | WG-001 |
| T-10 | Automation | pipe/hopper into the sublimation chamber; lava buckets into the alloyer | PER-001, PER-002 |

GameTests that could be added in a separate `src/gametest` source set, without touching production logic:
- recipe presence for all 102 RES-001 IDs;
- sublimation chamber insertion via `IItemHandler` (PER-001);
- mob equipment distribution after PAR-001;
- alloyer and crusher round trip with fuel.
