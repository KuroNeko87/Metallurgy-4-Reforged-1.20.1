/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

import javax.annotation.Nullable;

/**
 * Stats of a metal as read from materials.json
 *
 * @param oreHarvest harvest level needed for the ore, or -1 if the metal is an alloy (no ore)
 */
public record MetalStats(String name, float hardness, float blastResistance, int oreHarvest, int color,
                         @Nullable ArmorStats armor, @Nullable ToolStats tool) {

	public boolean isAlloy()
	{
		return oreHarvest < 0;
	}

	/**
	 * @return the "tier" of the metal: ore harvest level, or (for alloys) the tool harvest level
	 */
	public int tier()
	{
		if (oreHarvest >= 0)
			return oreHarvest;
		return tool != null ? tool.harvestLevel() : 1;
	}
}
