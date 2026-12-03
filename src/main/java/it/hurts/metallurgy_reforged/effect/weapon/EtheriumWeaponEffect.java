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
import net.minecraft.world.phys.Vec3;

public class EtheriumWeaponEffect extends MetallurgyEffect {

	public EtheriumWeaponEffect()
	{
		super(ModMetals.ETHERIUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Life Steal: 1 in 3 hits deals 2-4 extra damage and heals the attacker (absorption when at full health) */
	@SubscribeEvent
	public void onAttack(LivingDamageEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (attacker.getRandom().nextInt(3) != 0)
			return;
		float augment = 2 + attacker.getRandom().nextInt(3);
		event.setAmount(event.getAmount() + augment);
		if (attacker.getHealth() < attacker.getMaxHealth())
			attacker.heal(augment);
		else if (!attacker.hasEffect(MobEffects.ABSORPTION))
			attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 0));
		Vec3 targetCenter = target.position().add(0, target.getBbHeight() / 2, 0);
		for (int i = 0; i < 15; i++)
			spawnParticle(target.level(), targetCenter.x - 0.3 + Math.random() * 0.5, targetCenter.y - 0.3 + Math.random() * 0.5,
					targetCenter.z - 0.3 + Math.random() * 0.5, 2F);
	}
}
