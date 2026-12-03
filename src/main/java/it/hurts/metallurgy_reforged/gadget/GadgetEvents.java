/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.gadget.shield.BucklerItem;
import it.hurts.metallurgy_reforged.gadget.shield.CeruclaseShieldItem;
import it.hurts.metallurgy_reforged.gadget.shield.LemuriteShieldItem;
import it.hurts.metallurgy_reforged.gadget.shield.MetalShieldItem;
import it.hurts.metallurgy_reforged.util.EntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server side behaviour of the gadgets (port of the 1.12.2 GadgetsHandler, GauntletEffect, GauntletEquipHandler) */
@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID)
public final class GadgetEvents {

	private static final String BUCKLER_HIT = "metallurgy_buckler_hit";

	private GadgetEvents() {}

	// ---------------------------------------------------------------- shields

	@SubscribeEvent
	public static void onShieldBlock(ShieldBlockEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || !(entity.getUseItem().getItem() instanceof MetalShieldItem shield))
			return;
		shield.onDamageBlocked(entity, event.getDamageSource(), event.getBlockedDamage());
		// lower the buckler next tick, after vanilla has applied the shield durability damage
		if (shield instanceof BucklerItem)
			entity.getPersistentData().putBoolean(BUCKLER_HIT, true);
	}

	@SubscribeEvent
	public static void onLivingTick(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide)
			return;
		var data = EntityData.peek(entity);
		if (data == null)
		{
			if (entity instanceof Mob mob && mob.getTarget() != null && isHiddenByLemurite(mob.getTarget()))
				mob.setTarget(null);
			return;  // never flagged: nothing else to do (gauntlet state lives in the same tag)
		}
		if (data.getBoolean(BUCKLER_HIT))
		{
			data.remove(BUCKLER_HIT);
			if (entity.getUseItem().getItem() instanceof BucklerItem buckler)
			{
				entity.stopUsingItem();
				buckler.startCooldown(entity);
			}
		}
		if (data.getBoolean(LemuriteShieldItem.FLAG) && !(entity.isUsingItem() && entity.getUseItem().getItem() instanceof LemuriteShieldItem))
			LemuriteShieldItem.clearInvisibility(entity);
		if (entity instanceof Mob mob && mob.getTarget() != null && isHiddenByLemurite(mob.getTarget()))
			mob.setTarget(null);
		GauntletItem.tickPunched(entity);
	}

	public static boolean isHiddenByLemurite(LivingEntity entity)
	{
		return entity.isUsingItem() && entity.getUseItem().getItem() instanceof LemuriteShieldItem;
	}

	@SubscribeEvent
	public static void onChangeTarget(LivingChangeTargetEvent event)
	{
		if (event.getNewTarget() != null && isHiddenByLemurite(event.getNewTarget()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onVisibility(LivingEvent.LivingVisibilityEvent event)
	{
		if (isHiddenByLemurite(event.getEntity()))
			event.modifyVisibility(0);
	}

	@SubscribeEvent
	public static void onEquipmentChange(LivingEquipmentChangeEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (event.getFrom().getItem() instanceof CeruclaseShieldItem && !(event.getTo().getItem() instanceof CeruclaseShieldItem))
			CeruclaseShieldItem.removeShield(entity.level(), entity);
		if (entity instanceof ServerPlayer player && event.getSlot().getType() == EquipmentSlot.Type.HAND)
			pairGauntlet(player, event.getSlot(), event.getTo());
	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent event)
	{
		CeruclaseShieldItem.removeShield(event.getEntity().level(), event.getEntity());
	}

	@SubscribeEvent
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event)
	{
		CeruclaseShieldItem.removeShield(event.getEntity().level(), event.getEntity());
		LemuriteShieldItem.clearInvisibility(event.getEntity());
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event)
	{
		// left over from a crash: melt the ice and drop the invisibility
		CeruclaseShieldItem.removeShield(event.getEntity().level(), event.getEntity());
		if (event.getEntity().getPersistentData().getBoolean(LemuriteShieldItem.FLAG))
			LemuriteShieldItem.clearInvisibility(event.getEntity());
	}

	// ---------------------------------------------------------------- gauntlet

	@SubscribeEvent
	public static void onAttack(AttackEntityEvent event)
	{
		Player player = event.getEntity();
		if (!player.level().isClientSide && event.getTarget() instanceof LivingEntity target && GauntletItem.isWearingPair(player))
			GauntletItem.punch(player, target);
	}

	/** Picking up a gauntlet in one hand puts its pair in the other hand (from the same stack or the inventory) */
	private static void pairGauntlet(ServerPlayer player, EquipmentSlot slot, ItemStack newStack)
	{
		if (!(newStack.getItem() instanceof GauntletItem))
			return;
		EquipmentSlot other = slot == EquipmentSlot.OFFHAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
		if (!player.getItemBySlot(other).isEmpty())
			return;
		ItemStack pair = ItemStack.EMPTY;
		if (newStack.getCount() > 1)
			pair = newStack.split(1);
		else
		{
			Inventory inventory = player.getInventory();
			for (int i = 0; i < inventory.items.size(); i++)
			{
				if (i == inventory.selected)
					continue;
				ItemStack candidate = inventory.items.get(i);
				if (candidate.getItem() == newStack.getItem())
				{
					pair = candidate.split(1);
					break;
				}
			}
		}
		if (!pair.isEmpty())
			player.setItemSlot(other, pair);
	}
}
