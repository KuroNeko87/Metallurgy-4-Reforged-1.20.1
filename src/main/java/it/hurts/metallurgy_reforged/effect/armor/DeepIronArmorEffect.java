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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingEvent;

public class DeepIronArmorEffect extends MetallurgyEffect {

	public DeepIronArmorEffect()
	{
		super(ModMetals.DEEP_IRON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Deep Diver: water breathing, night vision, faster swimming and sinking */
	@SubscribeEvent
	public void underwaterBoost(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		AttributeInstance swimSpeed = entity.getAttribute(ForgeMod.SWIM_SPEED.get());
		int level = getLevel(entity);
		if (level > 0 && entity.isInWater())
		{
			if (!entity.level().isClientSide && entity.tickCount % 30 == 0)
			{
				entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 230, 0, false, false));
				if (level >= 2)
					entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 230, Math.max(0, level - 3), false, false));
			}
			if (swimSpeed != null)
				swimSpeed.setBaseValue(1 + level);
			Vec3 motion = entity.getDeltaMovement();
			if (motion.y < 0)
				entity.setDeltaMovement(motion.x, motion.y - 0.025 * level, motion.z);
		}
		else if (swimSpeed != null && swimSpeed.getBaseValue() != ForgeMod.SWIM_SPEED.get().getDefaultValue())
			swimSpeed.setBaseValue(ForgeMod.SWIM_SPEED.get().getDefaultValue());
	}
}
