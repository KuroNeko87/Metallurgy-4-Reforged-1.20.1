/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.item.tool.IMetalTool;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.MetalStats;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Tartarite paragon (port of the static parts of 1.12.2 TartariteEffect): a tartarite tool or armor piece
 * crafted with 4 blocks of another metal absorbs that metal ("paragon") and gets its effects too.
 */
public final class Paragon {

	public static final String PARAGON = "paragon";
	public static final String DURABILITY_BOOST = "durability_boost";

	private Paragon() {}

	@Nullable
	public static Metal get(ItemStack stack)
	{
		CompoundTag tag = stack.getTag();
		return tag != null && tag.contains(PARAGON) ? ModMetals.get(tag.getString(PARAGON)) : null;
	}

	public static boolean isTartarite(ItemStack stack)
	{
		return (stack.getItem() instanceof IMetalTool tool && tool.getMetal() == ModMetals.TARTARITE)
				|| (stack.getItem() instanceof MetalArmorItem armor && armor.getMetal() == ModMetals.TARTARITE);
	}

	/** @return true if the stack is made of the metal, or is tartarite with that metal as paragon */
	public static boolean isMadeOf(ItemStack stack, Metal metal)
	{
		if (stack.getItem() instanceof IMetalTool tool && tool.getMetal() == metal)
			return true;
		if (stack.getItem() instanceof MetalArmorItem armor && armor.getMetal() == metal)
			return true;
		return get(stack) == metal;
	}

	public static boolean canAbsorb(Metal metal)
	{
		return metal != ModMetals.TARTARITE && (metal.getStats().tool() != null || metal.getStats().armor() != null);
	}

	/** Sets the paragon on a tartarite stack (port of TartariteEffect#setParagon) */
	public static void set(ItemStack tartarite, Metal metal)
	{
		CompoundTag tag = tartarite.getOrCreateTag();
		int baseMax = tartarite.getItem().getMaxDamage(new ItemStack(tartarite.getItem()));
		MetalStats stats = metal.getStats();
		int infused = stats.tool() != null ? stats.tool().durability() : stats.armor().durability() * 16;
		float ratio = baseMax - infused > 0 ? (baseMax + infused) / (float) (baseMax - infused) : (baseMax + infused) / (float) baseMax;
		tag.putString(PARAGON, metal.getName());
		tag.putBoolean("paragon_absorbed", true);
		tag.putFloat(DURABILITY_BOOST, ratio);
	}

	/** Durability multiplier used by metal tools / armor (tartarite paragon, haderoth reborn) */
	public static int boostedMaxDamage(ItemStack stack, int base)
	{
		CompoundTag tag = stack.getTag();
		if (tag != null && tag.contains(DURABILITY_BOOST))
			return Math.max(1, (int) (tag.getFloat(DURABILITY_BOOST) * base));
		return base;
	}
}
