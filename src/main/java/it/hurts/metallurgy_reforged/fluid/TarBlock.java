/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.fluid;

import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

import java.util.function.Supplier;

/**
 * Liquid tar: slows down everything inside it to a crawl, and an isolated source block slowly cools into tar ore.
 * NOTE: the cooling was described by 1.12.2 (JEI info) but its code was commented out; it is active here.
 */
public class TarBlock extends LiquidBlock {

	public TarBlock(Supplier<? extends FlowingFluid> fluid, Properties properties)
	{
		super(fluid, properties);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity)
	{
		entity.setDeltaMovement(entity.getDeltaMovement().scale(0.25));
	}

	@Override
	public boolean isRandomlyTicking(BlockState state)
	{
		return getFluidState(state).isSource();
	}

	@Override
	@SuppressWarnings("deprecation")
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
	{
		if (!getFluidState(state).isSource())
			return;
		for (Direction direction : Direction.values())
		{
			BlockState neighbour = level.getBlockState(pos.relative(direction));
			if (neighbour.is(this) && getFluidState(neighbour).isSource())
				return;
		}
		level.setBlockAndUpdate(pos, MiscBlocks.TAR_ORE.get().defaultBlockState());
	}
}
