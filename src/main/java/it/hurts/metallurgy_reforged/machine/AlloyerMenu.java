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

public class AlloyerMenu extends MachineMenu {

	/** Client constructor */
	public AlloyerMenu(int id, Inventory inventory)
	{
		this(id, inventory, new SimpleContainer(4), new SimpleContainerData(3));
	}

	public AlloyerMenu(int id, Inventory inventory, Container container, ContainerData data)
	{
		super(ModMenus.ALLOYER.get(), id, inventory, container, data);
		// 1.12.2 slot positions, shifted down by 31 px
		addSlot(new InputSlot(container, AlloyerBlockEntity.INPUT_1, 102, 23));
		addSlot(new InputSlot(container, AlloyerBlockEntity.INPUT_2, 123, 23));
		addSlot(new FuelSlot(container, AlloyerBlockEntity.FUEL, 111, 79));
		addSlot(new ResultSlot(inventory.player, container, AlloyerBlockEntity.OUTPUT, 57, 73));
		addPlayerInventory(inventory);
	}

	@Override
	protected boolean isInput(ItemStack stack)
	{
		return ModRecipes.alloying(level).stream().anyMatch(r -> r.usesItem(stack));
	}

	@Override protected int fuelSlot() { return AlloyerBlockEntity.FUEL; }

	@Override protected int firstInputSlot() { return AlloyerBlockEntity.INPUT_1; }

	@Override protected int inputSlotCount() { return 2; }
}
