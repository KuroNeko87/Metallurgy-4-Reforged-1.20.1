/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import it.hurts.metallurgy_reforged.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/**
 * Right-click the top with metal blocks, the sides with fuel. No GUI (same as 1.12.2).
 * Breaking it keeps its contents in the dropped item (loot table copies the block entity data).
 */
public class SublimationChamberBlock extends MachineBlock {

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
	{
		return new SublimationChamberBlockEntity(pos, state);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		ItemStack held = player.getItemInHand(hand);
		if (held.isEmpty() || !(level.getBlockEntity(pos) instanceof SublimationChamberBlockEntity chamber))
			return InteractionResult.PASS;
		Direction face = hit.getDirection();
		boolean inserted;
		if (face == Direction.UP)
			inserted = chamber.insertMetal(held, level.isClientSide);
		else if (face != Direction.DOWN)
			inserted = chamber.insertFuel(held, level.isClientSide);
		else
			inserted = false;
		return inserted ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
	{
		super.setPlacedBy(level, pos, state, placer, stack);
		if (level.getBlockEntity(pos) instanceof SublimationChamberBlockEntity chamber && chamber.getEffect() != null)
			level.setBlock(pos, state.setValue(LIT, true), 3);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved)
	{
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SublimationChamberBlockEntity chamber)
			chamber.clearEffect();
		super.onRemove(state, level, pos, newState, moved);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
	{
		if (!state.getValue(LIT) || !(level.getBlockEntity(pos) instanceof SublimationChamberBlockEntity chamber) || chamber.getEffect() == null)
			return;
		int color = chamber.getEffect().getEffect().getColor();
		double r = (color >> 16 & 255) / 255D, g = (color >> 8 & 255) / 255D, b = (color & 255) / 255D;
		for (Direction facing : Direction.Plane.HORIZONTAL)
		{
			for (int i = 0; i < 3; i++)
			{
				double x = pos.getX() + 0.3 + random.nextFloat() * 0.4 + facing.getStepX() * 0.5;
				double y = pos.getY() + 0.1 + random.nextFloat() * 0.3;
				double z = pos.getZ() + 0.3 + random.nextFloat() * 0.4 + facing.getStepZ() * 0.5;
				level.addParticle(ParticleTypes.ENTITY_EFFECT, x, y, z, r, g, b);
			}
		}
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
	{
		if (level.isClientSide)
			return MachineTickers.clientChamber == null ? null : createTickerHelper(type, ModBlockEntities.SUBLIMATION_CHAMBER.get(), MachineTickers.clientChamber);
		return createTickerHelper(type, ModBlockEntities.SUBLIMATION_CHAMBER.get(), SublimationChamberBlockEntity::serverTick);
	}
}
