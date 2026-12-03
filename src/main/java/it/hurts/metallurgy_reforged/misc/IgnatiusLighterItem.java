/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Flint and Ignatius: a flint and steel that primes TNT instantly; sneak-use sets a 3x3 patch of fire in front of the player.
 */
public class IgnatiusLighterItem extends FlintAndSteelItem {

	public IgnatiusLighterItem(Properties properties)
	{
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		Player player = context.getPlayer();
		if (player == null)
			return super.useOn(context);
		if (igniteTnt(context))
			return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
		if (!player.isShiftKeyDown())
			return super.useOn(context);

		Level level = context.getLevel();
		BlockPos target = context.getClickedPos().relative(context.getClickedFace());
		if (!player.mayUseItemAt(target, context.getClickedFace(), context.getItemInHand()))
			return InteractionResult.FAIL;
		level.playSound(player, target, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1F, level.random.nextFloat() * 0.4F + 0.8F);
		if (level.random.nextBoolean())
			fireArea(level, target, player);
		damage(context, 5);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	protected boolean igniteTnt(UseOnContext context)
	{
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof TntBlock tnt))
			return false;
		tnt.onCaughtFire(state, level, pos, context.getClickedFace(), context.getPlayer());
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
		damage(context, 1);
		return true;
	}

	/** 3x3 fire patch one block further in the player's facing direction */
	protected static void fireArea(Level level, BlockPos start, Player player)
	{
		if (level.isClientSide)
			return;
		BlockPos centre = start.relative(player.getDirection());
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
			{
				BlockPos pos = centre.offset(x, 0, z);
				if (level.isEmptyBlock(pos) && BaseFireBlock.canBePlacedAt(level, pos, player.getDirection()))
					level.setBlock(pos, BaseFireBlock.getState(level, pos), 11);
			}
	}

	protected static void damage(UseOnContext context, int amount)
	{
		Player player = context.getPlayer();
		ItemStack stack = context.getItemInHand();
		if (player != null && !player.getAbilities().instabuild)
			stack.hurtAndBreak(amount, player, p -> p.broadcastBreakEvent(context.getHand()));
	}
}
