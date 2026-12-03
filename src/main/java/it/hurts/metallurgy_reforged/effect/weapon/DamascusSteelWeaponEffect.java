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
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;

public class DamascusSteelWeaponEffect extends MetallurgyEffect {

	public DamascusSteelWeaponEffect()
	{
		super(ModMetals.DAMASCUS_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Brilliance: mobs killed drop three times the experience (+2) */
	@SubscribeEvent
	public void onExperienceDrop(LivingExperienceDropEvent event)
	{
		if (event.getEntity() instanceof Player || event.getAttackingPlayer() == null || !canBeApplied(event.getAttackingPlayer()))
			return;
		event.setDroppedExperience(event.getDroppedExperience() * 3 + 2);
		for (int i = 0; i < 6; i++)
			spawnParticle(event.getEntity(), 2F);
	}
}
