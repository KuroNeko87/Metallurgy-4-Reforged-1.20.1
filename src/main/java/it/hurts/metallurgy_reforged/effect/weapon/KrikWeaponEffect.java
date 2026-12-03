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

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class KrikWeaponEffect extends MetallurgyEffect {

	public KrikWeaponEffect()
	{
		super(ModMetals.KRIK);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Double damage on airborne targets, every hit makes the target levitate briefly */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (!target.onGround())
		{
			event.setAmount(event.getAmount() * 2);
			for (int i = 0; i < 8; i++)
				spawnParticle(target, 2.5F);
		}
		target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 25));
	}
}
