/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import it.hurts.metallurgy_reforged.recipe.AlloyingRecipe;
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

public class AlloyerBlockEntity extends FueledMachineBlockEntity {

	public static final int INPUT_1 = 0, INPUT_2 = 1, FUEL = 2, OUTPUT = 3;
	private static final int[] INPUTS = {INPUT_1, INPUT_2};
	private static final int[] OUTPUTS = {OUTPUT};

	public AlloyerBlockEntity(BlockPos pos, BlockState state)
	{
		super(ModBlockEntities.ALLOYER.get(), pos, state, 4);
	}

	@Override protected int[] inputSlots() { return INPUTS; }

	@Override protected int fuelSlot() { return FUEL; }

	@Override protected int[] outputSlots() { return OUTPUTS; }

	@Override protected SoundEvent windupSound() { return ModSounds.ALLOYER_WINDUP.get(); }

	@Override
	protected Component getDefaultName()
	{
		return Component.translatable("container.alloyer");
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory)
	{
		return new AlloyerMenu(id, inventory, this, data);
	}

	private AlloyingRecipe cachedRecipe;

	/** Re-checks the last recipe first; a full search only when the inputs changed to something else (audit PRF-005).
	 * The byKey check drops the cache when /reload replaced the recipe. */
	private AlloyingRecipe currentRecipe()
	{
		if (level == null)
			return null;
		ItemStack a = items.get(INPUT_1), b = items.get(INPUT_2);
		if (cachedRecipe != null && level.getRecipeManager().byKey(cachedRecipe.getId()).orElse(null) == cachedRecipe && !a.isEmpty() && !b.isEmpty() && cachedRecipe.fits(a, b))
			return cachedRecipe;
		cachedRecipe = ModRecipes.findAlloying(level, a, b);
		return cachedRecipe;
	}

	@Override
	protected boolean canProcess()
	{
		AlloyingRecipe recipe = currentRecipe();
		if (recipe == null || recipe.match(items.get(INPUT_1), items.get(INPUT_2)) == null)
			return false;
		ItemStack result = recipe.getResult();
		ItemStack output = items.get(OUTPUT);
		if (output.isEmpty())
			return true;
		if (!ItemStack.isSameItemSameTags(output, result))
			return false;
		int total = output.getCount() + result.getCount();
		return total <= getMaxStackSize() && total <= output.getMaxStackSize();
	}

	@Override
	protected void process()
	{
		AlloyingRecipe recipe = currentRecipe();
		if (recipe == null)
			return;
		int[] counts = recipe.match(items.get(INPUT_1), items.get(INPUT_2));
		if (counts == null)
			return;
		ItemStack output = items.get(OUTPUT);
		if (output.isEmpty())
			items.set(OUTPUT, recipe.getResult().copy());
		else
			output.grow(recipe.getResult().getCount());
		items.get(INPUT_1).shrink(counts[0]);
		items.get(INPUT_2).shrink(counts[1]);
		addExperience(recipe.getExperience());
		level.playSound(null, worldPosition, ModSounds.ALLOYER_IMPACT.get(), SoundSource.BLOCKS, 1F, 1F);
	}

	/**
	 * Port of the 1.12.2 isItemValidForSlot: inputs only accept alloying ingredients that can pair with
	 * what is already in the other input slot.
	 */
	@Override
	public boolean canPlaceItem(int index, ItemStack stack)
	{
		if (index == OUTPUT)
			return false;
		if (index == FUEL)
			return canPlaceFuel(stack);
		if (level == null || ModRecipes.alloying(level).stream().noneMatch(r -> r.usesItem(stack)))
			return false;
		ItemStack current = items.get(index);
		ItemStack other = items.get(index == INPUT_1 ? INPUT_2 : INPUT_1);
		if (!current.isEmpty())
			return ItemStack.isSameItemSameTags(current, stack);
		if (other.isEmpty())
			return true;
		return ModRecipes.findAlloying(level, other, stack) != null;
	}
}
