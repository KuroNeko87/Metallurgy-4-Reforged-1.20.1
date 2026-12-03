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
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;

public class AmordrineArmorEffect extends MetallurgyEffect {

	public AmordrineArmorEffect()
	{
		super(ModMetals.AMORDRINE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Extra jumps in mid air (one per armor piece), no fall damage while using them. The jump key is read by MachineClient's input handler. */
	@SubscribeEvent
	public void resetJumps(LivingEvent.LivingTickEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || !canBeApplied(player))
			return;
		PlayerEffectData data = PlayerEffectData.get(player);
		if (data.amordrineJumps > 0)
		{
			player.fallDistance = 0;
			if (player.onGround())
				data.amordrineJumps = 0;
		}
	}
}
