/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration;

import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.item.Item;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Gear added through integrations (e.g. Farmer's Delight knives) that is repaired with a Metallurgy ingot.
 * Unlike {@link ExternalWeapons}, being listed here grants no metal effects; it only feeds displays such as the JEI anvil page.
 * Holds plain {@link Item}s so readers never load the optional mod's classes.
 */
public final class ExternalGear {

	private static final Map<Item, Metal> GEAR = new IdentityHashMap<>();

	private ExternalGear() {}

	public static void register(Item item, Metal metal)
	{
		GEAR.put(item, metal);
	}

	public static Map<Item, Metal> all()
	{
		return Collections.unmodifiableMap(GEAR);
	}
}
