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
import it.hurts.metallurgy_reforged.effect.OreDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CarmotToolEffect extends MetallurgyEffect implements ProgressiveEffect {

	public CarmotToolEffect()
	{
		super(ModMetals.CARMOT);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Vein Miner: breaking a block also breaks the same blocks around it, in expanding rings */
	@SubscribeEvent
	public void harvestBlocks(BlockEvent.BreakEvent event)
	{
		Player player = event.getPlayer();
		if (!canBeApplied(player) || player.level().isClientSide)
			return;
		ItemStack tool = player.getMainHandItem();
		if (!canToolHarvest(tool, event.getState(), player.level(), event.getPos()) || player.getCooldowns().isOnCooldown(tool.getItem()))
			return;
		EffectBundle bundle = getBundle(player);
		bundle.setBlockInfo(event.getPos(), event.getState());
		bundle.setEffectStack(tool, player);
		bundle.incrementStep(player);
		int cooldown = (bundle.getMaxSteps() - Math.max(0, OreDrops.requiredLevel(event.getState()) - 2) + 3) * bundle.stepTickDelay;
		player.getCooldowns().addCooldown(tool.getItem(), cooldown);
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		EffectBundle bundle = getBundle(player);
		BlockPos pos = bundle.getPos();
		BlockState state = bundle.getState();
		if (level.isClientSide || pos == null || state == null)
			return;
		if (step > maxSteps - Math.max(0, OreDrops.requiredLevel(state) - 2) || effectStack.isEmpty())
		{
			bundle.resetProgress(player);
			return;
		}
		for (int x = -step - 1; x < step + 1; x++)
			for (int y = -step - 1; y < step + 1; y++)
				for (int z = -step - 1; z < step + 1; z++)
				{
					BlockPos target = pos.offset(x, y, z);
					if (Math.ceil(Math.sqrt(target.distSqr(pos))) == step && level.getBlockState(target).is(state.getBlock()))
					{
						level.destroyBlock(target, true, player);
						effectStack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
					}
				}
		level.playSound(null, pos, SoundEvents.BLAZE_HURT, SoundSource.BLOCKS, 1.5F, (8 - step) / 6F);
	}
}
