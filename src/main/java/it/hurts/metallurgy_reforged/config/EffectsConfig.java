/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.config;

import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * config/metallurgy-effects.toml: one switch per effect (port of EffectsRosterConfig) plus effect tweaks.
 */
public final class EffectsConfig {

	private static final Map<String, ForgeConfigSpec.BooleanValue> ENABLED = new HashMap<>();
	private static ForgeConfigSpec spec;

	public static ForgeConfigSpec.BooleanValue IGNATIUS_DRINK_DAMAGE;
	public static ForgeConfigSpec.ConfigValue<List<? extends String>> ETHERIUM_BLACKLIST;
	public static ForgeConfigSpec.DoubleValue SHADOW_IRON_CRIT_UPPER_BOUND;

	private EffectsConfig() {}

	public static void register(Collection<MetallurgyEffect> effects)
	{
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		builder.comment("Turn single armor/tool effects on or off").push("roster");
		for (MetallurgyEffect effect : effects)
			ENABLED.put(effect.getKey(), builder.define(effect.getKey(), true));
		builder.pop();

		builder.push("tweaks");
		IGNATIUS_DRINK_DAMAGE = builder.comment("Hot-Blooded: set to false to disable damage after drinking")
				.define("ignatius_drink_damage", true);
		ETHERIUM_BLACKLIST = builder.comment("Ethereal: blocks that players cannot clip through")
				.defineListAllowEmpty(List.of("etherium_blacklist"), List.of("minecraft:bedrock"), o -> o instanceof String);
		SHADOW_IRON_CRIT_UPPER_BOUND = builder.comment("Chaos Crit damage multiplier is a random number between 1.2 and this value")
				.defineInRange("shadow_iron_crit_upper_bound", 3.2, 1.2, 50);
		builder.pop();

		spec = builder.build();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, spec, "metallurgy-effects.toml");
	}

	/**
	 * Effects the server has turned off, sent at login (audit CS-005). Only set on a client connected to a server;
	 * null in single player and on servers, where the local config is the one that counts.
	 */
	@javax.annotation.Nullable
	private static java.util.Set<String> serverDisabled;

	public static void setServerDisabled(@javax.annotation.Nullable java.util.Set<String> disabled)
	{
		serverDisabled = disabled;
	}

	/** Keys of the effects turned off in this config (what a server sends to its players) */
	public static java.util.Set<String> disabledKeys()
	{
		java.util.Set<String> keys = new java.util.HashSet<>();
		ENABLED.forEach((key, value) -> {
			if (spec.isLoaded() && !value.get())
				keys.add(key);
		});
		return keys;
	}

	public static boolean isEnabled(MetallurgyEffect effect)
	{
		java.util.Set<String> remote = serverDisabled;
		if (remote != null)
			return !remote.contains(effect.getKey());
		ForgeConfigSpec.BooleanValue value = ENABLED.get(effect.getKey());
		// before the config is loaded (e.g. early tooltips) effects count as enabled
		return value == null || !spec.isLoaded() || value.get();
	}
}
