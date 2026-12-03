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
import net.minecraftforge.event.entity.living.LivingEvent;

public class HepatizonArmorEffect extends MetallurgyEffect {

	public HepatizonArmorEffect()
	{
		super(ModMetals.HEPATIZON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Shadow Walker: mobs notice you from shorter distances */
	@SubscribeEvent
	public void decreaseVisibility(LivingEvent.LivingVisibilityEvent event)
	{
		int level = getLevel(event.getEntity());
		if (level > 0)
			event.modifyVisibility(1 - (level / 4.0 / 1.25));
	}
}
