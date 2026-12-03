/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item;

import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.recipe.AlloyingRecipe;
import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class MetalItem extends Item {

	private static final ChatFormatting[] TIER_COLORS = {
			ChatFormatting.GRAY, ChatFormatting.WHITE, ChatFormatting.GREEN, ChatFormatting.AQUA,
			ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD, ChatFormatting.RED, ChatFormatting.DARK_RED
	};

	private final Metal metal;
	private final ItemType type;

	public MetalItem(Metal metal, ItemType type)
	{
		super(new Item.Properties());
		this.metal = metal;
		this.type = type;
	}

	public Metal getMetal()
	{
		return metal;
	}

	public ItemType getType()
	{
		return type;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
	{
		if (type == ItemType.INGOT)
		{
			int tier = Math.max(0, Math.min(tier(metal, level), TIER_COLORS.length - 1));
			tooltip.add(Component.translatable("tooltip.metallurgy.tier", tier).withStyle(TIER_COLORS[tier]));
		}
		super.appendHoverText(stack, level, tooltip, flag);
	}

	// ------------------------------------------------------------------ tier shown on ingots (audit PAR-006)

	private static RecipeManager cachedFor;
	private static AlloyingRecipe cachedProbe;
	private static final Map<Metal, Integer> ALLOY_TIERS = new IdentityHashMap<>();

	/**
	 * 1.12.2 ItemMetal.addInformation: a metal's tier is its ore harvest level; an alloy's tier is the highest ore
	 * harvest level of its two alloyer ingredients, or 1 if an ingredient isn't a Metallurgy metal (vanilla iron
	 * or gold). Falls back to the stats tier when the alloy recipe isn't known (no level, or recipe removed).
	 */
	public static int tier(Metal metal, @Nullable Level level)
	{
		if (!metal.isAlloy() || level == null)
			return metal.getStats().tier();
		RecipeManager recipes = level.getRecipeManager();
		synchronized (ALLOY_TIERS)
		{
			// rebuilt for a new recipe manager, or after /reload replaced the recipes (the probe recipe is no longer current)
			if (cachedFor != recipes || cachedProbe == null || recipes.byKey(cachedProbe.getId()).orElse(null) != cachedProbe)
			{
				ALLOY_TIERS.clear();
				cachedFor = recipes;
				List<AlloyingRecipe> all = ModRecipes.alloying(level);
				cachedProbe = all.isEmpty() ? null : all.get(0);
				for (AlloyingRecipe recipe : all)
				{
					Metal result = ingotMetal(recipe.getResult().getItem());
					Metal a = ingredientMetal(recipe.getFirst());
					Metal b = ingredientMetal(recipe.getSecond());
					if (result != null && result.isAlloy())
						ALLOY_TIERS.put(result, a == null || b == null ? 1 : Math.max(a.getStats().oreHarvest(), b.getStats().oreHarvest()));
				}
			}
			return ALLOY_TIERS.getOrDefault(metal, metal.getStats().tier());
		}
	}

	@Nullable
	private static Metal ingredientMetal(Ingredient ingredient)
	{
		for (ItemStack stack : ingredient.getItems())
		{
			Metal metal = ingotMetal(stack.getItem());
			if (metal != null)
				return metal;
		}
		return null;
	}

	@Nullable
	private static Metal ingotMetal(Item item)
	{
		if (item instanceof MetalItem metalItem)
			return metalItem.getMetal();
		for (Metal metal : ModMetals.all())  // vanilla-based metals (copper) use the vanilla ingot
			if (metal.isVanillaBased() && metal.getIngot() == item)
				return metal;
		return null;
	}
}
