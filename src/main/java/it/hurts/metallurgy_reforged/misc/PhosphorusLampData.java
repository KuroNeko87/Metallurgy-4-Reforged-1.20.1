/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per-dimension list of phosphorus lamps (port of PhosphorusLampSavedData). Lamps are also indexed by chunk so a
 * spawn check only looks at the chunks in range (audit PRF-003).
 */
public class PhosphorusLampData extends SavedData {

	private static final String NAME = "metallurgy_phosphorus_lamps";

	private final LongSet lamps = new LongOpenHashSet();
	private final Long2ObjectOpenHashMap<LongSet> byChunk = new Long2ObjectOpenHashMap<>();

	public static PhosphorusLampData get(ServerLevel level)
	{
		return level.getDataStorage().computeIfAbsent(PhosphorusLampData::load, PhosphorusLampData::new, NAME);
	}

	private static PhosphorusLampData load(CompoundTag tag)
	{
		PhosphorusLampData data = new PhosphorusLampData();
		for (long pos : tag.getLongArray("lamps"))
			data.index(pos);
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag)
	{
		tag.putLongArray("lamps", lamps.toLongArray());
		return tag;
	}

	private static long chunkKey(long pos)
	{
		return ChunkPos.asLong(BlockPos.getX(pos) >> 4, BlockPos.getZ(pos) >> 4);
	}

	private boolean index(long pos)
	{
		if (!lamps.add(pos))
			return false;
		byChunk.computeIfAbsent(chunkKey(pos), k -> new LongOpenHashSet()).add(pos);
		return true;
	}

	private boolean unindex(long pos)
	{
		if (!lamps.remove(pos))
			return false;
		LongSet inChunk = byChunk.get(chunkKey(pos));
		if (inChunk != null && inChunk.remove(pos) && inChunk.isEmpty())
			byChunk.remove(chunkKey(pos));
		return true;
	}

	public void add(BlockPos pos)
	{
		if (index(pos.asLong()))
			setDirty();
	}

	public void remove(BlockPos pos)
	{
		if (unindex(pos.asLong()))
			setDirty();
	}

	public boolean isNearLamp(ServerLevel level, BlockPos pos)
	{
		if (lamps.isEmpty())
			return false;
		int range = MetallurgyConfig.get(MetallurgyConfig.LANTERN_RANGE);
		double rangeSq = (double) range * range;
		LongArrayList stale = null;
		boolean near = false;
		search:
		for (int cx = (pos.getX() - range) >> 4; cx <= (pos.getX() + range) >> 4; cx++)
		{
			for (int cz = (pos.getZ() - range) >> 4; cz <= (pos.getZ() + range) >> 4; cz++)
			{
				LongSet inChunk = byChunk.get(ChunkPos.asLong(cx, cz));
				if (inChunk == null)
					continue;
				for (long l : inChunk)
				{
					BlockPos lamp = BlockPos.of(l);
					if (lamp.distSqr(pos) > rangeSq || !level.isLoaded(lamp))
						continue;
					// a lamp removed without block callbacks (external editors) is forgotten here (audit PER-004)
					if (!(level.getBlockState(lamp).getBlock() instanceof PhosphorusLampBlock))
					{
						if (stale == null)
							stale = new LongArrayList();
						stale.add(l);
						continue;
					}
					near = true;
					break search;
				}
			}
		}
		if (stale != null)
		{
			for (int i = 0; i < stale.size(); i++)
				unindex(stale.getLong(i));
			setDirty();
		}
		return near;
	}
}
