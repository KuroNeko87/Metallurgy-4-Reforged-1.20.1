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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class AstralSilverToolEffect extends MetallurgyEffect {

	public AstralSilverToolEffect()
	{
		super(ModMetals.ASTRAL_SILVER);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Extraterrestrial: double mining speed outside the Overworld */
	@SubscribeEvent
	public void onBreakSpeed(PlayerEvent.BreakSpeed event)
	{
		Player player = event.getEntity();
		if (!canBeApplied(player) || player.level().dimension() == Level.OVERWORLD || player.getMainHandItem().getDestroySpeed(event.getState()) <= 1)
			return;
		event.setNewSpeed(event.getOriginalSpeed() * 2);
		event.getPosition().ifPresent(pos -> spawnParticle(player.level(), pos, 1F));
	}
}
