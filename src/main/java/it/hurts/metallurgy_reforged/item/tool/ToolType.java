/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item.tool;

import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;

public enum ToolType {

	AXE("axe"),
	HOE("hoe"),
	PICKAXE("pickaxe"),
	SHOVEL("shovel"),
	SWORD("sword");

	private final String suffix;

	ToolType(String suffix)
	{
		this.suffix = suffix;
	}

	public String getSuffix()
	{
		return suffix;
	}

	public Item create(Metal metal, Tier tier)
	{
		Item.Properties props = new Item.Properties();
		float damage = tier.getAttackDamageBonus();
		return switch (this)
		{
			// Same final values as the 1.12.2 classes. Note that 1.20.1 adds the tier damage bonus on top of the
			// modifier, while 1.12.2 ItemAxe/ItemHoe used absolute values, so that bonus is subtracted here.
			case AXE -> new MetalTools.Axe(metal, tier, damage * 1.25F + 3.0F - damage, -2.5F - damage / 10F, props);
			case HOE -> new MetalTools.Hoe(metal, tier, -Math.round(damage), damage - 3.0F, props);
			case PICKAXE -> new MetalTools.Pickaxe(metal, tier, 1, -2.8F, props);
			case SHOVEL -> new MetalTools.Shovel(metal, tier, 1.5F, -3.0F, props);
			case SWORD -> new MetalTools.Sword(metal, tier, 3, -2.4F, props);
		};
	}
}
