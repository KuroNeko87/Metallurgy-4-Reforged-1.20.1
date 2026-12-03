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
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;

public class EximiteArmorEffect extends MetallurgyEffect {

	public EximiteArmorEffect()
	{
		super(ModMetals.EXIMITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Full set: shulkers ignore you and look for someone else */
	@SubscribeEvent
	public void onShulkerTarget(LivingChangeTargetEvent event)
	{
		if (!(event.getEntity() instanceof Shulker shulker) || event.getNewTarget() == null || getLevel(event.getNewTarget()) < 4)
			return;
		Player newTarget = shulker.level().getNearestPlayer(
				TargetingConditions.forCombat().range(16).selector(player -> getLevel(player) < 4), shulker);
		event.setNewTarget(newTarget);
		for (int i = 0; i < 20; i++)
			spawnParticle(shulker, 4F);
	}
}
