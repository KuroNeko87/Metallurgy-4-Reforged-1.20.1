# Post-port technical audit: Metallurgy 4: Reforged, 1.12.2 → 1.20.1 Forge

Audit date: 2 December 2026
Audited build: `metallurgy_reforged-1.20.1-2.0.0-alpha.1.jar` (built after M9), source tree at `C:\Modding\Minecraft\Metallurgy`
Functional reference: Davoleo/Metallurgy-4-Reforged, 1.12.2 branch (GPL-3.0)

No production code, data or assets were changed during the audit itself. After KuroNeko87 approved the roadmap, the fixes were made; 14_REMEDIATION_RESULTS.md records them.

| File | Contents |
|---|---|
| 00_EXECUTIVE_SUMMARY.md | Overall verdict, counts by severity, top risks |
| 01_FUNCTIONAL_PARITY_MATRIX.md | Every major 1.12.2 feature → 1.20.1 status; PAR-* findings |
| 02_API_MIGRATION_AUDIT.md | Forge/MC API replacements; API-* findings |
| 03_REGISTRY_AND_CONTENT_AUDIT.md | Registry names, flattening, obtainability; REG-* findings |
| 04_RESOURCES_AND_DATA_AUDIT.md | JSON, recipes, loot, lang, textures, licences in assets; RES-* findings |
| 05_WORLD_GENERATION_AUDIT.md | Ores, tar lakes, biome modifiers; WG-* findings |
| 06_CLIENT_SERVER_AUDIT.md | Side separation, networking, sync; CS-* findings |
| 07_PERSISTENCE_AND_DATA_INTEGRITY.md | NBT, capabilities, block entities, item loss; PER-* findings |
| 08_MOD_COMPATIBILITY_AUDIT.md | JEI, Spartan, Tinkers, M9 mods, unported 1.12.2 integrations; CMP-* findings |
| 09_PERFORMANCE_AND_MEMORY_AUDIT.md | Tick handlers, scans, worldgen load; PRF-* findings |
| 10_CODE_QUALITY_AUDIT.md | Maintainability, TODOs, tests; CQ-* findings |
| 11_BUILD_AND_DEPENDENCY_AUDIT.md | Gradle, mods.toml, jar contents, licences; BLD-* findings |
| 12_TESTING_RESULTS.md | What was and was not tested, log analysis, proposed test plan |
| 13_REMEDIATION_ROADMAP.md | Prioritised fixes, mandatory vs optional (approved 2 Dec 2026) |
| 14_REMEDIATION_RESULTS.md | What was changed for each finding, what still needs testing on KuroNeko87's machine |

Each finding appears once, in the report that owns it. Other reports refer to it by ID.

Verification status values (from the audit spec): **Runtime** = confirmed through runtime testing (log evidence or the user's in-game testing), **Static** = confirmed through static analysis, **Probable** = probable but requires testing, **Unverified**, **N/A** = not applicable.
