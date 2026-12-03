/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Advances the progressive effects of every player (both sides, like 1.12.2) */
@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID)
public final class ProgressiveEffectsHandler {

	private ProgressiveEffectsHandler() {}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.START)
			return;
		Player player = event.player;
		PlayerEffectData data = player.getCapability(PlayerEffectData.CAPABILITY).orElse(null);
		if (data == null)
			return;
		for (MetallurgyEffect effect : MetallurgyEffects.all())
		{
			if (!(effect instanceof ProgressiveEffect progressive))
				continue;
			EffectBundle bundle = data.bundle(progressive.getKey());
			if (bundle == null || !bundle.isEffectInProgress())
				continue;
			if (player.level().getGameTime() >= bundle.getPrevStepTime() + bundle.stepTickDelay)
			{
				progressive.onStep(player.level(), player, bundle.getEffectStack(), bundle.getMaxSteps(), bundle.getCurrentStep());
				if (bundle.isEffectInProgress())
				{
					bundle.incrementStep(null);
					bundle.updateTimeStamp(player);
				}
			}
		}
	}
}
