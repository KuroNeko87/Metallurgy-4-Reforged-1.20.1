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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingEvent;

public class CeruclaseArmorEffect extends MetallurgyEffect {

	public CeruclaseArmorEffect()
	{
		super(ModMetals.CERUCLASE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final int RADIUS = 8;

	/** Blizzard: weakens and slows nearby enemies, can put out burning ones */
	@SubscribeEvent
	public void extinguishAndSlow(LivingEvent.LivingTickEvent event)
	{
		LivingEntity armored = event.getEntity();
		if (armored.level().isClientSide)
			return;
		int level = getLevel(armored);
		if (level == 0)
			return;
		AABB box = new AABB(armored.blockPosition()).inflate(RADIUS, RADIUS / 2D, RADIUS);
		int amplifier = Math.max(level - 2, 0);
		for (LivingEntity entity : armored.level().getEntitiesOfClass(LivingEntity.class, box,
				e -> armored instanceof Player ? e instanceof Mob : e instanceof Player))
		{
			entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, amplifier));
			entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 10, amplifier));
			spawnParticle(entity, 0.85F);
			DamageSource last = entity.getLastDamageSource();
			if (last != null && last.is(DamageTypeTags.IS_FIRE) && entity.isOnFire() && armored.getRandom().nextBoolean())
			{
				entity.clearFire();
				armored.level().playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.AMBIENT, 1F, 1F);
			}
		}
	}
}
