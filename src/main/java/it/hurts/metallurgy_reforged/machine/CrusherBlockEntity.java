/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import it.hurts.metallurgy_reforged.recipe.CrushingRecipe;
import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.registry.ModBlockEntities;
import it.hurts.metallurgy_reforged.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class CrusherBlockEntity extends FueledMachineBlockEntity {

	public static final int INPUT = 0, FUEL = 1;
	private static final int[] INPUTS = {INPUT};
	private static final int[] OUTPUTS = {2, 3, 4};

	public CrusherBlockEntity(BlockPos pos, BlockState state)
	{
		super(ModBlockEntities.CRUSHER.get(), pos, state, 5);
	}

	@Override protected int[] inputSlots() { return INPUTS; }

	@Override protected int fuelSlot() { return FUEL; }

	@Override protected int[] outputSlots() { return OUTPUTS; }

	@Override protected SoundEvent windupSound() { return ModSounds.CRUSHER_WINDUP.get(); }

	@Override
	protected Component getDefaultName()
	{
		return Component.translatable("container.crusher");
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory)
	{
		return new CrusherMenu(id, inventory, this, data);
	}

	private CrushingRecipe cachedRecipe;

	/** Re-checks the last recipe first; a full search only when the input changed to something else (audit PRF-005).
	 * The byKey check drops the cache when /reload replaced the recipe. */
	private CrushingRecipe currentRecipe()
	{
		if (level == null)
			return null;
		ItemStack input = items.get(INPUT);
		if (cachedRecipe != null && level.getRecipeManager().byKey(cachedRecipe.getId()).orElse(null) == cachedRecipe && !input.isEmpty() && cachedRecipe.matches(input))
			return cachedRecipe;
		cachedRecipe = ModRecipes.findCrushing(level, input);
		return cachedRecipe;
	}

	/** @return the output slot the result fits in (empty slots or matching stacks, in order), or -1 */
	private int targetSlot(ItemStack result)
	{
		for (int slot : OUTPUTS)
		{
			ItemStack output = items.get(slot);
			if (output.isEmpty())
				return slot;
			int total = output.getCount() + result.getCount();
			if (ItemStack.isSameItemSameTags(output, result) && total <= getMaxStackSize() && total <= output.getMaxStackSize())
				return slot;
		}
		return -1;
	}

	@Override
	protected boolean canProcess()
	{
		CrushingRecipe recipe = currentRecipe();
		return recipe != null && targetSlot(recipe.getResult()) >= 0;
	}

	@Override
	protected void process()
	{
		CrushingRecipe recipe = currentRecipe();
		if (recipe == null)
			return;
		int slot = targetSlot(recipe.getResult());
		if (slot < 0)
			return;
		if (items.get(slot).isEmpty())
			items.set(slot, recipe.getResult().copy());
		else
			items.get(slot).grow(recipe.getResult().getCount());
		items.get(INPUT).shrink(1);
		addExperience(recipe.getExperience());
		level.playSound(null, worldPosition, ModSounds.CRUSHER_IMPACT.get(), SoundSource.BLOCKS, 1F, 1F);
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack)
	{
		if (index == FUEL)
			return canPlaceFuel(stack);
		if (index == INPUT)
			return level != null && ModRecipes.findCrushing(level, stack) != null;
		return false;
	}
}
