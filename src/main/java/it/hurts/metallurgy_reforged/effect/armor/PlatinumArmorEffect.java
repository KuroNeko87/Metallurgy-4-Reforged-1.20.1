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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Map;

public class PlatinumArmorEffect extends MetallurgyEffect {

	public PlatinumArmorEffect()
	{
		super(ModMetals.PLATINUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final Map<MobEffect, MobEffect> PURIFICATION = Map.of(
			MobEffects.POISON, MobEffects.REGENERATION,
			MobEffects.MOVEMENT_SLOWDOWN, MobEffects.MOVEMENT_SPEED,
			MobEffects.WEAKNESS, MobEffects.DAMAGE_BOOST);

	/** Purification: poison, slowness and weakness turn into their positive counterparts */
	@SubscribeEvent
	public void purify(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide)
			return;
		float factor = getLevel(entity) / 2F;
		if (factor == 0)
			return;
		PURIFICATION.forEach((bad, good) -> {
			MobEffectInstance current = entity.getEffect(bad);
			if (current == null)
				return;
			entity.removeEffect(bad);
			entity.addEffect(new MobEffectInstance(good, (int) (factor * current.getDuration()), current.getAmplifier()));
			Vec3 look = entity.getLookAngle().scale(0.5);
			for (int i = 0; i < 2; i++)
				spawnParticle(entity.level(), entity.getX() + look.x, entity.getY() + 1.1, entity.getZ() + look.z, 1F);
			for (int i = 0; i < 5; i++)
				spawnParticle(entity, 1F);
		});
	}
}
