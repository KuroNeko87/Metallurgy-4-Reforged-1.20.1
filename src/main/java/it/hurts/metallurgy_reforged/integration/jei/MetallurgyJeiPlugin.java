/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.jei;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.client.AlloyerScreen;
import it.hurts.metallurgy_reforged.client.CrusherScreen;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.integration.ExternalGear;
import it.hurts.metallurgy_reforged.machine.AlloyerBlockEntity;
import it.hurts.metallurgy_reforged.machine.AlloyerMenu;
import it.hurts.metallurgy_reforged.machine.CrusherBlockEntity;
import it.hurts.metallurgy_reforged.machine.CrusherMenu;
import it.hurts.metallurgy_reforged.block.BlockType;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.fluid.ModFluids;
import it.hurts.metallurgy_reforged.gadget.Gadgets;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import it.hurts.metallurgy_reforged.recipe.AlloyingRecipe;
import it.hurts.metallurgy_reforged.recipe.CrushingRecipe;
import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.recipe.SublimationRecipe;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import it.hurts.metallurgy_reforged.registry.ModMenus;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JEI support: machine recipe categories and information pages */
@JeiPlugin
public class MetallurgyJeiPlugin implements IModPlugin {

	public static final RecipeType<AlloyingRecipe> ALLOYING = RecipeType.create(MetallurgyReforged.MODID, "alloying", AlloyingRecipe.class);
	public static final RecipeType<CrushingRecipe> CRUSHING = RecipeType.create(MetallurgyReforged.MODID, "crushing", CrushingRecipe.class);
	public static final RecipeType<SublimationRecipe> SUBLIMATION = RecipeType.create(MetallurgyReforged.MODID, "sublimation", SublimationRecipe.class);

	@Override
	public ResourceLocation getPluginUid()
	{
		return MetallurgyReforged.id("jei");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration)
	{
		IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
		registration.addRecipeCategories(new AlloyingCategory(gui), new CrushingCategory(gui), new SublimationCategory(gui));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration)
	{
		var level = Minecraft.getInstance().level;
		if (level != null)
		{
			RecipeManager recipes = level.getRecipeManager();
			registration.addRecipes(ALLOYING, recipes.getAllRecipesFor(ModRecipes.ALLOYING.get()));
			registration.addRecipes(CRUSHING, recipes.getAllRecipesFor(ModRecipes.CRUSHING.get()));
			registration.addRecipes(SUBLIMATION, recipes.getAllRecipesFor(ModRecipes.SUBLIMATION.get()));
		}

		info(registration, "tar", MiscBlocks.TAR_ORE.get(), ModFluids.TAR_BUCKET.get());
		info(registration, "thermite", ModMachines.THERMITE_DUST.get(), ModMachines.IGNATIUS_FUEL.get());
		info(registration, "lemurite_shield", Gadgets.LEMURITE_SHIELD.get());
		info(registration, "ceruclase_shield", Gadgets.CERUCLASE_SHIELD.get());
		info(registration, "bucklers", Gadgets.ZINC_BUCKLER.get(), Gadgets.VULCANITE_BUCKLER.get(), Gadgets.ORICHALCUM_BUCKLER.get());
		info(registration, "gauntlet", Gadgets.RUBRACIUM_GAUNTLET.get());
		info(registration, "ore_detector", Gadgets.ORE_DETECTOR.get());
		info(registration, "electrum_magnet", Gadgets.ELECTRUM_MAGNET.get());
		info(registration, "etherium_goggles", Gadgets.ETHERIUM_GOGGLES.get());
		info(registration, "phosphorus_lamp", MiscBlocks.PHOSPHORUS_LAMP.get());
		info(registration, "vulcanite_tnt", MiscBlocks.VULCANITE_TNT.get());

		List<ItemLike> krik = new ArrayList<>();
		List<ItemLike> tartarite = new ArrayList<>();
		for (ArmorItem.Type type : ArmorItem.Type.values())
		{
			if (ModMetals.KRIK.getArmor(type) != null)
				krik.add(ModMetals.KRIK.getArmor(type));
			if (ModMetals.TARTARITE.getArmor(type) != null)
				tartarite.add(ModMetals.TARTARITE.getArmor(type));
		}
		ModMetals.TARTARITE.getToolEntries().values().forEach(tool -> tartarite.add(tool.get()));
		info(registration, "krik_armor", krik.toArray(ItemLike[]::new));
		info(registration, "tartarite_paragon", tartarite.toArray(ItemLike[]::new));

		registration.addRecipes(RecipeTypes.CRAFTING, paragonExamples(tartarite));
		registration.addRecipes(RecipeTypes.ANVIL, anvilRepairs(registration.getVanillaRecipeFactory()));
	}

