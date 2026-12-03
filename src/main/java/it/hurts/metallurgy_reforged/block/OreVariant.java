/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

import java.util.Set;

/**
 * The stone an ore is embedded in. Overworld metals get both a stone and a deepslate ore.
 */
public enum OreVariant {

	STONE("", 0F, MapColor.STONE, SoundType.STONE),
	DEEPSLATE("deepslate_", 1.5F, MapColor.DEEPSLATE, SoundType.DEEPSLATE),
	NETHERRACK("", 0F, MapColor.NETHER, SoundType.NETHER_ORE),
	END_STONE("", 0F, MapColor.SAND, SoundType.STONE);

	private static final Set<String> NETHER_METALS = Set.of("alduorite", "ceruclase", "ignatius", "kalendrite", "lemurite",
			"lutetium", "midasium", "sanguinite", "shadow_iron", "vulcanite", "vyroxeres");
	private static final Set<String> END_METALS = Set.of("eximite", "meutoite");

	private final String prefix;
	private final float extraHardness;
	private final MapColor mapColor;
	private final SoundType sound;

	OreVariant(String prefix, float extraHardness, MapColor mapColor, SoundType sound)
	{
		this.prefix = prefix;
		this.extraHardness = extraHardness;
		this.mapColor = mapColor;
		this.sound = sound;
	}

	/**
	 * @return the registry name of this metal's ore in this variant, e.g. "copper_ore" or "copper_deepslate_ore"
	 */
	public String oreName(String metal)
	{
		return metal + "_" + prefix + "ore";
	}

	public float getExtraHardness() { return extraHardness; }

	public MapColor getMapColor() { return mapColor; }

	public SoundType getSound() { return sound; }

	/**
	 * @return the variants a non-alloy metal's ore is registered in
	 */
	public static Set<OreVariant> variantsFor(String metal)
	{
		if (NETHER_METALS.contains(metal))
			return Set.of(NETHERRACK);
		if (END_METALS.contains(metal))
			return Set.of(END_STONE);
		return Set.of(STONE, DEEPSLATE);
	}

	/** Base (non-deepslate) variant of a metal */
	public static OreVariant baseFor(String metal)
	{
		if (NETHER_METALS.contains(metal))
			return NETHERRACK;
		if (END_METALS.contains(metal))
			return END_STONE;
		return STONE;
	}
}
