/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.jei;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.fluid.ModFluids;
import it.hurts.metallurgy_reforged.gadget.Gadgets;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import it.hurts.metallurgy_reforged.recipe.AlloyingRecipe;
import it.hurts.metallurgy_reforged.recipe.CrushingRecipe;
import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.recipe.SublimationRecipe;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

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
