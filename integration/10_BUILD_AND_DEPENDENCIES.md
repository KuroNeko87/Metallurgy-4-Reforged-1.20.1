# Build and dependencies

- `farmers_delight_file=7596353` and `lso_file=7466352` in `gradle.properties` (CurseMaven file ids).
- FD: `compileOnly`; FD and LSO are added to the dev runtime only with `-PwithIntegrations` (same as Spartan/Tinkers).
- No mandatory dependency was added to `mods.toml`.
- LSO declares Curios as optional; if the LSO dev runtime fails without Curios, add Curios to the `withIntegrations` block.
