/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.block.BlockType;
import it.hurts.metallurgy_reforged.block.OreVariant;
import it.hurts.metallurgy_reforged.config.ClientConfig;
import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.integration.ExternalWeapons;
import it.hurts.metallurgy_reforged.item.ItemType;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 1.12.2 TooltipRenderHandler: metal items get a tooltip border in their metal's colour (audit PAR-005) */
@Mod.EventBusSubscriber(modid = "metallurgy", value = Dist.CLIENT)
public final class MetalTooltipBorders {

	private static Map<Item, Metal> byItem;

	private MetalTooltipBorders() {}

	@SubscribeEvent
	public static void onTooltipColor(RenderTooltipEvent.Color event)
	{
		if (!MetallurgyConfig.get(ClientConfig.METAL_TOOLTIP_BORDERS) || event.getItemStack().isEmpty())
			return;
		Item item = event.getItemStack().getItem();
		Metal metal = lookup().get(item);
		if (metal == null)
			metal = ExternalWeapons.metalOf(item);
		if (metal == null)
			return;
		int argb = 0xFF000000 | metal.getStats().color();
		event.setBorderStart(argb);
		event.setBorderEnd(argb);
	}

	/** Same items 1.12.2 counted as "made of" a metal: its materials, blocks, ores, tools and armor */
	private static Map<Item, Metal> lookup()
	{
		if (byItem == null)
		{
			Map<Item, Metal> map = new IdentityHashMap<>();
			for (Metal metal : ModMetals.all())
			{
				for (ItemType type : ItemType.values())
					if (metal.ownsItem(type))
						map.put(metal.getItem(type), metal);
				for (BlockType type : BlockType.values())
					if (metal.ownsBlock(type))
						put(map, metal.getBlock(type), metal);
				for (OreVariant variant : OreVariant.values())
					put(map, metal.getOre(variant), metal);
				put(map, metal.getRawBlock(), metal);
				if (metal.getRaw() != null)
					map.put(metal.getRaw(), metal);
				metal.getToolEntries().values().forEach(tool -> map.put(tool.get(), metal));
				metal.getArmorEntries().values().forEach(piece -> map.put(piece.get(), metal));
			}
			byItem = map;
		}
		return byItem;
	}

	private static void put(Map<Item, Metal> map, Block block, Metal metal)
	{
		if (block != null && block.asItem() != Items.AIR)
			map.put(block.asItem(), metal);
	}
}
