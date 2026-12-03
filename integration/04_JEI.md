# JEI

Changes to `integration/jei`:

- **Click areas**: alloyer progress bar (40,64 7x33) and crusher progress arrow (60,45 21x18) open the recipe category.
- **Transfer (+) button**: alloying (2 input slots) and crushing (1 input slot) move items from the player inventory.
- **Processing tooltip**: hovering the arrow in the alloying/crushing category shows the time
  (`FueledMachineBlockEntity.TOTAL_PROCESS_TIME`) and each fuel's speed boost (`FuelItem.getMachineSpeedBoost()`); nothing hard-coded.
  The sublimation category does not show it (different machine timing).
- **Tartarite Paragon**: example crafting recipes (one per tartarite item x absorbable metal), built from the same rules as
  `TartariteParagonRecipe`; hidden when the tartarite effect is disabled in the config. Display only; crafting still goes through the special recipe.
- **Anvil repair**: one JEI anvil page per metal listing every tool/armour piece (and Farmer's Delight knife) with its ingot.

New lang keys: `jei.metallurgy.process_time`, `jei.metallurgy.fuel_speed` (in `tools/gadgets.py`, generated into `en_us.json`).
