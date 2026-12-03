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
import it.hurts.metallurgy_reforged.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.List;

public class OureclaseArmorEffect extends MetallurgyEffect {

	public OureclaseArmorEffect()
	{
		super(ModMetals.OURECLASE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Sprinting rams nearby creatures, damaging and knocking them back */
	@SubscribeEvent
	public void ram(LivingEvent.LivingTickEvent event)
	{
		LivingEntity wearer = event.getEntity();
		if (wearer.level().isClientSide || wearer.tickCount % 10 != 0 || !wearer.isSprinting())
			return;
		int pieces = getLevel(wearer);
		if (pieces == 0)
			return;
		List<LivingEntity> nearby = wearer.level().getEntitiesOfClass(LivingEntity.class, new AABB(wearer.blockPosition()).inflate(3), e -> e != wearer);
		for (LivingEntity entity : nearby)
		{
			entity.hurt(wearer.level().damageSources().flyIntoWall(), pieces * 2 - 2);
			Vec3 direction = wearer.position().subtract(entity.position()).normalize();
			entity.knockback(0.4F + (0.4F / 3F * (pieces - 1)), direction.x, direction.z);
		}
		if (!nearby.isEmpty())
			wearer.level().playSound(null, wearer.blockPosition(), ModSounds.CRUSHER_IMPACT.get(), SoundSource.PLAYERS, 0.4F, 1F);
	}
}
