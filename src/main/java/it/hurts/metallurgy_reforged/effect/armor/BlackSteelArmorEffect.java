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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class BlackSteelArmorEffect extends MetallurgyEffect {

	public BlackSteelArmorEffect()
	{
		super(ModMetals.BLACK_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Reinforcement: getting hurt can stack resistance + slowness (one level per armor piece) */
	@SubscribeEvent
	public void onHurt(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		int level = getLevel(entity);
		if (level == 0 || !entity.getRandom().nextBoolean())
			return;
		MobEffectInstance resistance = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
		int amp = resistance == null ? -1 : resistance.getAmplifier();
		if (level > amp && amp <= 2)
		{
			entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, amp + 1));
			entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, amp + 1));
			if (!entity.level().isClientSide)
			{
				entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7F, 0.7F);
				for (int i = 0; i < 10; i++)
					spawnParticle(entity, 3F);
			}
		}
	}
}
