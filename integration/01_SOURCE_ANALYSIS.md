# Source analysis

The upstream sources were read from shallow clones; no upstream code was copied.

- **JEI**: `IModPlugin` hooks used: `registerGuiHandlers` (`addRecipeClickArea`), `registerRecipeTransferHandlers`
  (`addRecipeTransferHandler(Class, MenuType, RecipeType, recipeSlotStart, recipeSlotCount, inventorySlotStart, inventorySlotCount)`),
  `IVanillaRecipeFactory.createAnvilRecipe(List, List, List, ResourceLocation)` (@since 15.5.0),
  `IRecipeCategory.getTooltip(ITooltipBuilder, ...)` (@since 15.8.4), `RecipeTypes.CRAFTING` / `RecipeTypes.ANVIL`.
  Metallurgy pins 15.20.0.130, which is newer than every @since used.
- **Farmer's Delight**: `vectorwing.farmersdelight.common.item.KnifeItem(Tier, float, float, Item.Properties)`;
  FD's own knives use `(tier, 0.5F, -2.0F)`. Knife behaviour (Backstabbing category, knockback rule) is keyed on
  `instanceof KnifeItem`; cutting recipes accept the `knife_dig` tool action or `forge:tools/knives`.
  Heat sources: block tag `farmersdelight:heat_sources`, FD checks the `lit` property itself.
- **LSO**: fully data driven through reload listeners. Item files: `temperature`, `heat_resistance`,
  `cold_resistance`, `thermal_resistance` (floats). Block files: list of `{temperature, properties}`.
  Fuel files: `{thermal_type: HEATING|COOLING, duration: int}`. Data for a namespace is used only when that mod is loaded.
