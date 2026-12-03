# 00: Executive summary

**Project:** Metallurgy 4: Reforged, unofficial port from 1.12.2 to Minecraft 1.20.1 / Forge 47.3.0 (`metallurgy_reforged-1.20.1-2.0.0-alpha.1`, milestones M1–M9)
**Reference:** Davoleo/Metallurgy-4-Reforged, 1.12.2 (GPL-3.0)
**Audit date:** 2 December 2026
**Production code modified during the audit:** none

## Verdict

The port is **functionally close to the original and structurally sound for 1.20.1**:
- every 1.12.2 block and item is accounted for;
- the 93 effects, machines, gadgets, advancements, JEI, worldgen, Spartan Weaponry and Tinkers' Construct are ported;
- the Forge 1.20.1 APIs are used in the expected ways;
- optional integrations are guarded;
- no new mandatory dependency was added.

It is **not release-ready yet**, for four reasons:
1. **One confirmed data defect:** 102 decorative-block recipes fail to load, so large bricks and engraved blocks can't be crafted (RES-001).
2. **Two notable pieces of original functionality are missing:** mobs no longer spawn with Metallurgy gear (PAR-001), and two smaller recipe/fluid features are absent (PAR-002, PAR-003).
3. **One item-loss bug** in the sublimation chamber with pipes (PER-001). It was inherited from 1.12.2.
4. **Important configurations have never been run:**
   - a dedicated server (CS-001);
   - a game without Tinkers/Spartan, which is hidden by the build setup (BLD-001 / CMP-002);
   - the M9 machine recipes with their target mods (CMP-001).

No Critical findings: nothing found crashes, corrupts saves or opens an exploit. That conclusion is limited by the untested dedicated-server case. If CS-001 fails, the result goes straight to Critical.

## Findings by severity

| Severity | Count | IDs |
|---|---|---|
| Critical | 0 | – |
| High | 2 | RES-001, PAR-001 |
| Medium | 9 | PAR-002, PAR-003, PER-001, CS-001, CMP-001, CMP-002, BLD-001, BLD-002, WG-001 |
| Low | 26 | PAR-004/005/006/007/008, API-001/002/003, CS-002/003/004/005, PER-002, PRF-001/002/003/005, WG-003, CQ-001/002, BLD-003/004/005/006, RES-002, CMP-003 |
| Informational | 13 | PAR-009, PAR-010, REG-001, RES-004, WG-002, CS-006, PER-003, PER-004, PRF-004, CMP-004, CQ-003/004/005 |

## How findings were verified

| Status | Findings |
|---|---|
| Confirmed through runtime testing (KuroNeko87's 29 Nov log) | RES-001, RES-002 |
| Confirmed through static analysis | most findings (source review against 1.12.2, jar and JSON validation) |
| Probable but requires testing | CS-002, CS-003, CMP-002, WG-001, PRF-001, PRF-004 |
| Unverified | CS-001, CMP-001, PAR-009 |

**The auditor could not run the game.** All runtime evidence comes from KuroNeko87's logs and his milestone testing (12_TESTING_RESULTS).

## Top risks

1. **Dedicated server (CS-001).** It has never been started. There are no definite side violations, but three "safe by convention" spots need it confirmed.
2. **Content that can't be obtained (RES-001).** A one-line generator bug. It's runtime-confirmed and simple to fix.
3. **Missing original gameplay (PAR-001).** Equipped mobs were a default-on 1.12.2 feature and the main way the effects showed up on enemies.
4. **Item loss (PER-001)** with pipes into the sublimation chamber.
5. **Licence texts missing from the jar (BLD-002)** for GPL-3 and the LGPL/Apache/MIT-derived textures. The attribution exists, but the texts don't ship.

## Intentional changes (not defects)

These are documented in PORTING.md and confirmed by KuroNeko87 during the port:
- raw-ore drops with Dynamic Raw Ores textures;
- vanilla copper;
- iron/gold dust;
- deepslate ores;
- XP stored in machines;
- the sublimation chamber keeps the effect amplifier;
- loot-modifier-based block effects;
- several 1.12.2 bug fixes (Midasium looting, Prometheum hoe, counters that never reset, tar cooling);
- data-driven worldgen in place of the worldgen config;
- the wiki and duplication token removed.

## Recommended next step

Approve **Phase 0** (test baseline, including the `compileOnly` build change) and **Phase 1** (the RES-001, PER-001, BLD-002, PAR-001/002/003 fixes and metadata) from 13_REMEDIATION_ROADMAP.md, and answer the six decisions listed there. Nothing will be changed until then.
