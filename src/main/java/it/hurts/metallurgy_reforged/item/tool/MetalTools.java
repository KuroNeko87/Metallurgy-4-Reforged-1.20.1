/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item.tool;

import com.google.common.collect.Multimap;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.util.MetalAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.item.MetalTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Metal tool classes. Each one adds the optional extra attributes from materials.json
 * (max health, movement speed, attack damage/speed bonus, reach) when held in the main hand.
 */
public final class MetalTools {

	private MetalTools() {}

	static void onUse(ItemStack stack, Metal metal, ToolType type, Level level, Player player, InteractionHand hand)
	{
		for (MetallurgyEffect effect : MetallurgyEffects.forStack(stack, metal, type))
			if (effect.isEnabled())
				effect.rightClickHandler(level, player, hand);
	}

	static void onInventoryTick(Metal metal, ToolType type, ItemStack stack, Level level, Entity entity, int slot, boolean selected)
	{
		for (MetallurgyEffect effect : MetallurgyEffects.forStack(stack, metal, type))
			if (effect.isEnabled())
				effect.inventoryTick(stack, level, entity, slot, selected);
	}

	public static class Axe extends AxeItem implements IMetalTool {
		private final Metal metal;
		private Multimap<Attribute, AttributeModifier> modifiers;

		public Axe(Metal metal, Tier tier, float damage, float speed, Properties props)
		{
			super(tier, damage, speed, props);
			this.metal = metal;
		}

		@Override public Metal getMetal() { return metal; }

		@Override public ToolType getToolType() { return ToolType.AXE; }

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
		{
			MetalTools.onUse(player.getItemInHand(hand), metal, getToolType(), level, player, hand);
			return super.use(level, player, hand);
		}

		@Override
		public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
		{
			MetalTools.onInventoryTick(metal, getToolType(), stack, level, entity, slot, selected);
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
		{
			MetalTooltips.append(stack, metal, getToolType(), tooltip);
		}

		@Override
		public int getMaxDamage(ItemStack stack)
		{
			return Paragon.boostedMaxDamage(stack, super.getMaxDamage(stack));
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
		{
			if (slot != EquipmentSlot.MAINHAND)
				return super.getDefaultAttributeModifiers(slot);
			if (modifiers == null)
				modifiers = MetalAttributes.withToolStats(super.getDefaultAttributeModifiers(slot), metal.getStats().tool());
			return modifiers;
		}
	}

	public static class Hoe extends HoeItem implements IMetalTool {
		private final Metal metal;
		private Multimap<Attribute, AttributeModifier> modifiers;

		public Hoe(Metal metal, Tier tier, int damage, float speed, Properties props)
		{
			super(tier, damage, speed, props);
			this.metal = metal;
		}

		@Override public Metal getMetal() { return metal; }

		@Override public ToolType getToolType() { return ToolType.HOE; }

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
		{
			MetalTools.onUse(player.getItemInHand(hand), metal, getToolType(), level, player, hand);
			return super.use(level, player, hand);
		}

		@Override
		public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
		{
			MetalTools.onInventoryTick(metal, getToolType(), stack, level, entity, slot, selected);
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
		{
			MetalTooltips.append(stack, metal, getToolType(), tooltip);
		}

		@Override
		public int getMaxDamage(ItemStack stack)
		{
			return Paragon.boostedMaxDamage(stack, super.getMaxDamage(stack));
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
		{
			if (slot != EquipmentSlot.MAINHAND)
				return super.getDefaultAttributeModifiers(slot);
			if (modifiers == null)
				modifiers = MetalAttributes.withToolStats(super.getDefaultAttributeModifiers(slot), metal.getStats().tool());
			return modifiers;
		}
	}

	public static class Pickaxe extends PickaxeItem implements IMetalTool {
		private final Metal metal;
		private Multimap<Attribute, AttributeModifier> modifiers;

		public Pickaxe(Metal metal, Tier tier, int damage, float speed, Properties props)
		{
			super(tier, damage, speed, props);
			this.metal = metal;
		}

		@Override public Metal getMetal() { return metal; }

		@Override public ToolType getToolType() { return ToolType.PICKAXE; }

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
		{
			MetalTools.onUse(player.getItemInHand(hand), metal, getToolType(), level, player, hand);
			return super.use(level, player, hand);
		}

		@Override
		public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
		{
			MetalTools.onInventoryTick(metal, getToolType(), stack, level, entity, slot, selected);
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
		{
			MetalTooltips.append(stack, metal, getToolType(), tooltip);
		}

		@Override
		public int getMaxDamage(ItemStack stack)
		{
			return Paragon.boostedMaxDamage(stack, super.getMaxDamage(stack));
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
		{
			if (slot != EquipmentSlot.MAINHAND)
				return super.getDefaultAttributeModifiers(slot);
			if (modifiers == null)
				modifiers = MetalAttributes.withToolStats(super.getDefaultAttributeModifiers(slot), metal.getStats().tool());
			return modifiers;
		}
	}

	public static class Shovel extends ShovelItem implements IMetalTool {
		private final Metal metal;
		private Multimap<Attribute, AttributeModifier> modifiers;

		public Shovel(Metal metal, Tier tier, float damage, float speed, Properties props)
		{
			super(tier, damage, speed, props);
			this.metal = metal;
		}

		@Override public Metal getMetal() { return metal; }

		@Override public ToolType getToolType() { return ToolType.SHOVEL; }

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
		{
			MetalTools.onUse(player.getItemInHand(hand), metal, getToolType(), level, player, hand);
			return super.use(level, player, hand);
		}

		@Override
		public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
		{
			MetalTools.onInventoryTick(metal, getToolType(), stack, level, entity, slot, selected);
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
		{
			MetalTooltips.append(stack, metal, getToolType(), tooltip);
		}

		@Override
		public int getMaxDamage(ItemStack stack)
		{
			return Paragon.boostedMaxDamage(stack, super.getMaxDamage(stack));
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
		{
			if (slot != EquipmentSlot.MAINHAND)
				return super.getDefaultAttributeModifiers(slot);
			if (modifiers == null)
				modifiers = MetalAttributes.withToolStats(super.getDefaultAttributeModifiers(slot), metal.getStats().tool());
			return modifiers;
		}
	}

	public static class Sword extends SwordItem implements IMetalTool {
		private final Metal metal;
		private Multimap<Attribute, AttributeModifier> modifiers;

		public Sword(Metal metal, Tier tier, int damage, float speed, Properties props)
		{
			super(tier, damage, speed, props);
			this.metal = metal;
		}

		@Override public Metal getMetal() { return metal; }

		@Override public ToolType getToolType() { return ToolType.SWORD; }

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
		{
			MetalTools.onUse(player.getItemInHand(hand), metal, getToolType(), level, player, hand);
			return super.use(level, player, hand);
		}

		@Override
		public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
		{
			MetalTools.onInventoryTick(metal, getToolType(), stack, level, entity, slot, selected);
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
		{
			MetalTooltips.append(stack, metal, getToolType(), tooltip);
		}

		@Override
		public int getMaxDamage(ItemStack stack)
		{
			return Paragon.boostedMaxDamage(stack, super.getMaxDamage(stack));
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot)
		{
			if (slot != EquipmentSlot.MAINHAND)
				return super.getDefaultAttributeModifiers(slot);
			if (modifiers == null)
				modifiers = MetalAttributes.withToolStats(super.getDefaultAttributeModifiers(slot), metal.getStats().tool());
			return modifiers;
		}
	}
}
