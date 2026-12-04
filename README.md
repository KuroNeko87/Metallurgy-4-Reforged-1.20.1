# Metallurgy 4: Reforged: 1.20.1 port (unofficial)

Unofficial port of [Metallurgy 4: Reforged](https://github.com/Davoleo/Metallurgy-4-Reforged) to **Minecraft 1.20.1 / Forge 47.3+**.
The original mod is by **Davoleo, ItHurtsLikeHell and PierKnight100**. This port is not affiliated with them, so please report bugs here, not to them.

**Status:** public beta (`2.0.0-beta.1`). Back up your worlds.

The mod adds 49 metals with ores, alloys, tools and armor, plus set effects, three machines (the alloyer, crusher and sublimation chamber) and gadgets. Optional integrations cover JEI, Spartan Weaponry, Tinkers' Construct, Farmer's Delight, Legendary Survival Overhaul, Mekanism, Thermal Expansion, Create and Immersive Engineering.

## Documentation
- [`PORTING.md`](PORTING.md): what was ported, what changed from 1.12.2, and build/asset notes
- [`CHANGELOG.md`](CHANGELOG.md): release notes
- [`INTEGRATION_ROADMAP.md`](INTEGRATION_ROADMAP.md) and [`integration/`](integration/): details of the JEI, Farmer's Delight and LSO integrations

## Building
Requires a Java 17 JDK.
```
gradlew build                          # jar in build/libs/
gradlew runClient                      # dev client, Metallurgy only
gradlew runClient -PwithIntegrations   # dev client with the optional mods
gradlew runServer                      # dedicated server
```
Most JSON assets are generated: `python tools/generate_assets.py <1.12.2 checkout>`. See `PORTING.md`.

## Credits
The 1.20.1 code was written with AI assistance (Anthropic's Claude), directed and play-tested by KuroNeko87. Textures, sounds and design
are the original Metallurgy 4: Reforged team's, plus the third-party textures listed in [`NOTICE.txt`](NOTICE.txt).

## Licence
GPL-3.0, the same as the original (see [`LICENSE`](LICENSE)). Some textures are derived from third-party mods; see [`NOTICE.txt`](NOTICE.txt).
