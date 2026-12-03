/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Port of 1.12.2 NearFortressSpawn (audit WG-003): passes only when a start of the given structure lies within
 * max_distance blocks (horizontal) of the chunk's corner, the same measure 1.12.2 used with findNearestStructure.
 * <p>
 * Only structure starts stored in already generated neighbour chunks are read (no chunk is loaded or generated),
 * which during the features step covers every chunk within the 8 chunk generation margin.
 */
public class NearStructureFilter extends PlacementFilter {

	public static final Codec<NearStructureFilter> CODEC = RecordCodecBuilder.create(i -> i.group(
			ResourceKey.codec(Registries.STRUCTURE).fieldOf("structure").forGetter(f -> f.structure),
			Codec.intRange(1, 128).fieldOf("max_distance").forGetter(f -> f.maxDistance)
	).apply(i, NearStructureFilter::new));

	private final ResourceKey<Structure> structure;
	private final int maxDistance;

	public NearStructureFilter(ResourceKey<Structure> structure, int maxDistance)
	{
		this.structure = structure;
		this.maxDistance = maxDistance;
	}

	@Override
	protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos)
	{
		WorldGenLevel level = context.getLevel();
		Structure target = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(structure);
		if (target == null)
			return false;
		int originX = pos.getX() & ~15, originZ = pos.getZ() & ~15;
		int cx = originX >> 4, cz = originZ >> 4;
		int radius = (maxDistance >> 4) + 1;
		long maxSq = (long) maxDistance * maxDistance;
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				long ox = ((cx + dx) << 4) + 8 - originX, oz = ((cz + dz) << 4) + 8 - originZ;
				if (ox * ox + oz * oz >= maxSq)
					continue;
				ChunkAccess chunk = level.getChunk(cx + dx, cz + dz, ChunkStatus.STRUCTURE_STARTS, false);
				if (chunk == null)
					continue;
				StructureStart start = chunk.getStartForStructure(target);
				if (start != null && start.isValid())
					return true;
			}
		}
		return false;
	}

	@Override
	public PlacementModifierType<?> type()
	{
		return ModPlacements.NEAR_STRUCTURE.get();
	}
}
