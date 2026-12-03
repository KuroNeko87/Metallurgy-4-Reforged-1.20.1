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
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;

public class AstralSilverArmorEffect extends MetallurgyEffect {

	public AstralSilverArmorEffect()
	{
		super(ModMetals.ASTRAL_SILVER);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Starlight: night vision (and speed with 2+ pieces) under the open night sky or in the End */
	@SubscribeEvent
	public void handleStarlight(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		Level level = entity.level();
		if (level.isClientSide || entity.tickCount % 80 != 0 || !canBeApplied(entity))
			return;
		boolean conditions = level.canSeeSky(BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ()))
				&& (level.dimension() == Level.END || !level.isDay() && level.dimensionType().hasSkyLight());
		if (conditions)
		{
			entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, true));
			int pieces = getLevel(entity);
			if (pieces > 1)
				entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, pieces - 2, false, true));
		}
	}
}
