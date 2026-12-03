/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget.shield;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Blocking a melee hit blows the attacker back with a small explosion */
public class VulcaniteBucklerItem extends BucklerItem {

	public VulcaniteBucklerItem(Properties properties)
	{
		super(properties, 50, 20, 40);
	}

	@Override
	public void onDamageBlocked(LivingEntity user, DamageSource source, float amount)
	{
		if (source.getDirectEntity() instanceof LivingEntity target)
		{
			target.level().explode(user, target.getX(), target.getY(), target.getZ(), 0.45F, false, Level.ExplosionInteraction.NONE);
			target.knockback(2.5, user.getX() - target.getX(), user.getZ() - target.getZ());
			target.hurtMarked = true;
		}
	}
}
