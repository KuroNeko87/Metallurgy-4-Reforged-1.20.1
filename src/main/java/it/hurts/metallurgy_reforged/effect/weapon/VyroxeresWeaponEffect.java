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
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class VyroxeresWeaponEffect extends MetallurgyEffect {

	public VyroxeresWeaponEffect()
	{
		super(ModMetals.VYROXERES);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Poison that stacks with every hit */
	@SubscribeEvent
	public void onAttack(LivingDamageEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		MobEffectInstance poison = target.getEffect(MobEffects.POISON);
		int amplifier = poison != null ? poison.getAmplifier() : -1;
		target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, amplifier + 1));
		for (int i = 0; i < 10; i++)
			spawnParticle(target, Math.max(0.5F, (amplifier + 1) * 0.5F));
	}
}
