/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Shared menu logic for the alloyer and crusher: machine slots first, then the player inventory.
 */
public abstract class MachineMenu extends AbstractContainerMenu {

	protected final Container container;
	protected final ContainerData data;
	protected final Level level;
	private final int machineSlots;

	protected MachineMenu(MenuType<?> type, int id, Inventory inventory, Container container, ContainerData data)
	{
		super(type, id);
		checkContainerSize(container, container.getContainerSize());
		checkContainerDataCount(data, 3);
		this.container = container;
		this.data = data;
		this.level = inventory.player.level();
		this.machineSlots = container.getContainerSize();
		container.startOpen(inventory.player);
	}

	/** Player inventory, offset by 31 px because the machine GUIs are 196 px tall (1.12.2 layout). */
	protected void addPlayerInventory(Inventory inventory)
	{
		for (int row = 0; row < 3; row++)
			for (int col = 0; col < 9; col++)
				addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 115 + row * 18));
		for (int col = 0; col < 9; col++)
			addSlot(new Slot(inventory, col, 8 + col * 18, 173));
		addDataSlots(data);
	}

	protected abstract boolean isInput(ItemStack stack);

	protected abstract int fuelSlot();

	protected abstract int firstInputSlot();

	protected abstract int inputSlotCount();

	public int getBurnTime() { return data.get(0); }

	public int getTotalBurnTime() { return data.get(1); }

	public int getProgress() { return data.get(2); }

	public boolean isBurning() { return data.get(0) > 0; }

	@Override
	public boolean stillValid(Player player)
	{
		return container.stillValid(player);
	}

	@Override
	public void removed(Player player)
	{
		super.removed(player);
		container.stopOpen(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index)
	{
		Slot slot = slots.get(index);
		if (!slot.hasItem())
			return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		int invStart = machineSlots, hotbarStart = machineSlots + 27, end = machineSlots + 36;

		if (index < machineSlots)
		{
			if (!moveItemStackTo(stack, invStart, end, true))
				return ItemStack.EMPTY;
			slot.onQuickCraft(stack, copy);
		}
		else if (FueledMachineBlockEntity.isFuel(stack) && !isInput(stack))
		{
			if (!moveItemStackTo(stack, fuelSlot(), fuelSlot() + 1, false))
				return ItemStack.EMPTY;
		}
		else if (isInput(stack))
		{
			if (!moveItemStackTo(stack, firstInputSlot(), firstInputSlot() + inputSlotCount(), false))
				return ItemStack.EMPTY;
		}
		else if (index < hotbarStart)
		{
			if (!moveItemStackTo(stack, hotbarStart, end, false))
				return ItemStack.EMPTY;
		}
		else if (!moveItemStackTo(stack, invStart, hotbarStart, false))
			return ItemStack.EMPTY;

		if (stack.isEmpty())
			slot.setByPlayer(ItemStack.EMPTY);
		else
			slot.setChanged();
		if (stack.getCount() == copy.getCount())
			return ItemStack.EMPTY;
		slot.onTake(player, stack);
		return copy;
	}

	// ------------------------------------------------------------------ slots

	/** Input slot that follows the block entity's placement rules */
	public static class InputSlot extends Slot {
		public InputSlot(Container container, int index, int x, int y)
		{
			super(container, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack)
		{
			return container.canPlaceItem(getContainerSlot(), stack);
		}
	}

	public static class FuelSlot extends Slot {
		public FuelSlot(Container container, int index, int x, int y)
		{
			super(container, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack)
		{
			return FueledMachineBlockEntity.isFuel(stack) || stack.is(Items.BUCKET);
		}

		@Override
		public int getMaxStackSize(ItemStack stack)
		{
			return stack.is(Items.BUCKET) ? 1 : super.getMaxStackSize(stack);
		}
	}

	/** Output slot that awards the experience stored by the machine when items are taken out, like the furnace */
	public static class ResultSlot extends Slot {

		private final Player player;
		private int removeCount;

		public ResultSlot(Player player, Container container, int index, int x, int y)
		{
			super(container, index, x, y);
			this.player = player;
		}

		@Override
		public boolean mayPlace(ItemStack stack)
		{
			return false;
		}

		@Override
		public ItemStack remove(int amount)
		{
			if (hasItem())
				removeCount += Math.min(amount, getItem().getCount());
			return super.remove(amount);
		}

		@Override
		public void onTake(Player player, ItemStack stack)
		{
			checkTakeAchievements(stack);
			super.onTake(player, stack);
		}

		@Override
		protected void onQuickCraft(ItemStack stack, int amount)
		{
			removeCount += amount;
			checkTakeAchievements(stack);
		}

		@Override
		protected void checkTakeAchievements(ItemStack stack)
		{
			stack.onCraftedBy(player.level(), player, removeCount);
			if (player.level() instanceof ServerLevel serverLevel && container instanceof FueledMachineBlockEntity machine)
				machine.awardStoredExperience(serverLevel, player);
			removeCount = 0;
		}
	}
}
