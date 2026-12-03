/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.tool;

import it.hurts.metallurgy_reforged.advancement.ModTriggers;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CeruclaseToolEffect extends MetallurgyEffect {

	public CeruclaseToolEffect()
	{
		super(ModMetals.CERUCLASE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Cold Snap: instantly mines the blocks the tool is meant for */
	@SubscribeEvent
	public void instaMine(PlayerEvent.BreakSpeed event)
	{
		Player player = event.getEntity();
		if (!canBeApplied(player) || !player.hasCorrectToolForDrops(event.getState()))
			return;
		if (player.getMainHandItem().getDestroySpeed(event.getState()) > 1F)
		{
			event.setNewSpeed(100F);
			ModTriggers.fire(ModTriggers.LOW_TEMPERATURES, player);
		}
	}
}
