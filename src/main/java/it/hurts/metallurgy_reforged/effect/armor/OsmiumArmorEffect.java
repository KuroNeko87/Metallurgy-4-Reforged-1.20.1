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
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

public class OsmiumArmorEffect extends MetallurgyEffect {

	public OsmiumArmorEffect()
	{
		super(ModMetals.OSMIUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Attackers get knocked back */
	@SubscribeEvent
	public void reverseKnockback(LivingDamageEvent event)
	{
		LivingEntity armored = event.getEntity();
		int level = getLevel(armored);
		if (level == 0 || !(event.getSource().getDirectEntity() instanceof LivingEntity attacker))
			return;
		double xDiff = armored.getX() - attacker.getX();
		double zDiff = armored.getZ() - attacker.getZ();
		while (xDiff * xDiff + zDiff * zDiff < 1.0E-4D)
		{
			xDiff = (Math.random() - Math.random()) * 0.01D;
			zDiff = (Math.random() - Math.random()) * 0.01D;
		}
		attacker.knockback(0.3F * level, xDiff, zDiff);
	}
}
