/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * 1.12.2 SpawnHandler.onEntitySpawn + EventUtils.getRandomMetalBasedOnDifficulty: configured mobs have a
 * 0/5/10/15% chance (peaceful/easy/normal/hard) to spawn wearing a random metal's armor in every empty armor slot,
 * plus that metal's axe (25%) or sword (75%) if the main hand is empty.
 * <p>
 * Runs when the mob joins the level for the first time (not when its chunk is reloaded), which is after vanilla's
 * finalizeSpawn equipment, like 1.12.2's EntityJoinWorldEvent: a skeleton keeps its bow and only gets armor.
 */
@Mod.EventBusSubscriber(modid = "metallurgy")
public final class MobEquipmentHandler {

	private MobEquipmentHandler() {}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onJoin(EntityJoinLevelEvent event)
	{
		if (event.loadedFromDisk() || event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob))
			return;
		List<? extends String> mobs = MetallurgyConfig.get(MetallurgyConfig.EQUIPPED_MOBS);
		ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
		if (id == null || !mobs.contains(id.toString()))
			return;

		float chance = switch (event.getLevel().getDifficulty())
		{
			case PEACEFUL -> 0F;
			case EASY -> 0.05F;
			case NORMAL -> 0.10F;
			case HARD -> 0.15F;
		};
		if (mob.getRandom().nextFloat() >= chance)
			return;

		List<? extends String> blacklist = MetallurgyConfig.get(MetallurgyConfig.EQUIPMENT_METAL_BLACKLIST);
		List<Metal> candidates = ModMetals.all().stream()
				.filter(m -> m.hasArmorSet() && blacklist.stream().noneMatch(b -> b.equalsIgnoreCase(m.getName())))
				.toList();
		if (candidates.isEmpty())
			return;
		Metal metal = candidates.get(mob.getRandom().nextInt(candidates.size()));

		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			if (slot.getType() != EquipmentSlot.Type.ARMOR || !mob.getItemBySlot(slot).isEmpty())
				continue;
			ArmorItem.Type type = switch (slot)
			{
				case HEAD -> ArmorItem.Type.HELMET;
				case CHEST -> ArmorItem.Type.CHESTPLATE;
				case LEGS -> ArmorItem.Type.LEGGINGS;
				default -> ArmorItem.Type.BOOTS;
			};
			Item piece = metal.getArmor(type);
			if (piece != null)
				mob.setItemSlot(slot, new ItemStack(piece));
		}

		if (metal.hasToolSet() && mob.getMainHandItem().isEmpty())
		{
			Item weapon = metal.getTool(mob.getRandom().nextFloat() < 0.25F ? ToolType.AXE : ToolType.SWORD);
			if (weapon != null)
				mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
		}
	}
}
