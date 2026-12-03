/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/


package it.hurts.metallurgy_reforged.integration.farmersdelight;

import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Farmer's Delight integration entry point. This class must not reference any Farmer's Delight class:
 * everything that does lives in {@link FarmersDelightKnives}, which is only loaded when the mod is present.
 * Tags, recipes and the heat-source tag are plain data (see tools/farmersdelight.py).
 */
public final class FarmersDelightCompat {

	public static final String MODID = "farmersdelight";

	/** Metals that get a knife. Keep in sync with FD_KNIFE_METALS in tools/farmersdelight.py */
	public static final List<String> KNIFE_METALS = List.of("bronze", "silver", "electrum", "steel", "damascus_steel",
			"black_steel", "platinum", "orichalcum", "mithril", "adamantine");

	static final List<RegistryObject<Item>> ITEMS = new ArrayList<>();

	private FarmersDelightCompat() {}

	public static boolean isLoaded()
	{
		return ModList.get().isLoaded(MODID);
	}

	/** Called from the mod constructor */
	public static void init()
	{
		if (isLoaded())
			FarmersDelightKnives.register();
	}

	public static List<RegistryObject<Item>> items()
	{
		return Collections.unmodifiableList(ITEMS);
	}
}
