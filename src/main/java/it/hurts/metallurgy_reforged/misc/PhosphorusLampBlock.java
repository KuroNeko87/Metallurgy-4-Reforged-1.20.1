/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Phosphorus lantern: stands on the ground, hangs from the ceiling or sticks to a wall.
 * Prevents mobs from spawning within 8 blocks (see {@link PhosphorusLampData}); falls when it loses its support.
 */
public class PhosphorusLampBlock extends DirectionalBlock {

	private static final VoxelShape GROUND = box(4.8, 0, 4.8, 11.04, 8, 11.04);
	private static final VoxelShape HANGING = box(4.8, 2.08, 4.8, 11.04, 10.08, 11.04);
	private static final VoxelShape NORTH = box(4.8, 1.44, 7.2, 11.2, 9.6, 13.6);
	private static final VoxelShape SOUTH = box(4.8, 1.44, 2.4, 11.2, 9.6, 8.8);
	private static final VoxelShape WEST = box(7.2, 1.44, 4.8, 13.6, 9.6, 11.2);
	private static final VoxelShape EAST = box(2.4, 1.44, 4.8, 8.8, 9.6, 11.2);

	public PhosphorusLampBlock(Properties properties)
	{
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context)
	{
		Direction face = context.getClickedFace();
		if (isSupported(context.getLevel(), context.getClickedPos(), face))
			return defaultBlockState().setValue(FACING, face);
		return defaultBlockState();
	}

	private static boolean isSupported(LevelReader level, BlockPos pos, Direction facing)
	{
		BlockPos support = pos.relative(facing.getOpposite());
		return level.getBlockState(support).isFaceSturdy(level, support, facing);
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
	{
		return switch (state.getValue(FACING))
		{
			case NORTH -> NORTH;
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			case EAST -> EAST;
			case DOWN -> HANGING;
			default -> GROUND;
		};
	}

	@Override
	@SuppressWarnings("deprecation")
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving)
	{
		if (level instanceof ServerLevel server && !oldState.is(this))
		{
			PhosphorusLampData.get(server).add(pos);
			level.scheduleTick(pos, this, 2);
		}
	}

	@Override
	@SuppressWarnings("deprecation")
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving)
	{
		if (level instanceof ServerLevel server && !newState.is(this))
			PhosphorusLampData.get(server).remove(pos);
		super.onRemove(state, level, pos, newState, moving);
	}

	@Override
	@SuppressWarnings("deprecation")
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos)
	{
		level.scheduleTick(pos, this, 2);
		return state;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
	{
		if (isSupported(level, pos, state.getValue(FACING)))
			return;
		// 1.12.2: an unsupported lantern drops down and lands standing on the ground
		if (FallingBlock.isFree(level.getBlockState(pos.below())) && pos.getY() > level.getMinBuildHeight())
			FallingBlockEntity.fall(level, pos, state.setValue(FACING, Direction.UP));
		else if (isSupported(level, pos, Direction.UP))
			level.setBlockAndUpdate(pos, state.setValue(FACING, Direction.UP));
		else
			level.destroyBlock(pos, true);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.translatable("tooltip.metallurgy.phosphorus_lamp").withStyle(ChatFormatting.GRAY));
	}
}
