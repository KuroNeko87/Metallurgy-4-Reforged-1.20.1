/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import it.hurts.metallurgy_reforged.material.ArmorStats;
import it.hurts.metallurgy_reforged.material.ToolStats;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.common.ForgeMod;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

/**
 * Port of the extra attribute logic from 1.12.2 ItemUtils#setToolAttributes and ItemArmorBase.
 */
public final class MetalAttributes {

	// Same UUIDs as 1.12.2 so the modifiers keep their identity
	public static final UUID TOOL_MAX_HEALTH = UUID.fromString("CB3F55D3-645C-4F38-A497-7777733DB5CF");
	public static final UUID TOOL_MOVEMENT_SPEED = UUID.fromString("CB3F55D3-645C-4F38-A497-8888833DB5CF");
	public static final UUID TOOL_REACH = UUID.fromString("CB3F55D3-645C-4F38-A497-9999933DB5CF");
	public static final UUID TOOL_ENTITY_REACH = UUID.fromString("CB3F55D3-645C-4F38-A497-AAAAA33DB5CF");

	private MetalAttributes() {}

	private static UUID armorUUID(String attribute, ArmorItem.Type type)
	{
		return UUID.nameUUIDFromBytes(("metallurgy:armor/" + attribute + "/" + type.getName()).getBytes(StandardCharsets.UTF_8));
	}

	public static Multimap<Attribute, AttributeModifier> withToolStats(Multimap<Attribute, AttributeModifier> base, ToolStats stats)
	{
		Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
		for (Map.Entry<Attribute, AttributeModifier> entry : base.entries())
		{
			AttributeModifier mod = entry.getValue();
			double bonus = 0;
			if (entry.getKey() == Attributes.ATTACK_DAMAGE)
				bonus = stats.attackDamage();
			else if (entry.getKey() == Attributes.ATTACK_SPEED)
				bonus = stats.attackSpeed();

			if (bonus != 0)
				mod = new AttributeModifier(mod.getId(), mod.getName(), mod.getAmount() + bonus, mod.getOperation());
			map.put(entry.getKey(), mod);
		}

		if (stats.maxHealth() != 0)
			map.put(Attributes.MAX_HEALTH, add(TOOL_MAX_HEALTH, "Metallurgy Tool Max Health", stats.maxHealth()));
		if (stats.movementSpeed() != 0)
			map.put(Attributes.MOVEMENT_SPEED, add(TOOL_MOVEMENT_SPEED, "Metallurgy Tool Movement Speed", stats.movementSpeed()));
		if (stats.reachDistance() != 0)
		{
			map.put(ForgeMod.BLOCK_REACH.get(), add(TOOL_REACH, "Metallurgy Tool Reach", stats.reachDistance()));
			map.put(ForgeMod.ENTITY_REACH.get(), add(TOOL_ENTITY_REACH, "Metallurgy Tool Reach", stats.reachDistance()));
		}
		return map;
	}

	public static Multimap<Attribute, AttributeModifier> withArmorStats(Multimap<Attribute, AttributeModifier> base, ArmorStats stats, ArmorItem.Type type)
	{
		Multimap<Attribute, AttributeModifier> map = HashMultimap.create(base);
		// 1.12.2 values are for the full set: each piece gives a quarter
		if (stats.maxHealth() != 0)
			map.put(Attributes.MAX_HEALTH, add(armorUUID("max_health", type), "Metallurgy Armor Max Health", stats.maxHealth() / 4D));
		if (stats.movementSpeed() != 0)
			map.put(Attributes.MOVEMENT_SPEED, add(armorUUID("movement_speed", type), "Metallurgy Armor Movement Speed", stats.movementSpeed() / 4D));
		// NOTE: armor "attack_speed"/"reach_distance" (tartarite) were never read by the 1.12.2 code, so they stay unused
		return map;
	}

	private static AttributeModifier add(UUID id, String name, double amount)
	{
		return new AttributeModifier(id, name, amount, AttributeModifier.Operation.ADDITION);
	}
}
