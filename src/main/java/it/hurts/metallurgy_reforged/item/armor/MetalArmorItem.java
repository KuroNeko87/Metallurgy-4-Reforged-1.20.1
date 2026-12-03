/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item.armor;

import com.google.common.collect.Multimap;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.MetalArmorMaterial;
import it.hurts.metallurgy_reforged.util.MetalAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.item.MetalTooltips;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class MetalArmorItem extends ArmorItem {

	private final Metal metal;
	private Multimap<Attribute, AttributeModifier> modifiers;

	public MetalArmorItem(Metal metal, MetalArmorMaterial material, Type type)
	{
		super(material, type, new Properties());
		this.metal = metal;
	}

	public Metal getMetal()
	{
		return metal;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
	{
		for (MetallurgyEffect effect : MetallurgyEffects.forStack(stack, metal, null))
			if (effect.isEnabled())
				effect.inventoryTick(stack, level, entity, slot, selected);
	}

	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return Paragon.boostedMaxDamage(stack, super.getMaxDamage(stack));
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
	{
		MetalTooltips.append(stack, metal, null, tooltip);
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
	{
		if (slot != getEquipmentSlot())
			return super.getDefaultAttributeModifiers(slot);
		if (modifiers == null)
			modifiers = MetalAttributes.withArmorStats(super.getDefaultAttributeModifiers(slot), metal.getStats().armor(), getType());
		return modifiers;
	}
}
