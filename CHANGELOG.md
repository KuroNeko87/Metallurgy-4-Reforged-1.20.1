# Changelog

## 2.0.0-beta.1 (Minecraft 1.20.1, Forge 47.3+)

First public beta of the unofficial 1.20.1 port of Metallurgy 4: Reforged. **Back up your worlds.**

### Content (ported from 1.12.2)
- All 49 metals: ingots, dusts, nuggets, ores (with deepslate, nether and end variants), raw ores, decorative blocks, tools and armor.
- Machines: alloyer, crusher, sublimation chamber. Their recipes are datapack-driven (`metallurgy:alloying`, `crushing`, `sublimation`).
- Every armor, tool and weapon set effect, including the Tartarite paragon.
- Gadgets: shields, bucklers, gauntlet, brass knuckles, electrum magnet, metal detector, Etherium goggles, V.T.N.T., roads, the phosphorus lamp, liquid tar.
- All 65 advancements. Mobs can spawn wearing Metallurgy gear.
- Translations in 8 languages.

### Optional integrations
- **JEI**: categories for all three machines, info pages, click areas and the "+" transfer button, processing-time tooltips, Tartarite Paragon recipes, anvil repair pages.
- **Spartan Weaponry**: 24 weapon types for every Metallurgy metal it doesn't already cover. These weapons carry the metal's weapon effects.
- **Tinkers' Construct**: molten metals, smeltery melting, casting and alloying, and 35 tool materials with traits.
- **Farmer's Delight**: 10 metal knives. A lit alloyer or crusher heats cooking pots and skillets.
- **Legendary Survival Overhaul**: lit machines give off heat, thermite and infused ignatius work as heater fuel, and themed armor resists heat or cold.
- **Machine recipes**: Mekanism, Thermal Expansion, Create, Immersive Engineering.

### Differences from 1.12.2
See `PORTING.md` for the full list. Highlights:
- Ores drop raw ores.
- Copper uses vanilla copper.
- Harvest tiers 5–7 are new.
- No retrogen.
- Several 1.12.2 bugs are fixed and documented.

### Known issues
- Spartan Weaponry logs "Couldn't resolve Coating textures" for every weapon, including its own. This message comes from Spartan Weaponry, not Metallurgy.
