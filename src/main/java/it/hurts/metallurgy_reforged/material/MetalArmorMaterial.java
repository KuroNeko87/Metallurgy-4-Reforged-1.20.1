/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public class MetalArmorMaterial implements ArmorMaterial {

	private final MetalStats stats;
	private final Supplier<Ingredient> repair;

	public MetalArmorMaterial(MetalStats stats, Supplier<Ingredient> repair)
	{
		this.stats = stats;
		this.repair = repair;
	}

	private static int index(ArmorItem.Type type)
	{
		// 1.12 slot order: FEET, LEGS, CHEST, HEAD
		return switch (type)
		{
			case BOOTS -> 0;
			case LEGGINGS -> 1;
			case CHESTPLATE -> 2;
			case HELMET -> 3;
		};
	}

	private static final int[] HEALTH_PER_SLOT = {13, 15, 16, 11};

	@Override
	public int getDurabilityForType(ArmorItem.Type type)
	{
		return HEALTH_PER_SLOT[index(type)] * stats.armor().durability();
	}

	@Override
	public int getDefenseForType(ArmorItem.Type type)
	{
		return stats.armor().damageReduction()[index(type)];
	}

	@Override
	public int getEnchantmentValue()
	{
		return stats.armor().enchantability();
	}

	@Override
	public SoundEvent getEquipSound()
	{
		return SoundEvents.ARMOR_EQUIP_IRON;
	}

	@Override
	public Ingredient getRepairIngredient()
	{
		return repair.get();
	}

	/**
	 * Used for the armor texture path: metallurgy:textures/models/armor/[name]_layer_1.png
	 */
	@Override
	public String getName()
	{
		return MetallurgyReforged.MODID + ":" + stats.name();
	}

	@Override
	public float getToughness()
	{
		return stats.armor().toughness();
	}

	@Override
	public float getKnockbackResistance()
	{
		// In 1.12 the full-set value was split across the 4 pieces
		return (float) (stats.armor().knockbackResistance() / 4D);
	}

	public MetalStats getStats()
	{
		return stats;
	}
}
