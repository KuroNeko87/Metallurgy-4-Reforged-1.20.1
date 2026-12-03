# Test plan

Done here (evidence: command output in the session): parse-only `javac` over all sources; `generate_assets.py` + `validate_data.py` (0 problems); visual check of the 10 knife textures.

**Not done** (no Forge/Mojang maven access here): compiling, running the client or server, loading FD/LSO/JEI.

To run on your machine:
1. `gradlew build` — must compile (also covers the earlier audit fixes).
2. `gradlew runClient` — Metallurgy alone: no knives, no errors mentioning farmersdelight/legendarysurvivaloverhaul.
3. `gradlew runClient -PwithIntegrations`:
   - JEI: click the alloyer bar / crusher arrow; use "+" in both machines; hover the arrow in the categories; search a tartarite item (Paragon examples) and an anvil (repair pages).
   - FD: craft a steel knife; cut something on a cutting board; enchant with Backstabbing; put a cooking pot on a lit alloyer.
   - LSO: stand next to a lit alloyer (temperature rises); wear ignatius armour (heat resistance attribute in the tooltip).
4. Dedicated server with FD installed: knives registered on both sides (registry sync).
