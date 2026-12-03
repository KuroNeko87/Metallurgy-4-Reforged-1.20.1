/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.advancement;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.block.MetalOreBlock;
import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Custom advancement criteria (port of the 1.12.2 ModAdvancements / TriggerDispatcher) */
public final class ModTriggers {

	public static HarvestLevelTrigger HARVEST_LEVEL;
	public static AdvancementGrantedTrigger ADVANCEMENT_GRANTED;
	public static SimpleTrigger LOYAL_FRIENDS, LOW_TEMPERATURES, OVERCLOCKED_TOOLS, STRONG_OPPONENT, JACK_OF_ALL_TRADES, YIN_YANG;

	private ModTriggers() {}

	/** CriteriaTriggers is not thread safe: call from enqueueWork in common setup */
	public static void register()
	{
		HARVEST_LEVEL = CriteriaTriggers.register(new HarvestLevelTrigger());
		ADVANCEMENT_GRANTED = CriteriaTriggers.register(new AdvancementGrantedTrigger());
		LOYAL_FRIENDS = simple("loyal_friends");
		LOW_TEMPERATURES = simple("low_temperatures");
		OVERCLOCKED_TOOLS = simple("overclocked_tools");
		STRONG_OPPONENT = simple("strong_opponent");
		JACK_OF_ALL_TRADES = simple("jack_of_all_trades");
		YIN_YANG = simple("yin_yang");
		MinecraftForge.EVENT_BUS.register(ModTriggers.class);
	}

	private static SimpleTrigger simple(String name)
	{
		return CriteriaTriggers.register(new SimpleTrigger(MetallurgyReforged.id(name)));
	}

	/** null-safe helper for effect code that may run before common setup finished */
	public static void fire(SimpleTrigger trigger, Entity entity)
	{
		if (trigger != null)
			trigger.trigger(entity);
	}

	@SubscribeEvent
	public static void onBreak(BlockEvent.BreakEvent event)
	{
		if (event.getPlayer() instanceof ServerPlayer player && event.getState().getBlock() instanceof MetalOreBlock ore)
			HARVEST_LEVEL.trigger(player, ore.getMetal().getStats().oreHarvest());
	}

	@SubscribeEvent
	public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event)
	{
		if (event.getEntity() instanceof ServerPlayer player)
			ADVANCEMENT_GRANTED.trigger(player, event.getAdvancement().getId());
	}

	/** Jack of all Trades: 4 different metal armor pieces. Yin Yang: 2 sanguinite + 2 amordrine pieces */
	@SubscribeEvent
	public static void onEquip(LivingEquipmentChangeEvent event)
	{
		if (!(event.getEntity() instanceof ServerPlayer player) || event.getSlot().getType() != EquipmentSlot.Type.ARMOR)
			return;
		Map<Metal, Integer> worn = new HashMap<>();
		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			if (slot.getType() != EquipmentSlot.Type.ARMOR)
				continue;
			ItemStack stack = slot == event.getSlot() ? event.getTo() : player.getItemBySlot(slot);
			if (stack.getItem() instanceof MetalArmorItem armor)
				worn.merge(armor.getMetal(), 1, Integer::sum);
		}
		if (worn.size() == 4)
			JACK_OF_ALL_TRADES.trigger(player);
		if (worn.getOrDefault(ModMetals.SANGUINITE, 0) == 2 && worn.getOrDefault(ModMetals.AMORDRINE, 0) == 2)
			YIN_YANG.trigger(player);
	}

	/** Strong Opponent: kill something wearing a metal chestplate */
	@SubscribeEvent
	public static void onKill(LivingDeathEvent event)
	{
		LivingEntity victim = event.getEntity();
		if (event.getSource().getEntity() instanceof ServerPlayer killer && victim.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof MetalArmorItem)
			STRONG_OPPONENT.trigger(killer);
	}
}
