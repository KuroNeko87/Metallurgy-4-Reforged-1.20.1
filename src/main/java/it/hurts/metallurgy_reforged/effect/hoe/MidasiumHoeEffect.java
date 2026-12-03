/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.hoe;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

public class MidasiumHoeEffect extends MetallurgyEffect {

	public MidasiumHoeEffect()
	{
		super(ModMetals.MIDASIUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.HOE;
	}

	/** Right click a fully grown crop to harvest it */
	@SubscribeEvent
	public void harvestOnRightClick(PlayerInteractEvent.RightClickBlock event)
	{
		Player player = event.getEntity();
		BlockState state = event.getLevel().getBlockState(event.getPos());
		if (!canBeApplied(player) || !(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state))
			return;
		// NOTE: 1.12.2 also harvested crops that were not grown yet
		if (player instanceof ServerPlayer serverPlayer)
		{
			serverPlayer.gameMode.destroyBlock(event.getPos());
			event.getLevel().playSound(null, event.getPos(), SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 1F, 1F);
		}
		player.swing(event.getHand());
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
	}

	/** Midas touch: crops sometimes drop gold (seeds -> nuggets, produce -> ingots) */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		if (!(state.getBlock() instanceof CropBlock crop) || Math.random() > 0.35F + fortune * 0.15F)
			return;
		ItemStack seeds = crop.getCloneItemStack(level, pos, state);
		drops.replaceAll(stack -> new ItemStack(ItemStack.isSameItem(stack, seeds) ? Items.GOLD_NUGGET : Items.GOLD_INGOT, stack.getCount()));
		tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		for (int i = 0; i < 10; i++)
			spawnParticle(level, pos, 2F);
		level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1F, 1F);
	}
}
