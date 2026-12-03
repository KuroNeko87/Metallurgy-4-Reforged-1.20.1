/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class CrusherMenu extends MachineMenu {

	/** Client constructor */
	public CrusherMenu(int id, Inventory inventory)
	{
		this(id, inventory, new SimpleContainer(5), new SimpleContainerData(3));
	}

	public CrusherMenu(int id, Inventory inventory, Container container, ContainerData data)
	{
		super(ModMenus.CRUSHER.get(), id, inventory, container, data);
		// 1.12.2 slot positions, shifted down by 31 px
		addSlot(new InputSlot(container, CrusherBlockEntity.INPUT, 61, 27));
		addSlot(new FuelSlot(container, CrusherBlockEntity.FUEL, 129, 79));
		addSlot(new ResultSlot(inventory.player, container, 2, 67, 67));
		addSlot(new ResultSlot(inventory.player, container, 3, 48, 67));
		addSlot(new ResultSlot(inventory.player, container, 4, 29, 67));
		addPlayerInventory(inventory);
	}

	@Override
	protected boolean isInput(ItemStack stack)
	{
		return ModRecipes.findCrushing(level, stack) != null;
	}

	@Override protected int fuelSlot() { return CrusherBlockEntity.FUEL; }

	@Override protected int firstInputSlot() { return CrusherBlockEntity.INPUT; }

	@Override protected int inputSlotCount() { return 1; }
}
