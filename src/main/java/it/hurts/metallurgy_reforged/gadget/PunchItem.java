/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Shared base of the gauntlet and brass knuckles: fist weapons with a fixed set of enchantments */
public abstract class PunchItem extends Item {

	private static final Set<Enchantment> ENCHANTMENTS = Set.of(Enchantments.BANE_OF_ARTHROPODS, Enchantments.MENDING,
			Enchantments.SMITE, Enchantments.VANISHING_CURSE, Enchantments.UNBREAKING, Enchantments.SHARPNESS);

	private final Supplier<Double> damage, speed;
	private Multimap<Attribute, AttributeModifier> modifiers;
	private double cachedDamage = Double.NaN, cachedSpeed = Double.NaN;

	/** damage and speed come from the config, so they can change at runtime */
	protected PunchItem(Properties properties, Supplier<Double> damage, Supplier<Double> speed)
	{
		super(properties);
		this.damage = damage;
		this.speed = speed;
	}

	@Override
	@SuppressWarnings("deprecation")
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
	{
		if (slot != EquipmentSlot.MAINHAND)
			return super.getDefaultAttributeModifiers(slot);
		double d = damage.get(), s = speed.get();
		if (modifiers == null || d != cachedDamage || s != cachedSpeed)
		{
			cachedDamage = d;
			cachedSpeed = s;
			modifiers = ImmutableMultimap.of(
					Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Fist weapon modifier", d, AttributeModifier.Operation.ADDITION),
					Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Fist weapon modifier", s, AttributeModifier.Operation.ADDITION));
		}
		return modifiers;
	}

	@Override
	public int getEnchantmentValue()
	{
		return 10;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment)
	{
		return ENCHANTMENTS.contains(enchantment);
	}

	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		return EnchantmentHelper.getEnchantments(book).keySet().stream().allMatch(ENCHANTMENTS::contains);
	}
}
