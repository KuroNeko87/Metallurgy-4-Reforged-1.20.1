/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModItems {

	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MetallurgyReforged.MODID);

	private static final List<RegistryObject<Item>> EXTRA_ITEMS = new ArrayList<>();

	/** Dusts of the vanilla metals (crusher output, smelt back into the vanilla ingots) */
	public static final RegistryObject<Item> IRON_DUST = extra("iron_dust");
	public static final RegistryObject<Item> GOLD_DUST = extra("gold_dust");

	private ModItems() {}

	private static RegistryObject<Item> extra(String name)
	{
		RegistryObject<Item> item = ITEMS.register(name, () -> new Item(new Item.Properties()));
		EXTRA_ITEMS.add(item);
		return item;
	}

	public static List<RegistryObject<Item>> getExtraItems()
	{
		return Collections.unmodifiableList(EXTRA_ITEMS);
	}
}
