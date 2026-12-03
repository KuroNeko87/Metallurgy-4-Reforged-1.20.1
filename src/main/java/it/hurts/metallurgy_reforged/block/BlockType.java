/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.block;

import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public enum BlockType {

	BLOCK("block"),
	ENGRAVED_BLOCK("engraved_block"),
	LARGE_BRICKS("large_bricks"),
	BRICKS("bricks"),
	CRYSTAL("crystals"),
	HAZARD_BLOCK("hazard_block"),
	GLASS("reinforced_glass");

	private final String suffix;

	BlockType(String suffix)
	{
		this.suffix = suffix;
	}

	public String getSuffix()
	{
		return suffix;
	}

	public Block create(Metal metal)
	{
		// 1.12.2: raw metal blocks had hardness 5, decorative variants 2; resistance from materials.json
		return create(this == BLOCK ? 5.0F : 2.0F, metal.getStats().blastResistance());
	}

	public Block create(float hardness, float blastResistance)
	{
		BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL)
				.strength(hardness, blastResistance)
				.sound(SoundType.METAL)
				.requiresCorrectToolForDrops();

		if (this == GLASS)
		{
			return new GlassBlock(props.sound(SoundType.GLASS).noOcclusion()
					.isValidSpawn((state, level, pos, entity) -> false)
					.isRedstoneConductor((state, level, pos) -> false)
					.isSuffocating((state, level, pos) -> false)
					.isViewBlocking((state, level, pos) -> false));
		}
		return new Block(props);
	}
}
