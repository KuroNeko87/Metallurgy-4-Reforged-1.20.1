/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget.shield;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Bucklers: block for a short time only, then go on cooldown (also right after blocking a hit).
 * While raised they don't slow the player down and the player can still attack (see GadgetClientEvents).
 */
public class BucklerItem extends MetalShieldItem {

	private final int cooldown;

	public BucklerItem(Properties properties, int useDuration, int enchantability, int cooldown)
	{
		super(properties, useDuration, enchantability);
		this.cooldown = cooldown;
	}

	public void startCooldown(LivingEntity entity)
	{
		if (entity instanceof Player player)
			player.getCooldowns().addCooldown(this, cooldown);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft)
	{
		startCooldown(entity);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity)
	{
		startCooldown(entity);
		return stack;
	}
}
