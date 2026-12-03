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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;

public class KalendriteToolEffect extends MetallurgyEffect {

	public KalendriteToolEffect()
	{
		super(ModMetals.KALENDRITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Breaking blocks while hurt heals you, at the cost of extra durability */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void blockBreakHeal(BlockEvent.BreakEvent event)
	{
		Player player = event.getPlayer();
		if (!canBeApplied(player) || event.isCanceled() || player.level().isClientSide || player.getHealth() >= player.getMaxHealth())
			return;
		int durabilityDelta = Math.round((player.getMaxHealth() - player.getHealth()) / 2);
		player.getMainHandItem().hurtAndBreak(durabilityDelta, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		player.heal(1F);
		for (int i = 0; i < 16; i++)
			spawnParticle(player, 2.5F);
	}
}
