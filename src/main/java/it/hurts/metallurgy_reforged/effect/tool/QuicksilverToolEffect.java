/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.tool;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class QuicksilverToolEffect extends MetallurgyEffect {

	public QuicksilverToolEffect()
	{
		super(ModMetals.QUICKSILVER);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Every block the tool can harvest breaks in the same time, whatever its hardness */
	@SubscribeEvent
	public void normalizeBreakSpeed(PlayerEvent.BreakSpeed event)
	{
		Player player = event.getEntity();
		if (!canBeApplied(player) || event.getPosition().isEmpty())
			return;
		BlockPos pos = event.getPosition().get();
		if (canToolHarvest(player.getMainHandItem(), event.getState(), player.level(), pos))
		{
			event.setNewSpeed(event.getOriginalSpeed() * event.getState().getDestroySpeed(player.level(), pos) / 2F);
			spawnParticle(player.level(), pos, 1F);
		}
	}
}
