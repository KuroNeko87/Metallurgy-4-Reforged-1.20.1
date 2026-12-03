/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import it.hurts.metallurgy_reforged.item.tool.ToolType;

import java.util.EnumSet;
import java.util.Set;

/** Which items of a metal an effect applies to (same groups as 1.12.2 EnumEffectCategory) */
public enum EffectCategory {

	TOOL(ToolType.AXE, ToolType.PICKAXE, ToolType.SHOVEL),
	ARMOR(),
	WEAPON(ToolType.AXE, ToolType.SWORD),
	ALL(ToolType.AXE, ToolType.PICKAXE, ToolType.HOE, ToolType.SHOVEL, ToolType.SWORD),
	HOE(ToolType.HOE),
	PICKAXE(ToolType.PICKAXE),
	SWORD(ToolType.SWORD);

	private final Set<ToolType> tools;

	EffectCategory(ToolType... tools)
	{
		this.tools = tools.length == 0 ? EnumSet.noneOf(ToolType.class) : EnumSet.of(tools[0], tools);
	}

	public Set<ToolType> getTools()
	{
		return tools;
	}

	public boolean appliesToArmor()
	{
		return this == ARMOR || this == ALL;
	}

	/** Lower-case name, used in lang keys and config keys */
	public String key()
	{
		return name().toLowerCase();
	}
}
