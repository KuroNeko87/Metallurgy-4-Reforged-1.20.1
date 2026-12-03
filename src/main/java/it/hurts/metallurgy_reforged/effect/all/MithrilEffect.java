/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.all;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.item.tool.IMetalTool;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.List;
import java.util.UUID;

public class MithrilEffect extends MetallurgyEffect {

	public MithrilEffect()
	{
		super(ModMetals.MITHRIL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	private static final UUID PROTECTION_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-1111033DB5CF");
	private static final UUID TOUGHNESS_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-1111133DB5CF");
	private static final UUID ATTACK_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-1111233DB5CF");
	private static final UUID BASE_ATTACK_SPEED_UUID = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");

	/** Arcane boost: one level per enchantment, up to 5 */
	public static int arcaneBoost(ItemStack stack)
	{
		return Math.min(EnchantmentHelper.getEnchantments(stack).size(), 5);
	}

	/**
	 * Arcane: enchanted mithril gear gets stronger (armor: +1 armor and +0.5 toughness per level; weapons: +3 damage
	 * plus 1 per level and sword attack speed; tools: +1.5 mining speed per level). In 1.12.2 these were written
	 * into the item NBT; here they are computed live from the enchantments.
	 */
	@SubscribeEvent
	public void addArcaneModifiers(ItemAttributeModifierEvent event)
	{
		ItemStack stack = event.getItemStack();
		if (!isEnabled() || !Paragon.isMadeOf(stack, metal))
			return;
		int boost = arcaneBoost(stack);
		if (boost == 0)
			return;
		if (stack.getItem() instanceof MetalArmorItem armor && event.getSlotType() == armor.getEquipmentSlot())
		{
			event.addModifier(Attributes.ARMOR, new AttributeModifier(PROTECTION_UUID, "Mithril armor buff", boost, AttributeModifier.Operation.ADDITION));
			event.addModifier(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(TOUGHNESS_UUID, "Mithril toughness buff", boost * 0.5, AttributeModifier.Operation.ADDITION));
		}
		else if (stack.getItem() instanceof IMetalTool && event.getSlotType() == EquipmentSlot.MAINHAND)
		{
			event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(ATTACK_UUID, "Mithril attack buff", 3 + boost, AttributeModifier.Operation.ADDITION));
			for (AttributeModifier mod : List.copyOf(event.getModifiers().get(Attributes.ATTACK_SPEED)))
				if (mod.getId().equals(BASE_ATTACK_SPEED_UUID))
					event.removeModifier(Attributes.ATTACK_SPEED, mod);
			event.addModifier(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Mithril attack speed", -2.4, AttributeModifier.Operation.ADDITION));
		}
	}

	@SubscribeEvent
	public void addEfficiency(PlayerEvent.BreakSpeed event)
	{
		ItemStack tool = event.getEntity().getMainHandItem();
		if (isEnabled() && tool.getItem() instanceof IMetalTool && Paragon.isMadeOf(tool, metal))
		{
			int boost = arcaneBoost(tool);
			if (boost > 0)
				event.setNewSpeed(event.getNewSpeed() + boost * 1.5F);
		}
	}
}
