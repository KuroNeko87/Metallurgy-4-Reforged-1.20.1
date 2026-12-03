/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID)
public final class MiscEvents {

	private MiscEvents() {}

	/** Phosphorus lamps deny natural and spawner spawns around them */
	@SubscribeEvent
	public static void denySpawn(MobSpawnEvent.SpawnPlacementCheck event)
	{
		if (event.getLevel() instanceof ServerLevel level && PhosphorusLampData.get(level).isNearLamp(level, event.getPos()))
			event.setResult(Event.Result.DENY);
	}

	/** 1.12.2 FuelHandler values */
	@SubscribeEvent
	public static void fuel(FurnaceFuelBurnTimeEvent event)
	{
		Item item = event.getItemStack().getItem();
		if (item == MiscItems.TAR.get())
			event.setBurnTime(800);
		else if (item == MiscBlocks.CHARCOAL_BLOCK.get().asItem())
			event.setBurnTime(16000);
	}
}
