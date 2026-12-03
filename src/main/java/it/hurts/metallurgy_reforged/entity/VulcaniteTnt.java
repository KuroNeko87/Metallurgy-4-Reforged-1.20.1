/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.entity;

import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Primed V.T.N.T.: power 6 explosion that cuts through stone much more easily (stone resistance / 7),
 * no fire. 1.20.1 TNT explosions already drop every block, as 1.12.2 V.T.N.T. did for minable blocks.
 */
public class VulcaniteTnt extends PrimedTnt {

	private static final ExplosionDamageCalculator STONE_CUTTER = new ExplosionDamageCalculator() {
		@Override
		public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, FluidState fluid)
		{
			Optional<Float> base = super.getBlockExplosionResistance(explosion, level, pos, state, fluid);
			if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) && state.getDestroySpeed(level, pos) >= 0)
				return base.map(resistance -> resistance / 7F);
			return base;
		}
	};

	public VulcaniteTnt(EntityType<? extends VulcaniteTnt> type, Level level)
	{
		super(type, level);
	}

	public VulcaniteTnt(Level level, double x, double y, double z, @Nullable LivingEntity igniter)
	{
		this(ModEntities.VULCANITE_TNT.get(), level);
		setPos(x, y, z);
		double angle = level.random.nextDouble() * Math.PI * 2;
		setDeltaMovement(-Math.sin(angle) * 0.02, 0.2, -Math.cos(angle) * 0.02);
		setFuse(80);
		xo = x;
		yo = y;
		zo = z;
	}

	@Override
	public void tick()
	{
		// vanilla would run its own power 4 explosion when the fuse runs out: take over on the last tick
		if (getFuse() <= 1)
		{
			discard();
			if (!level().isClientSide)
				vulcaniteExplosion();
			return;
		}
		super.tick();
	}

	private void vulcaniteExplosion()
	{
		level().explode(this, null, STONE_CUTTER, getX(), getY(0.0625), getZ(), 6F, false, Level.ExplosionInteraction.TNT);
	}

	public BlockState getRenderState()
	{
		return MiscBlocks.VULCANITE_TNT.get().defaultBlockState();
	}
}