	/**
	 * The tartarite paragon is a special (code-only) crafting recipe that JEI cannot see.
	 * Shows one example per tartarite item and absorbable metal, built with the same rules as {@link it.hurts.metallurgy_reforged.recipe.TartariteParagonRecipe}:
	 * the item in the centre, four blocks of the metal on the sides, corners empty.
	 */
	private static List<CraftingRecipe> paragonExamples(List<ItemLike> tartarite)
	{
		List<CraftingRecipe> recipes = new ArrayList<>();
		MetallurgyEffect effect = MetallurgyEffects.get(ModMetals.TARTARITE, EffectCategory.ALL);
		if (effect == null || !effect.isEnabled())
			return recipes;
		for (Metal metal : ModMetals.all())
		{
			if (!Paragon.canAbsorb(metal) || metal.getBlock(BlockType.BLOCK) == null)
				continue;
			Ingredient block = Ingredient.of(metal.getBlock(BlockType.BLOCK));
			for (ItemLike item : tartarite)
			{
				NonNullList<Ingredient> grid = NonNullList.withSize(9, Ingredient.EMPTY);
				grid.set(1, block);
				grid.set(3, block);
				grid.set(5, block);
				grid.set(7, block);
				grid.set(4, Ingredient.of(item));
				ItemStack result = new ItemStack(item);
				Paragon.set(result, metal);
				String path = "jei/tartarite_paragon/" + metal.getName() + "/" + ForgeRegistries.ITEMS.getKey(item.asItem()).getPath();
				recipes.add(new ShapedRecipe(MetallurgyReforged.id(path), "", CraftingBookCategory.EQUIPMENT, 3, 3, grid, result));
			}
		}
		return recipes;
	}

	/** One anvil page per metal: every damaged tool / armor piece of the metal, repaired with its ingot */
	private static List<IJeiAnvilRecipe> anvilRepairs(IVanillaRecipeFactory factory)
	{
		Map<Metal, List<Item>> gear = new LinkedHashMap<>();
		for (Metal metal : ModMetals.all())
		{
			List<Item> items = new ArrayList<>();
			metal.getToolEntries().values().forEach(tool -> items.add(tool.get()));
			metal.getArmorEntries().values().forEach(armor -> items.add(armor.get()));
			gear.put(metal, items);
		}
		ExternalGear.all().forEach((item, metal) -> gear.get(metal).add(item));

		List<IJeiAnvilRecipe> recipes = new ArrayList<>();
		gear.forEach((metal, items) -> {
			if (items.isEmpty() || metal.getIngot() == null)
				return;
			List<ItemStack> damaged = new ArrayList<>(), ingots = new ArrayList<>(), repaired = new ArrayList<>();
			for (Item item : items)
			{
				ItemStack stack = new ItemStack(item);
				int max = stack.getMaxDamage();
				if (max <= 0)
					continue;
				// same presentation as JEI's vanilla repair pages: 3/4 damaged, one ingot restores a quarter
				ItemStack left = stack.copy();
				left.setDamageValue(max * 3 / 4);
				ItemStack out = stack.copy();
				out.setDamageValue(max * 3 / 4 - Math.min(max * 3 / 4, max / 4));
				damaged.add(left);
				ingots.add(new ItemStack(metal.getIngot()));
				repaired.add(out);
			}
			if (!damaged.isEmpty())
				recipes.add(factory.createAnvilRecipe(damaged, ingots, repaired, MetallurgyReforged.id("jei/anvil/" + metal.getName())));
		});
		return recipes;
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration)
	{
		// the progress bars of the 1.12.2 GUIs (see AlloyerScreen / CrusherScreen#renderBg)
		registration.addRecipeClickArea(AlloyerScreen.class, 40, 64, 7, 33, ALLOYING);
		registration.addRecipeClickArea(CrusherScreen.class, 60, 45, 21, 18, CRUSHING);
	}

	@Override
	public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration)
	{
		// machine slots come first in MachineMenu, followed by the 36 player inventory slots
		registration.addRecipeTransferHandler(AlloyerMenu.class, ModMenus.ALLOYER.get(), ALLOYING,
				AlloyerBlockEntity.INPUT_1, 2, AlloyerBlockEntity.OUTPUT + 1, 36);
		registration.addRecipeTransferHandler(CrusherMenu.class, ModMenus.CRUSHER.get(), CRUSHING,
				CrusherBlockEntity.INPUT, 1, 5, 36);
	}

	private static void info(IRecipeRegistration registration, String key, ItemLike... items)
	{
		List<ItemStack> stacks = new ArrayList<>();
		for (ItemLike item : items)
			stacks.add(new ItemStack(item));
		registration.addIngredientInfo(stacks, VanillaTypes.ITEM_STACK, Component.translatable("jei.metallurgy.info." + key));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
	{
		registration.addRecipeCatalyst(new ItemStack(ModMachines.ALLOYER.get()), ALLOYING);
		registration.addRecipeCatalyst(new ItemStack(ModMachines.CRUSHER.get()), CRUSHING);
		registration.addRecipeCatalyst(new ItemStack(ModMachines.SUBLIMATION_CHAMBER.get()), SUBLIMATION);
	}
}
