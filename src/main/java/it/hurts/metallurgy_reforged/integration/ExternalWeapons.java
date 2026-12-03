/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration;

import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.item.Item;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Weapons added through integrations (Spartan Weaponry) that are made of a single Metallurgy metal.
 * They count as swords of that metal for the Metallurgy weapon effects and tooltips.
 */
public final class ExternalWeapons {

	private static final Map<Item, Metal> WEAPONS = new IdentityHashMap<>();

	private ExternalWeapons() {}

	public static void register(Item item, Metal metal)
	{
		WEAPONS.put(item, metal);
	}

	@Nullable
	public static Metal metalOf(Item item)
	{
		return WEAPONS.get(item);
	}
}
