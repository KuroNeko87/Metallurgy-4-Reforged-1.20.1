/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/


package it.hurts.metallurgy_reforged.integration.farmersdelight;

import it.hurts.metallurgy_reforged.integration.ExternalGear;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraftforge.registries.RegistryObject;
import vectorwing.farmersdelight.common.item.KnifeItem;

/**
 * Metallurgy knives. They extend Farmer's Delight's {@link KnifeItem} (with the same 0.5 damage / -2.0 speed as
 * FD's own knives) so the knife tool actions, cutting board, Backstabbing and the knife knockback rules all apply.
 * They carry no Metallurgy metal effects (they are not {@link it.hurts.metallurgy_reforged.integration.ExternalWeapons}).
 * Only loaded when Farmer's Delight is installed.
 */
final class FarmersDelightKnives {

	private FarmersDelightKnives() {}

	static void register()
	{
		for (String name : FarmersDelightCompat.KNIFE_METALS)
		{
			Metal metal = ModMetals.get(name);
			if (metal == null || metal.getTier() == null)
				continue;
			Tier tier = metal.getTier();
			RegistryObject<Item> knife = ModItems.ITEMS.register(name + "_knife", () -> {
				Item item = new KnifeItem(tier, 0.5F, -2.0F, new Item.Properties());
				ExternalGear.register(item, metal);
				return item;
			});
			FarmersDelightCompat.ITEMS.add(knife);
		}
	}
}
