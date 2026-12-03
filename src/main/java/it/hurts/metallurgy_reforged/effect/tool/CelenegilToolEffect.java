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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.level.BlockEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CelenegilToolEffect extends MetallurgyEffect implements ProgressiveEffect {

	public CelenegilToolEffect()
	{
		super(ModMetals.CELENEGIL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Rush: breaking blocks quickly builds up haste, and past 5 blocks in a row the tool stops wearing out */
	@SubscribeEvent
	public void breakBlock(BlockEvent.BreakEvent event)
	{
		Player player = event.getPlayer();
		if (!canBeApplied(player) || player.level().isClientSide)
			return;
		EffectBundle data = getBundle(player);
		int broken = data.getInt("broken_blocks");
		if (broken >= 5)
		{
			int amplifier = broken >= 60 ? 2 : broken >= 15 ? 1 : 0;
			player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 30, amplifier));
			ItemStack tool = player.getMainHandItem();
			data.put("durability", tool.getDamageValue());
			data.setEffectStack(tool, player);
		}
		else
			player.level().playSound(null, player.blockPosition(), SoundEvents.EGG_THROW, SoundSource.PLAYERS, 0.75F, 0.75F + (broken + 1) / 5F);
		data.put("inactive", false);
		data.put("broken_blocks", broken + 1);
		data.markDirty(player);
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		EffectBundle data = getBundle(player);
		if (step == 1)
			data.put("inactive", true);
		if (step == 3 && data.getBool("inactive"))
		{
			data.put("broken_blocks", 0);
			if (!level.isClientSide)
				level.playSound(null, player.blockPosition(), SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.PLAYERS, 0.75F, 0.75F);
		}
		if (!level.isClientSide && data.getInt("broken_blocks") > 5 && !effectStack.isEmpty() && data.getExtras().contains("durability"))
		{
			int old = data.getInt("durability");
			if (old != effectStack.getDamageValue())
				effectStack.setDamageValue(old);
		}
	}
}
