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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SanguiniteToolEffect extends MetallurgyEffect {

	public SanguiniteToolEffect()
	{
		super(ModMetals.SANGUINITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Right click: pay 6 health to repair the tool a bit and overclock it (75% faster) during the cooldown */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		ItemStack tool = player.getMainHandItem();
		if (!canBeApplied(player) || player.getCooldowns().isOnCooldown(tool.getItem()))
			return;
		player.hurt(level.damageSources().wither(), 6);
		player.playSound(SoundEvents.ENDER_DRAGON_GROWL, 0.75F, 2F);
		tool.setDamageValue(Math.max(tool.getDamageValue() - 6, 0));
		player.getCooldowns().addCooldown(tool.getItem(), 16 * 20);
	}

	@SubscribeEvent
	public void boostHarvest(PlayerEvent.BreakSpeed event)
	{
		Player player = event.getEntity();
		if (canBeApplied(player) && player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem()))
		{
			event.setNewSpeed(event.getOriginalSpeed() * 1.75F);
			event.getPosition().ifPresent(pos -> spawnParticle(player.level(), pos, 2F));
			ModTriggers.fire(ModTriggers.OVERCLOCKED_TOOLS, player);
		}
	}
}
