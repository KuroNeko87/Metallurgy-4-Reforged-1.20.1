/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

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
import java.util.ArrayList;
import java.util.List;

/**
 * Metal detector + 1-3 ingots of metals that have an ore: tunes the detector to those metals.
 * Metal detector alone: clears it.
 */
public class OreDetectorRecipe extends CustomRecipe {

	public OreDetectorRecipe(ResourceLocation id, CraftingBookCategory category)
	{
		super(id, category);
	}

	@Nullable
	public static Metal metalOfIngot(ItemStack stack)
	{
		for (Metal metal : ModMetals.all())
			if (metal.getIngot() == stack.getItem() && OreScanner.hasOres(metal))
				return metal;
		return null;
	}

	/** @return null if the grid is not a valid detector recipe */
	@Nullable
	private static ItemStack assemble(CraftingContainer grid)
	{
		ItemStack detector = ItemStack.EMPTY;
		List<Metal> metals = new ArrayList<>();
		for (int i = 0; i < grid.getContainerSize(); i++)
		{
			ItemStack stack = grid.getItem(i);
			if (stack.isEmpty())
				continue;
			if (stack.getItem() instanceof OreDetectorItem)
			{
				if (!detector.isEmpty())
					return null;
				detector = stack;
				continue;
			}
			Metal metal = metalOfIngot(stack);
			if (metal == null || metals.size() >= 3)
				return null;
			metals.add(metal);
		}
		if (detector.isEmpty() || metals.isEmpty() && OreDetectorItem.getMetals(detector).isEmpty())
			return null;
		return OreDetectorItem.withMetals(detector, metals);
	}

	@Override
	public boolean matches(CraftingContainer grid, Level level)
	{
		return assemble(grid) != null;
	}

	@Override
	public ItemStack assemble(CraftingContainer grid, RegistryAccess access)
	{
		ItemStack result = assemble(grid);
		return result == null ? ItemStack.EMPTY : result;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return width * height >= 1;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return Gadgets.ORE_DETECTOR_RECIPE.get();
	}
}
