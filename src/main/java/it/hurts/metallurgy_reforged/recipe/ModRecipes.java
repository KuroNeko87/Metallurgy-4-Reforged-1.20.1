/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.recipe;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;

public final class ModRecipes {

	public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, MetallurgyReforged.MODID);
	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MetallurgyReforged.MODID);

	public static final RegistryObject<RecipeType<AlloyingRecipe>> ALLOYING = type("alloying");
	public static final RegistryObject<RecipeType<CrushingRecipe>> CRUSHING = type("crushing");
	public static final RegistryObject<RecipeType<SublimationRecipe>> SUBLIMATION = type("sublimation");

	public static final RegistryObject<RecipeSerializer<AlloyingRecipe>> ALLOYING_SERIALIZER = SERIALIZERS.register("alloying", AlloyingRecipe.Serializer::new);
	public static final RegistryObject<RecipeSerializer<CrushingRecipe>> CRUSHING_SERIALIZER = SERIALIZERS.register("crushing", CrushingRecipe.Serializer::new);
	public static final RegistryObject<RecipeSerializer<SublimationRecipe>> SUBLIMATION_SERIALIZER = SERIALIZERS.register("sublimation", SublimationRecipe.Serializer::new);

	public static final RegistryObject<RecipeSerializer<TartariteParagonRecipe>> TARTARITE_PARAGON_SERIALIZER =
			SERIALIZERS.register("tartarite_paragon", () -> new SimpleCraftingRecipeSerializer<>(TartariteParagonRecipe::new));

	private ModRecipes() {}

	private static <T extends Recipe<?>> RegistryObject<RecipeType<T>> type(String name)
	{
		return TYPES.register(name, () -> RecipeType.simple(MetallurgyReforged.id(name)));
	}

	public static void register(IEventBus bus)
	{
		TYPES.register(bus);
		SERIALIZERS.register(bus);
	}

	// ------------------------------------------------------------------ lookups

	public static List<AlloyingRecipe> alloying(Level level)
	{
		return level.getRecipeManager().getAllRecipesFor(ALLOYING.get());
	}

	@Nullable
	public static AlloyingRecipe findAlloying(Level level, ItemStack a, ItemStack b)
	{
		if (a.isEmpty() || b.isEmpty())
			return null;
		for (AlloyingRecipe recipe : alloying(level))
			if (recipe.fits(a, b))
				return recipe;
		return null;
	}

	@Nullable
	public static CrushingRecipe findCrushing(Level level, ItemStack input)
	{
		if (input.isEmpty())
			return null;
		for (CrushingRecipe recipe : level.getRecipeManager().getAllRecipesFor(CRUSHING.get()))
			if (recipe.matches(input))
				return recipe;
		return null;
	}

	/** @return the sublimation recipe that uses this item, whatever the stack size */
	@Nullable
	public static SublimationRecipe findSublimation(Level level, ItemStack input)
	{
		if (input.isEmpty())
			return null;
		for (SublimationRecipe recipe : level.getRecipeManager().getAllRecipesFor(SUBLIMATION.get()))
			if (recipe.accepts(input))
				return recipe;
		return null;
	}
}
