/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.integration.ExternalWeapons;
import it.hurts.metallurgy_reforged.item.MetalTooltips;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Shows the Metallurgy weapon effects on integration weapons (Spartan Weaponry) */
@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, value = Dist.CLIENT)
public final class ExternalWeaponTooltips {

	private ExternalWeaponTooltips() {}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event)
	{
		Metal metal = ExternalWeapons.metalOf(event.getItemStack().getItem());
		if (metal != null)
			MetalTooltips.appendEffects(event.getItemStack(), metal, ToolType.SWORD, event.getToolTip());
	}
}
