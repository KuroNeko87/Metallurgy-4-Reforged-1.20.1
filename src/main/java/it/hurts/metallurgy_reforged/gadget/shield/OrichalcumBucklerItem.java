/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget.shield;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Blocking a ranged attack reflects 1.45x the damage and pulls the shooter within melee reach */
public class OrichalcumBucklerItem extends BucklerItem {

	public OrichalcumBucklerItem(Properties properties)
	{
		super(properties, 30, 22, 30);
	}

	@Override
	public void onDamageBlocked(LivingEntity user, DamageSource source, float amount)
	{
		if (source.getDirectEntity() != source.getEntity() && source.getEntity() instanceof LivingEntity shooter && shooter != user)
		{
			shooter.hurt(user.damageSources().thorns(user), amount * 1.45F);
			Vec3 look = user.getLookAngle().scale(2);
			shooter.randomTeleport(user.getX() + look.x, user.getY() + 2, user.getZ() + look.z, true);
		}
	}
}
