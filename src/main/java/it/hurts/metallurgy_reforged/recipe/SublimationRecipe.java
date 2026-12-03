/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sublimation chamber recipe: N metal blocks -> an area potion effect while the chamber is fuelled.
 * <pre>{"type": "metallurgy:sublimation", "ingredient": {"tag": "forge:storage_blocks/adamantine"}, "count": 3,
 *  "effect": "minecraft:health_boost", "duration": 18000, "amplifier": 3}</pre>
 */
public class SublimationRecipe implements Recipe<Container> {

	private final ResourceLocation id;
	private final Ingredient ingredient;
	private final int count;
	private final MobEffect effect;
	private final int duration;
	private final int amplifier;

	public SublimationRecipe(ResourceLocation id, Ingredient ingredient, int count, MobEffect effect, int duration, int amplifier)
	{
		this.id = id;
		this.ingredient = ingredient;
		this.count = count;
		this.effect = effect;
		this.duration = duration;
		this.amplifier = amplifier;
	}

	public boolean accepts(ItemStack stack)
	{
		return !stack.isEmpty() && ingredient.test(stack);
	}

	/** @return true if the stack is exactly the amount of metal the recipe needs */
	public boolean matches(ItemStack stack)
	{
		return accepts(stack) && stack.getCount() == count;
	}

	@Override
	public boolean matches(Container container, Level level)
	{
		return matches(container.getItem(0));
	}

	public MobEffectInstance createEffect()
	{
		return new MobEffectInstance(effect, duration, amplifier);
	}

	public Ingredient getIngredient() { return ingredient; }

	public int getCount() { return count; }

	public MobEffect getEffect() { return effect; }

	public int getDuration() { return duration; }

	public int getAmplifier() { return amplifier; }

	@Override
	public ItemStack assemble(Container container, RegistryAccess access)
	{
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(RegistryAccess access)
	{
		return ItemStack.EMPTY;
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, ingredient);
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
		return ModRecipes.SUBLIMATION_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return ModRecipes.SUBLIMATION.get();
	}

	public static class Serializer implements RecipeSerializer<SublimationRecipe> {

		@Override
		public SublimationRecipe fromJson(ResourceLocation id, JsonObject json)
		{
			ResourceLocation effectId = new ResourceLocation(GsonHelper.getAsString(json, "effect"));
			MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(effectId);
			if (effect == null)
				throw new JsonSyntaxException("Unknown effect " + effectId + " in " + id);
			return new SublimationRecipe(id, Ingredient.fromJson(json.get("ingredient")), GsonHelper.getAsInt(json, "count", 1),
					effect, GsonHelper.getAsInt(json, "duration"), GsonHelper.getAsInt(json, "amplifier", 0));
		}

		@Override
		public SublimationRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf)
		{
			Ingredient ingredient = Ingredient.fromNetwork(buf);
			int count = buf.readVarInt();
			MobEffect effect = buf.readRegistryIdUnsafe(ForgeRegistries.MOB_EFFECTS);
			return new SublimationRecipe(id, ingredient, count, effect, buf.readVarInt(), buf.readVarInt());
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, SublimationRecipe recipe)
		{
			recipe.ingredient.toNetwork(buf);
			buf.writeVarInt(recipe.count);
			buf.writeRegistryIdUnsafe(ForgeRegistries.MOB_EFFECTS, recipe.effect);
			buf.writeVarInt(recipe.duration);
			buf.writeVarInt(recipe.amplifier);
		}
	}
}
