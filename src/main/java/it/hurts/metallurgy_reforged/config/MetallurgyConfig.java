/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.function.Supplier;

/** config/metallurgy-common.toml: 1.12.2 GeneralConfig and GadgetsConfig options that still apply */
public final class MetallurgyConfig {

	public static final ForgeConfigSpec SPEC;

	public static final ForgeConfigSpec.DoubleValue ROAD_SPEED;
	public static final ForgeConfigSpec.BooleanValue HIDE_STATS_TOOLTIP;

	public static final ForgeConfigSpec.IntValue GAUNTLET_DURABILITY;
	public static final ForgeConfigSpec.DoubleValue GAUNTLET_DAMAGE;
	public static final ForgeConfigSpec.DoubleValue GAUNTLET_SPEED;
	public static final ForgeConfigSpec.IntValue GAUNTLET_HUNGER;
	public static final ForgeConfigSpec.DoubleValue GAUNTLET_WALL_DAMAGE;
	public static final ForgeConfigSpec.BooleanValue GAUNTLET_GRIEFING;

	public static final ForgeConfigSpec.DoubleValue KNUCKLES_DAMAGE;
	public static final ForgeConfigSpec.DoubleValue KNUCKLES_SPEED;

	public static final ForgeConfigSpec.IntValue LANTERN_RANGE;

	public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> EQUIPPED_MOBS;
	public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> EQUIPMENT_METAL_BLACKLIST;

	public static final ForgeConfigSpec.IntValue THERMITE_FUEL;
	public static final ForgeConfigSpec.IntValue IGNATIUS_FUEL;

	static
	{
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

		b.push("general");
		ROAD_SPEED = b.comment("Speed multiplier of road blocks (1 = no boost). Applied every tick, so 1.2 is about +30% walking speed")
				.defineInRange("road_speed", 1.2, 1.0, 2.0);
		HIDE_STATS_TOOLTIP = b.comment("Hide the extra stats shown when holding Shift over metal tools and armor")
				.define("hide_stats_tooltip", false);
		b.pop();

		// 1.12.2 GeneralConfig.mobsThatCanHaveEquipment / metalsThatCannotBeEquipped (audit PAR-001)
		b.push("mob_equipment");
		EQUIPPED_MOBS = b.comment("Mobs that can spawn wearing a full set of one metal's armor (and holding its sword or axe).",
						"Chance per spawn: 5% on easy, 10% on normal, 15% on hard. Empty list = feature off")
				.defineListAllowEmpty(java.util.List.of("mobs"), java.util.List.of("minecraft:zombie", "minecraft:skeleton", "minecraft:wither_skeleton",
						"minecraft:stray", "minecraft:husk"), o -> o instanceof String);
		EQUIPMENT_METAL_BLACKLIST = b.comment("Metals mobs never spawn with (snake_case names, e.g. \"tartarite\")")
				.defineListAllowEmpty(java.util.List.of("metal_blacklist"), java.util.List.of(), o -> o instanceof String);
		b.pop();

		b.push("rubracium_gauntlet");
		GAUNTLET_DURABILITY = b.comment("Durability of a gauntlet").defineInRange("durability", 750, 1, 100000);
		GAUNTLET_DAMAGE = b.comment("Attack damage added by the gauntlets").defineInRange("attack_damage", 3.0, 0, 100);
		GAUNTLET_SPEED = b.comment("Attack speed added by the gauntlets (16 = no attack cooldown)").defineInRange("attack_speed", 16.0, -3, 16);
		GAUNTLET_HUNGER = b.comment("Hunger cost of a punch, in half drumsticks (doubled like 1.12.2: 1 = one drumstick)")
				.defineInRange("hunger_cost", 1, 0, 10);
		GAUNTLET_WALL_DAMAGE = b.comment("Damage dealt to a thrown mob when it smashes into blocks").defineInRange("wall_damage", 0.5, 0, 100);
		GAUNTLET_GRIEFING = b.comment("Whether thrown mobs break the blocks they hit").define("block_griefing", true);
		b.pop();

		b.push("brass_knuckles");
		KNUCKLES_DAMAGE = b.comment("Attack damage added by brass knuckles").defineInRange("attack_damage", 1.0, 0, 100);
		KNUCKLES_SPEED = b.comment("Attack speed added by brass knuckles (16 = no attack cooldown)").defineInRange("attack_speed", 16.0, -3, 16);
		b.pop();

		b.push("phosphorus_lantern");
		LANTERN_RANGE = b.comment("Radius (blocks) around a phosphorus lantern where mobs cannot spawn").defineInRange("range", 8, 1, 64);
		b.pop();

		b.push("fuels");
		THERMITE_FUEL = b.comment("Items one thermite dust smelts in a furnace (Metallurgy machines also run 2x faster with it)")
				.defineInRange("thermite", 8, 1, 64);
		IGNATIUS_FUEL = b.comment("Items one infused ignatius smelts in a furnace").defineInRange("infused_ignatius", 24, 1, 64);
		b.pop();

		SPEC = b.build();
	}

	private MetallurgyConfig() {}

	public static void register()
	{
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC, "metallurgy-common.toml");
	}

	/** Reads a config value, falling back to its default if the config is not loaded yet */
	public static <T> T get(ForgeConfigSpec.ConfigValue<T> value)
	{
		try
		{
			return value.get();
		}
		catch (IllegalStateException e)
		{
			return value.getDefault();
		}
	}

	public static <T> Supplier<T> supplier(ForgeConfigSpec.ConfigValue<T> value)
	{
		return () -> get(value);
	}
}
