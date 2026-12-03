/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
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
 * Alloyer recipe: two inputs with counts (in either slot order) -> one output.
 * <pre>
 * {"type": "metallurgy:alloying",
 *  "inputs": [{"ingredient": {"tag": "forge:ingots/tin"}, "count": 1}, {"ingredient": [...], "count": 3}],
 *  "result": {"item": "metallurgy:bronze_ingot", "count": 4}, "experience": 1.75}
 * </pre>
 */
public class AlloyingRecipe implements Recipe<Container> {

	private final ResourceLocation id;
	private final Ingredient first;
	private final int firstCount;
	private final Ingredient second;
	private final int secondCount;
	private final ItemStack result;
	private final float experience;

	public AlloyingRecipe(ResourceLocation id, Ingredient first, int firstCount, Ingredient second, int secondCount, ItemStack result, float experience)
	{
		this.id = id;
		this.first = first;
		this.firstCount = firstCount;
		this.second = second;
		this.secondCount = secondCount;
		this.result = result;
		this.experience = experience;
	}

	/**
	 * @return how many items to consume from {a, b}, or null if the stacks don't satisfy this recipe
	 */
	public int[] match(ItemStack a, ItemStack b)
	{
		if (a.isEmpty() || b.isEmpty())
			return null;
		if (first.test(a) && second.test(b) && a.getCount() >= firstCount && b.getCount() >= secondCount)
			return new int[]{firstCount, secondCount};
		if (second.test(a) && first.test(b) && a.getCount() >= secondCount && b.getCount() >= firstCount)
			return new int[]{secondCount, firstCount};
		return null;
	}

	/**
	 * @return true if the two items fit this recipe, ignoring counts
	 */
	public boolean fits(ItemStack a, ItemStack b)
	{
		return (first.test(a) && second.test(b)) || (second.test(a) && first.test(b));
	}

	public boolean usesItem(ItemStack stack)
	{
		return first.test(stack) || second.test(stack);
	}

	@Override
	public boolean matches(Container container, Level level)
	{
		return match(container.getItem(0), container.getItem(1)) != null;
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

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, first, second);
	}

	public Ingredient getFirst() { return first; }

	public int getFirstCount() { return firstCount; }

	public Ingredient getSecond() { return second; }

	public int getSecondCount() { return secondCount; }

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
		return ModRecipes.ALLOYING_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return ModRecipes.ALLOYING.get();
	}

	public static class Serializer implements RecipeSerializer<AlloyingRecipe> {

		@Override
		public AlloyingRecipe fromJson(ResourceLocation id, JsonObject json)
		{
			JsonArray inputs = GsonHelper.getAsJsonArray(json, "inputs");
			if (inputs.size() != 2)
				throw new JsonParseException("Alloying recipe " + id + " needs exactly 2 inputs");
			JsonObject a = inputs.get(0).getAsJsonObject();
			JsonObject b = inputs.get(1).getAsJsonObject();
			return new AlloyingRecipe(id,
					Ingredient.fromJson(a.get("ingredient")), GsonHelper.getAsInt(a, "count", 1),
					Ingredient.fromJson(b.get("ingredient")), GsonHelper.getAsInt(b, "count", 1),
					ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")),
					GsonHelper.getAsFloat(json, "experience", 0F));
		}

		@Override
		public AlloyingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf)
		{
			Ingredient first = Ingredient.fromNetwork(buf);
			int firstCount = buf.readVarInt();
			Ingredient second = Ingredient.fromNetwork(buf);
			int secondCount = buf.readVarInt();
			return new AlloyingRecipe(id, first, firstCount, second, secondCount, buf.readItem(), buf.readFloat());
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, AlloyingRecipe recipe)
		{
			recipe.first.toNetwork(buf);
			buf.writeVarInt(recipe.firstCount);
			recipe.second.toNetwork(buf);
			buf.writeVarInt(recipe.secondCount);
			buf.writeItem(recipe.result);
			buf.writeFloat(recipe.experience);
		}
	}
}
