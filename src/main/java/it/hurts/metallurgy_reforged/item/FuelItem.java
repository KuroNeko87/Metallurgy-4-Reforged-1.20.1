/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Thermite dust / infused ignatius: furnace fuels that also make Metallurgy machines work faster.
 */
public class FuelItem extends Item {

	private final java.util.function.IntSupplier burnTime;
	private final int machineSpeedBoost;
	private final String tooltipKey;

	public FuelItem(java.util.function.IntSupplier burnTime, int machineSpeedBoost, String tooltipKey)
	{
		super(new Item.Properties());
		this.burnTime = burnTime;
		this.machineSpeedBoost = machineSpeedBoost;
		this.tooltipKey = tooltipKey;
	}

	@Override
	public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType)
	{
		return burnTime.getAsInt();
	}

	public int getMachineSpeedBoost()
	{
		return machineSpeedBoost;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.RED));
	}
}
