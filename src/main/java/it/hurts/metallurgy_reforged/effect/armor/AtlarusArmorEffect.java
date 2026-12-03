/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

public class AtlarusArmorEffect extends MetallurgyEffect {

	public AtlarusArmorEffect()
	{
		super(ModMetals.ATLARUS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Wind shield: projectiles and fast objects heading at you are deflected */
	@SubscribeEvent
	public void deviateProjectiles(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (!(entity.level() instanceof ServerLevel level) || !canBeApplied(entity))
			return;
		AABB self = entity.getBoundingBox();
		for (Entity e : level.getEntities(entity, self.inflate(3D)))
		{
			Vec3 motion = e.getDeltaMovement();
			if (e.getBoundingBox().intersects(self.inflate(1D)) || !(e instanceof Projectile || motion.length() >= 0.6))
				continue;
			AABB path = e.getBoundingBox().expandTowards(motion).inflate(1D);
			if (!path.intersects(self))
				continue;
			Vec3 reversed = motion.reverse().normalize().add(
					level.random.triangle(0, 0.25), level.random.triangle(0, 0.25), level.random.triangle(0, 0.25)).scale(0.5);
			e.setDeltaMovement(reversed);
			double horizontal = Math.sqrt(reversed.x * reversed.x + reversed.z * reversed.z);
			e.setYRot((float) (Mth.atan2(reversed.x, reversed.z) * Mth.RAD_TO_DEG));
			e.setXRot((float) (Mth.atan2(reversed.y, horizontal) * Mth.RAD_TO_DEG));
			e.yRotO = e.getYRot();
			e.xRotO = e.getXRot();
			e.hurtMarked = true;
			level.sendParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
		}
	}
}
