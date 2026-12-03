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

public class DeepIronWeaponEffect extends MetallurgyEffect {

	public DeepIronWeaponEffect()
	{
		super(ModMetals.DEEP_IRON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** +6 damage while the attacker is in water */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (attacker.isInWater())
		{
			event.setAmount(event.getAmount() + 6);
			for (int i = 0; i < 5; i++)
				spawnParticle(target, 0.6F);
		}
	}
}
