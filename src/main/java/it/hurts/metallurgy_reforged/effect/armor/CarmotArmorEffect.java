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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public class CarmotArmorEffect extends MetallurgyEffect {

	public CarmotArmorEffect()
	{
		super(ModMetals.CARMOT);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Power User: items are used faster (eating, drawing bows...), full set also gives haste */
	@SubscribeEvent
	public void onUseTick(LivingEntityUseItemEvent.Tick event)
	{
		LivingEntity entity = event.getEntity();
		int level = getLevel(entity);
		if (level == 0)
			return;
		if ((event.getDuration() + 1) % 4 < level)
		{
			event.getItem().getItem().onUseTick(entity.level(), entity, event.getItem(), event.getDuration());
			event.setDuration(event.getDuration() - 1);
		}
		if (entity.level().isClientSide)
		{
			Vec3 look = entity.getLookAngle().scale(0.5);
			for (int i = 0; i < 2; i++)
				spawnParticle(entity.level(), entity.getX() + look.x, entity.getY() + 1.1, entity.getZ() + look.z, 0.4F);
		}
	}

	@SubscribeEvent
	public void livingTick(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (!entity.level().isClientSide && entity.tickCount % 40 == 0 && getLevel(entity) >= 4)
			entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 2));
	}
}
