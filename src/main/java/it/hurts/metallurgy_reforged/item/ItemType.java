/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item;

public enum ItemType {

	INGOT("ingot"),
	DUST("dust"),
	NUGGET("nugget");

	private final String suffix;

	ItemType(String suffix)
	{
		this.suffix = suffix;
	}

	public String getSuffix()
	{
		return suffix;
	}
}
