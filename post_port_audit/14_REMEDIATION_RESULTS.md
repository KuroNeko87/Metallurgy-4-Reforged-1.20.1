# 14: Remediation results

Approved by KuroNeko87 on 2 December 2026:
- all phases;
- WG-003: port the fortress rule;
- PAR-001: apply equipment when the mob is spawned;
- BLD-006: issue tracker `https://github.com/KuroNeko87` (the repository isn't uploaded yet).

Decision 1 (alloy tier tooltip) wasn't answered. It was implemented as 1.12.2 parity, following the spec rule "do not sacrifice original functionality". Reverting it means restoring one line in `MetalItem.appendHoverText`.

**Verification status of the changes**

The changes are **not compiled or run here**. This environment has no Minecraft/Forge artefacts; the Forge and Mojang hosts are blocked. What *was* checked:
- every Java file parses (`javac`, parse stage);
- the regenerated resources pass `tools/validate_data.py` with 0 problems;
- the same validator reports exactly the 102 RES-001 files on the pre-fix tree.

Compilation and every behaviour below have to be confirmed by KuroNeko87's `gradlew build` and the test list at the end.

## 1. Results per finding

### Mandatory (Phases 0–1)

| ID | Outcome | What changed |
|---|---|---|
| BLD-001 | Fixed | `build.gradle`: Spartan Weaponry, Mantle and Tinkers are `compileOnly`. They're loaded at runtime only with `-PwithIntegrations` |
| RES-001 | Fixed | `tools/generate_assets.py` `conv_ingredient`: a 1.12.2 `item + data` flattening map (`stonebrick:0` → `stone_bricks`, `:3` → `chiseled_stone_bricks`). It raises on any unmapped metadata. 102 recipes regenerated |
| CQ-001 | Fixed (validator part) | New `tools/validate_data.py` + bundled `tools/vanilla_1_20.json`. The generator now ends by running it and fails on problems. No GameTests were added (they need a compile environment) |
| PER-001 | Fixed | `SublimationChamberBlockEntity`: a pipe/hopper handler (`ChamberItemHandler`) accepts at most one batch of metal. When the effect ends, only one batch is consumed (`shrink`), not the whole slot. Bug fix relative to 1.12.2, noted in PORTING.md |
| BLD-002 | Fixed | The jar gets `META-INF/LICENSE`, `META-INF/NOTICE.txt` (new file at the project root) and `META-INF/licenses/` (Dynamic Raw Ores LGPL-2.1, Spartan Weaponry Apache-2.0, Tinkers' Construct MIT) |
| PAR-001 | Fixed | New `misc/MobEquipmentHandler`: `EntityJoinLevelEvent` with `!loadedFromDisk()`, so it runs only when a mob is spawned, after vanilla's own equipment, as in 1.12.2. Chance 0/5/10/15% by difficulty. Empty armour slots get one random metal's armour, and an empty main hand gets its axe (25%) or sword (75%). Config `[mob_equipment] mobs` and `metal_blacklist` in `metallurgy-common.toml` |
| PAR-002 | Fixed | 49 recipes `data/metallurgy/recipes/dust/midasium_to_gold_<metal>.json` (midasium dust + metal dust → 2 gold dust). The never-working 1.12.2 bucket recipes stay out |
| PAR-003 | Fixed | `MoltenMetals` registers `metallurgy:molten_thermite` (colour 0xC44205, temperature 4000, only with Tinkers). `tools/tinkers.py` adds the smeltery fuel (50 mB, 100 ticks, 4000°, rate 40) and thermite dust melting (1000 mB at 400°, the 1.12.2 values). The Thermal magmatic-dynamo fuel was **not** added: its 1.20.1 recipe format couldn't be verified from source |
| BLD-003/004 | Fixed | `minecraft [1.20.1,1.20.2)`, `forge [47.3,)`, `spartanweaponry [3.2,4)`, `tconstruct [3.11,4)` |
| BLD-006 | Fixed | `issueTrackerURL` and the new `displayURL` come from `gradle.properties` (`mod_issue_tracker`, `mod_display_url` = `https://github.com/KuroNeko87`). The description links the original repository. **Update both properties once the repository exists** (e.g. `…/issues`) |
| CQ-002 | Fixed | PORTING.md status, build notes, generator commit, credits and the known-gaps list are updated |
| CS-001, CMP-001, CMP-002 | **Open: KuroNeko87 must test** | See §3 |

### Recommended (Phase 2)

| ID | Outcome | What changed |
|---|---|---|
| CS-004 | Fixed | New `KrikSyncPacket` (server → client) sent at login, respawn and dimension change. Network protocol version "1" → "2" |
| PER-002 | Fixed | `FueledMachineBlockEntity`: the DOWN face exposes the fuel slot too, and empty buckets can be pulled from it (vanilla furnace behaviour) |
| PAR-007 | Fixed | Damage type `metallurgy:water_damage` (in `#minecraft:bypasses_armor`), used by `IgnatiusArmorEffect`. The 1.12.2 text moved to `death.attack.metallurgy.water_damage` in all 8 languages |
| PAR-004 | Fixed | `MetalOreBlock.animateTick`: metal-coloured dust particles on the exposed faces of ores with harvest level ≥ 2. New client config `metallurgy-client.toml` → `ore_particles` |
| PAR-005 | Fixed | New `client/MetalTooltipBorders` (`RenderTooltipEvent.Color`) for every Metallurgy material, block, ore, tool, armour piece and Spartan weapon. `metallurgy-client.toml` → `metal_colored_tooltip_borders` |
| PAR-006 | Fixed (1.12.2 parity, see above) | `MetalItem.tier`: an alloy's tier is the max ore tier of its two alloyer ingredients, or 1 with a vanilla ingredient. It's read from the alloying recipes and cached per recipe manager (rebuilt after `/reload`). Stale TODO removed |
| CS-003 | Fixed | `MetalTooltips` no longer imports `Screen`. Client setup installs the Shift/Ctrl suppliers; on a server they return false |
| API-003 | Fixed | `MaterialLoader`: null values in an override are ignored with a warning, and an override that breaks one metal falls back to that metal's bundled stats with an error naming the file. Javadoc and PORTING.md explain that mining tiers are tag-driven |
| RES-002 | **Not fixable here** | The audit's suggested fix was wrong (correction in 04): Spartan Weaponry logs the message for its own models too |
| WG-003 | Fixed | New placement modifier `metallurgy:near_structure` (`world/NearStructureFilter`, `world/ModPlacements`). It passes when a structure start lies within `max_distance` blocks of the chunk corner. It reads only starts in already generated neighbour chunks, so it never loads chunks. New placed feature `ore_sanguinite_fortress` adds 7 attempts within 90 blocks of a fortress. With the existing 3 that makes 10, the 1.12.2 COMMON rate |

### Optional (Phase 3)

| ID | Outcome | What changed |
|---|---|---|
| API-001 | Fixed | `event.addListener(optional::invalidate)` |
| PER-003 | Fixed | `PlayerEvent.Clone` copies the Krik level (`reviveCaps` / `invalidateCaps` pattern) |
| CS-002 | Fixed | New `machine/MachineTickers` holds the client tickers set by client setup. The common blocks no longer reference `client.MachineClient` |
| CS-005 | Fixed | New `ServerSettingsPacket` at login: a remote server's disabled effects override the local roster (cleared on logout; ignored in single player / LAN host), plus a materials fingerprint. A mismatch shows a yellow chat warning (`message.metallurgy.materials_mismatch`) |
| PRF-002 | Fixed | New `util/EntityData.peek` reads Forge's `persistentData` field without creating it (reflection, falling back to `getPersistentData()` if it fails). It's used by the per-tick reads in `GadgetEvents`, `GauntletItem.tickPunched` and `SanguiniteArmorEffect.corpseTick` |
| PRF-003 + PER-004 | Fixed | `PhosphorusLampData` indexes lamps by chunk and only scans chunks in range. Positions without a lamp block are dropped. The save format is unchanged |
| PRF-005 | Fixed | Alloyer and crusher re-check their last recipe before searching (the cache is dropped when `/reload` replaces it) |
| API-002 | Fixed | Burn times above 32,767 ticks are scaled before the 16-bit menu sync |
| CQ-003 | Fixed | Inline fully qualified names replaced by imports in 34 files (scripted, with collision checks). The few that remain are `java.util.function` types and `net.minecraft.ChatFormatting` |
| CQ-004 | Fixed | `ModMetals.init` fails fast, with the metal name, if a named metal field is left empty |
| CQ-005 | Fixed | The generator docstring and PORTING.md record 1.12.2 commit `ef94cb94…` |
| RES-004 | Fixed | The generator drops lang keys of removed content (Metallurgy copper, wiki, TiC 2 fluids, iron/gold nuggets…) in all 8 languages |
| BLD-005 | **Not changed** | Removing `org.gradle.java.home` would break your build, because your machine relies on it. The comment now explains how to move it to `%USERPROFILE%\.gradle\gradle.properties` |

### Measure first (Phase 4)

| ID | Outcome |
|---|---|
| PAR-009 | Done statically. A script compared every numeric literal in the 94 effect classes that exist in both versions. All differences are particle parameters, documented changes, or equivalent expressions (e.g. `0.1 * 0.25` = `0.025`, level event 2005 → 1505). One real undocumented deviation was found and fixed: **Vulcanite weapon**. 1.12.2 starts a 2.5 s fuse when primed, and the blast grows as the fuse burns down (0.32 → 1.42). The port had no fuse (always the full blast) and a 5 s cooldown after every blast. The 1.12.2 behaviour is restored |
| WG-001, PRF-001, PRF-004 | Open: need in-game measurement (§3, T-09) |

### Not done (as recommended)
PAR-008 retrogen, CMP-004 extra integrations, REG-001.

## 2. New and changed files (summary)

- **New Java:**
  - `misc/MobEquipmentHandler`
  - `config/ClientConfig`
  - `client/MetalTooltipBorders`
  - `machine/MachineTickers`
  - `network/KrikSyncPacket`, `network/ServerSettingsPacket`
  - `util/EntityData`
  - `world/NearStructureFilter`, `world/ModPlacements`
- **Changed Java:** 49 files (logic changes listed above; the rest are import clean-ups).
- **Data:**
  - 102 fixed recipes and 49 new recipes;
  - molten thermite assets, tags and recipes;
  - the damage type and its tag;
  - the sanguinite fortress placement;
  - the cleaned lang files.
- **Build:** `build.gradle`, `gradle.properties`, `mods.toml`, `NOTICE.txt`.
- **Tools:** `generate_assets.py`, `worldgen.py`, `tinkers.py`, `validate_data.py`, `vanilla_1_20.json`.
- **Compatibility:** world saves stay compatible (same lamp data format, same capability tags). The network protocol is now version 2, so the client and server need the same build, as before.

## 3. What KuroNeko87 needs to run

1. `gradlew build`: **compile check** (nothing here could compile). Send me any errors.
2. `gradlew runClient` (no integrations):
   - **T-03** new world: check JEI and the creative tabs.
   - **T-04** grep `latest.log` for `Parsing error`: expect 0.
   - Craft a large brick and an engraved block (RES-001).
   - Hover a steel ingot (Tier 1) and a tartarite ingot (Tier 6).
   - Look at a tier-2+ ore for particles.
   - Check the coloured tooltip borders.
   - On hard difficulty, `/summon zombie` about 30 times: roughly 4–5 should wear one metal set (PAR-001).
3. `gradlew runClient -PwithIntegrations`:
   - Smeltery fuelled with molten thermite (melt thermite dust first) melts a tartarite ingot.
   - Check the Spartan weapons still work.
4. `gradlew runServer` with and without `-PwithIntegrations` (**T-01/T-02**, the CS-001 checklist in 06), then connect a client:
   - Set Krik level 3, relog: the HUD shows 3.
   - Die: it's still 3.
5. **T-10:** a pipe (any mod) or hopper chain pushing a stack of metal blocks into the sublimation chamber: only the recipe amount goes in, and nothing is lost when the effect ends. Lava buckets via hopper into an alloyer: empty buckets come out of the bottom.
6. Nether: find a fortress. Sanguinite should be noticeably more common within about 90 blocks of it (WG-003).
7. **T-07:** M9 recipes with Mekanism, Thermal, Create and IE (still untested, CMP-001).
