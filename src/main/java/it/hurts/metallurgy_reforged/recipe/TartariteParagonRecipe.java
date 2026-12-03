/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.recipe;

import it.hurts.metallurgy_reforged.block.BlockType;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Tartarite paragon absorb (port of the 1.12.2 TartariteParagonRecipe):
 * <pre>
 *  . M .
 *  M T M     T = tartarite tool or armor piece without a paragon
 *  . M .     M = 4 storage blocks of the same metal (that has tools or armor)
 * </pre>
 * The result is the same tartarite item with that metal as paragon (its effects and part of its durability).
 */
public class TartariteParagonRecipe extends CustomRecipe {

	private static final int[] BLOCK_SLOTS = {1, 3, 5, 7};
	private static final int[] EMPTY_SLOTS = {0, 2, 6, 8};
	private static final int CENTER = 4;

	public TartariteParagonRecipe(ResourceLocation id, CraftingBookCategory category)
	{
		super(id, category);
	}

	@Nullable
	private static Metal blockMetal(ItemStack stack)
	{
		if (stack.isEmpty())
			return null;
		for (Metal metal : ModMetals.all())
			if (stack.is(metal.getBlock(BlockType.BLOCK).asItem()))
				return metal;
		return null;
	}

	@Nullable
	private static Metal match(CraftingContainer grid)
	{
		if (grid.getWidth() != 3 || grid.getHeight() != 3)
			return null;
		MetallurgyEffect tartarite = MetallurgyEffects.get(ModMetals.TARTARITE, EffectCategory.ALL);
		if (tartarite == null || !tartarite.isEnabled())
			return null;
		ItemStack center = grid.getItem(CENTER);
		if (!Paragon.isTartarite(center) || Paragon.get(center) != null)
			return null;
		for (int slot : EMPTY_SLOTS)
			if (!grid.getItem(slot).isEmpty())
				return null;
		Metal metal = blockMetal(grid.getItem(BLOCK_SLOTS[0]));
		if (metal == null || !Paragon.canAbsorb(metal))
			return null;
		for (int slot : BLOCK_SLOTS)
			if (blockMetal(grid.getItem(slot)) != metal)
				return null;
		return metal;
	}

	@Override
	public boolean matches(CraftingContainer grid, Level level)
	{
		return match(grid) != null;
	}

	@Override
	public ItemStack assemble(CraftingContainer grid, RegistryAccess access)
	{
		Metal metal = match(grid);
		if (metal == null)
			return ItemStack.EMPTY;
		ItemStack result = grid.getItem(CENTER).copyWithCount(1);
		Paragon.set(result, metal);
		return result;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return width >= 3 && height >= 3;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return ModRecipes.TARTARITE_PARAGON_SERIALIZER.get();
	}
}
