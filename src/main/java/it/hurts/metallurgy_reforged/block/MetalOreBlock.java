/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.block;

import it.hurts.metallurgy_reforged.config.ClientConfig;
import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class MetalOreBlock extends Block {

	private final Metal metal;
	private final OreVariant variant;

	public MetalOreBlock(Metal metal, OreVariant variant)
	{
		super(BlockBehaviour.Properties.of()
				.mapColor(variant.getMapColor())
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(metal.getStats().hardness() + variant.getExtraHardness(), metal.getStats().blastResistance())
				.sound(variant.getSound())
				.requiresCorrectToolForDrops()
				// 1.12.2 "enableOreLight": high tier ores glow slightly
				.lightLevel(state -> metal.getStats().oreHarvest() >= 5 ? 5 : 0));
		this.metal = metal;
		this.variant = variant;
	}

	/**
	 * 1.12.2 BlockOre.spawnParticles: ores of harvest level 2+ emit particles in the metal colour on their exposed
	 * faces (audit PAR-004). 1.12.2 used its own textured particle; vanilla dust particles tinted like it are used here.
	 */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
	{
		if (metal.getStats().oreHarvest() <= 1 || !MetallurgyConfig.get(ClientConfig.ORE_PARTICLES))
			return;
		int c = metal.getStats().color();
		DustParticleOptions dust = new DustParticleOptions(new org.joml.Vector3f((c >> 16 & 0xFF) / 255F, (c >> 8 & 0xFF) / 255F, (c & 0xFF) / 255F), 0.8F);
		for (Direction dir : Direction.values())
		{
			BlockPos side = pos.relative(dir);
			if (level.getBlockState(side).isSolidRender(level, side))
				continue;
			Direction.Axis axis = dir.getAxis();
			double x = axis == Direction.Axis.X ? 0.5 + 0.5625 * dir.getStepX() : random.nextFloat();
			double y = axis == Direction.Axis.Y ? 0.5 + 0.5625 * dir.getStepY() : random.nextFloat();
			double z = axis == Direction.Axis.Z ? 0.5 + 0.5625 * dir.getStepZ() : random.nextFloat();
			level.addParticle(dust, pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0, 0, 0);
		}
	}

	public OreVariant getVariant()
	{
		return variant;
	}

	public Metal getMetal()
	{
		return metal;
	}
}
