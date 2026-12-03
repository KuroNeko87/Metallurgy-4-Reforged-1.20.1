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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ElectrumToolEffect extends MetallurgyEffect {

	public ElectrumToolEffect()
	{
		super(ModMetals.ELECTRUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	public static final String VOLTAGE = "voltage_control";

	/** Overvoltage (right click to toggle): 4x mining speed, but every block costs 4 extra durability */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		if (!canBeApplied(player))
			return;
		ItemStack tool = player.getItemInHand(hand);
		CompoundTag tag = tool.getOrCreateTag();
		boolean enabled = !tag.getBoolean(VOLTAGE);
		tag.putBoolean(VOLTAGE, enabled);
		if (level.isClientSide)
			level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1F, enabled ? 1F : 0.5F, false);
	}

	@SubscribeEvent
	public void extraWear(BlockEvent.BreakEvent event)
	{
		ItemStack tool = event.getPlayer().getMainHandItem();
		if (canBeApplied(event.getPlayer()) && tool.hasTag() && tool.getTag().getBoolean(VOLTAGE))
		{
			tool.hurtAndBreak(4, event.getPlayer(), p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
			ModTriggers.fire(ModTriggers.OVERCLOCKED_TOOLS, event.getPlayer());
		}
	}

	@SubscribeEvent
	public void increaseBreakSpeed(PlayerEvent.BreakSpeed event)
	{
		ItemStack tool = event.getEntity().getMainHandItem();
		if (canBeApplied(event.getEntity()) && tool.hasTag() && tool.getTag().getBoolean(VOLTAGE))
			event.setNewSpeed(event.getOriginalSpeed() * 4);
	}
}
