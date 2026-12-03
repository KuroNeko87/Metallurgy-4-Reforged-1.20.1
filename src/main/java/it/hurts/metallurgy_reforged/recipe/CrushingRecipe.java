/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/**
 * Crusher recipe: 1 input item -> output stack.
 * <pre>{"type": "metallurgy:crushing", "ingredient": {"tag": "forge:raw_materials/tin"},
 *  "result": {"item": "metallurgy:tin_dust", "count": 2}, "experience": 0.75}</pre>
 */
public class CrushingRecipe implements Recipe<Container> {

	private final ResourceLocation id;
	private final Ingredient ingredient;
	private final ItemStack result;
	private final float experience;

	public CrushingRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, float experience)
	{
		this.id = id;
		this.ingredient = ingredient;
		this.result = result;
		this.experience = experience;
	}

	public boolean matches(ItemStack stack)
	{
		return !stack.isEmpty() && ingredient.test(stack);
	}

	@Override
	public boolean matches(Container container, Level level)
	{
		return matches(container.getItem(0));
	}

	@Override
	public ItemStack assemble(Container container, RegistryAccess access)
	{
		return result.copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(RegistryAccess access)
	{
		return result;
	}

	public ItemStack getResult()
	{
		return result;
	}

	public Ingredient getIngredient()
	{
		return ingredient;
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, ingredient);
	}

	public float getExperience()
	{
		return experience;
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public ResourceLocation getId()
	{
		return id;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return ModRecipes.CRUSHING_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return ModRecipes.CRUSHING.get();
	}

	public static class Serializer implements RecipeSerializer<CrushingRecipe> {

		@Override
		public CrushingRecipe fromJson(ResourceLocation id, JsonObject json)
		{
			return new CrushingRecipe(id, Ingredient.fromJson(json.get("ingredient")),
					ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")),
					GsonHelper.getAsFloat(json, "experience", 0F));
		}

		@Override
		public CrushingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf)
		{
			return new CrushingRecipe(id, Ingredient.fromNetwork(buf), buf.readItem(), buf.readFloat());
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, CrushingRecipe recipe)
		{
			recipe.ingredient.toNetwork(buf);
			buf.writeItem(recipe.result);
			buf.writeFloat(recipe.experience);
		}
	}
}
