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

import net.minecraft.world.entity.MobType;

public class PlatinumWeaponEffect extends MetallurgyEffect {

	public PlatinumWeaponEffect()
	{
		super(ModMetals.PLATINUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** +4 damage against undead, setting them on fire */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (target.getMobType() == MobType.UNDEAD)
		{
			event.setAmount(event.getAmount() + 4F);
			target.setSecondsOnFire(4);
			for (int i = 0; i < 20; i++)
				spawnParticle(target.level(), target.getX(), target.getEyeY(), target.getZ(), 1.3F);
		}
	}
}
