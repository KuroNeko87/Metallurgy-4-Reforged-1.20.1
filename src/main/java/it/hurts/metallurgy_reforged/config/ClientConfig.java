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

/** config/metallurgy-client.toml: 1.12.2 GeneralConfig options that only affect what the player sees */
public final class ClientConfig {

	public static final ForgeConfigSpec SPEC;

	/** 1.12.2 enableOreParticles (audit PAR-004) */
	public static final ForgeConfigSpec.BooleanValue ORE_PARTICLES;
	/** 1.12.2 metalColoredTooltipBorders (audit PAR-005) */
	public static final ForgeConfigSpec.BooleanValue METAL_TOOLTIP_BORDERS;

	static
	{
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		ORE_PARTICLES = b.comment("Ores of tier 2 and above give off particles in their metal's colour")
				.define("ore_particles", true);
		METAL_TOOLTIP_BORDERS = b.comment("Tooltips of metal items get a border in the metal's colour")
				.define("metal_colored_tooltip_borders", true);
		SPEC = b.build();
	}

	private ClientConfig() {}

	public static void register()
	{
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC, "metallurgy-client.toml");
	}
}
