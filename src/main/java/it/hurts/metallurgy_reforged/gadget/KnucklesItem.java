/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Brass knuckles: fast weak punches that keep the target in place */
public class KnucklesItem extends PunchItem {

	public KnucklesItem(Properties properties)
	{
		super(properties, MetallurgyConfig.supplier(MetallurgyConfig.KNUCKLES_DAMAGE), MetallurgyConfig.supplier(MetallurgyConfig.KNUCKLES_SPEED));
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
	{
		target.setDeltaMovement(target.getDeltaMovement().multiply(0.25, 1, 0.25));
		target.hurtTime = 10;
		target.invulnerableTime = 13;
		stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		return true;
	}
}
