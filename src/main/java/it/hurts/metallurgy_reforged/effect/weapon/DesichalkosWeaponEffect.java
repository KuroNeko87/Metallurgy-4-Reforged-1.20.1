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

public class DesichalkosWeaponEffect extends MetallurgyEffect {

	public DesichalkosWeaponEffect()
	{
		super(ModMetals.DESICHALKOS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Ignores armor and protection: the damage goes straight to health */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		float amount = event.getAmount();
		target.getCombatTracker().recordDamage(event.getSource(), amount);
		float absorbed = Math.min(target.getAbsorptionAmount(), amount);
		target.setAbsorptionAmount(target.getAbsorptionAmount() - absorbed);
		target.setHealth(target.getHealth() - (amount - absorbed));
		for (int i = 0; i < 30; i++)
			spawnParticle(target, 2F);
		event.setAmount(0F);
	}
}
