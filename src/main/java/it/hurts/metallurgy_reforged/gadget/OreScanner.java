/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import it.hurts.metallurgy_reforged.block.OreVariant;
import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/** Which ore blocks belong to a metal (for the metal detector) */
public final class OreScanner {

	private OreScanner() {}

	public static List<Block> oresOf(Metal metal)
	{
		List<Block> ores = new ArrayList<>();
		if (metal.isVanillaBased() && metal.getName().equals("copper"))
		{
			ores.add(Blocks.COPPER_ORE);
			ores.add(Blocks.DEEPSLATE_COPPER_ORE);
			return ores;
		}
		for (OreVariant variant : OreVariant.values())
			if (metal.getOre(variant) != null)
				ores.add(metal.getOre(variant));
		return ores;
	}

	public static boolean hasOres(Metal metal)
	{
		return !oresOf(metal).isEmpty();
	}
}
