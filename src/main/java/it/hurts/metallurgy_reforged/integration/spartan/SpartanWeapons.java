/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.spartan;

import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Spartan Weaponry integration entry point. This class never touches Spartan Weaponry classes, so it is safe to load
 * without the mod; {@link SpartanIntegration} does the real work only when the mod is present.
 */
public final class SpartanWeapons {

	public static final String MODID = "spartanweaponry";
	static final List<RegistryObject<Item>> ITEMS = new ArrayList<>();

	private SpartanWeapons() {}

	public static boolean isLoaded()
	{
		return ModList.get().isLoaded(MODID);
	}

	/** Called from the mod constructor */
	public static void init()
	{
		if (isLoaded())
			SpartanIntegration.register();
	}

	public static List<RegistryObject<Item>> items()
	{
		return Collections.unmodifiableList(ITEMS);
	}
}
