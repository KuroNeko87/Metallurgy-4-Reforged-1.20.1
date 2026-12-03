# Integration overview

Optional integrations added to Metallurgy 4: Reforged (1.20.1 Forge) in this pass:

| Integration | Kind | Code | Data | Required? |
|---|---|---|---|---|
| JEI | client plugin (existing, extended) | `integration/jei/*` | lang keys | no |
| Farmer's Delight | 10 knives + heat sources | `integration/farmersdelight/*` | tags, recipes, models, textures | no |
| Legendary Survival Overhaul | temperature data | none | `data/metallurgy/legendarysurvivaloverhaul/**` | no |
| Ponder | excluded by maintainer | — | — | — |
| Epic Fight | excluded by maintainer | — | — | — |
| Better Combat | excluded by maintainer | — | — | — |

Exclusions, in Eric's words: "Ignore the epic fight compat, I dont think combat overhaul needs compat either" and
"ponder not needed either".

The plan and every balance decision are in `INTEGRATION_ROADMAP.md`; all `[P]` items were approved with their defaults.

**Testing status:** these files were checked by a parse-only `javac` pass and by `tools/validate_data.py`.
They have **not** been compiled against Forge or run in game. See `13_TEST_PLAN.md`.
