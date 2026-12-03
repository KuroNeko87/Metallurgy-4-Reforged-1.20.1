# Metallurgy content relevant to integrations

- 49 metals (`materials.json`); 36 have tool stats, 38 armour stats.
- 94 metal effect classes (categories ALL, ARMOR, TOOL, WEAPON, HOE, PICKAXE, SWORD).
- Machines: `metallurgy:alloyer`, `metallurgy:crusher` (FACING + LIT, 140 ticks/op, thermite x2, infused ignatius x3),
  `metallurgy:sublimation_chamber` (LIT, own timing).
- Menus: `AlloyerMenu` (slots 0-1 inputs, 2 fuel, 3 output, 4-39 player), `CrusherMenu` (0 input, 1 fuel, 2-4 output, 5-40 player).
- Recipe types: `alloying`, `crushing`, `sublimation`, special crafting `tartarite_paragon`.
- Fuels: `thermite_dust`, `ignatius_fuel` (infused ignatius).
- Pre-existing compat: JEI (3 categories, 12 info pages), Spartan Weaponry, Tinkers' Construct, machine recipes for Mekanism/Thermal/Create/IE.
