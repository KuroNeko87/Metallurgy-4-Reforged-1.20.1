/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.all;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;

public class SanguiniteEffect extends MetallurgyEffect {

	public SanguiniteEffect()
	{
		super(ModMetals.SANGUINITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Deceitful: sanguinite tools and armor are lost when you die */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void removeOnDeath(LivingDropsEvent event)
	{
		if (event.getEntity() instanceof Player && isEnabled())
			event.getDrops().removeIf(drop -> AmordrineEffect.isEquipment(drop.getItem(), metal));
	}
}
