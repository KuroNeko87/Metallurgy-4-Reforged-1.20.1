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

import net.minecraft.world.level.Level;

public class AstralSilverWeaponEffect extends MetallurgyEffect {

	public AstralSilverWeaponEffect()
	{
		super(ModMetals.ASTRAL_SILVER);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Extraterrestrial: 45% more damage outside the Overworld */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (target.level().dimension() != Level.OVERWORLD)
		{
			event.setAmount(event.getAmount() * 1.45F);
			for (int i = 0; i < 10; i++)
				spawnParticle(target, 1.5F);
		}
	}
}
