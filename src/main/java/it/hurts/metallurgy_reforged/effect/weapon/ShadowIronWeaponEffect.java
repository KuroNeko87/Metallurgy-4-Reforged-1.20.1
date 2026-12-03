/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.weapon;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import it.hurts.metallurgy_reforged.config.EffectsConfig;
import net.minecraft.util.Mth;

public class ShadowIronWeaponEffect extends MetallurgyEffect {

	public ShadowIronWeaponEffect()
	{
		super(ModMetals.SHADOW_IRON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Chaos Crit: 1 in 6 hits multiplies the damage by a random value */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (attacker.getRandom().nextInt(6) == 0)
		{
			double multiplier = Mth.clampedLerp(1.2, EffectsConfig.SHADOW_IRON_CRIT_UPPER_BOUND.get(), Math.random());
			event.setAmount((float) (event.getAmount() * multiplier));
			for (int i = 0; i < 20; i++)
				spawnParticle(target, 1.5F);
		}
	}
}
