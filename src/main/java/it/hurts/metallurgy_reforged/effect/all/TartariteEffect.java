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
import it.hurts.metallurgy_reforged.material.ArmorStats;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ToolStats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemAttributeModifierEvent;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class TartariteEffect extends MetallurgyEffect {

	public TartariteEffect()
	{
		super(ModMetals.TARTARITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/**
	 * Paragon absorb: the tartarite crafting recipe (see TartariteParagonRecipe) gives a tartarite item the effects of
	 * another metal. Here: the absorbed metal's extra stats (max health, speed, reach...) are added to the item.
	 */
	@SubscribeEvent
	public void paragonModifiers(ItemAttributeModifierEvent event)
	{
		ItemStack stack = event.getItemStack();
		Metal paragon = Paragon.get(stack);
		if (paragon == null || !isEnabled() || !Paragon.isTartarite(stack))
			return;
		if (stack.getItem() instanceof MetalArmorItem armor && event.getSlotType() == armor.getEquipmentSlot() && paragon.getStats().armor() != null)
		{
			ArmorStats stats = paragon.getStats().armor();
			add(event, Attributes.MAX_HEALTH, "paragon_max_health", stats.maxHealth() / 4D);
			add(event, Attributes.KNOCKBACK_RESISTANCE, "paragon_knockback", stats.knockbackResistance() / 4D);
			add(event, Attributes.MOVEMENT_SPEED, "paragon_speed", stats.movementSpeed() / 4D);
		}
		else if (stack.getItem() instanceof IMetalTool && event.getSlotType() == EquipmentSlot.MAINHAND && paragon.getStats().tool() != null)
		{
			ToolStats stats = paragon.getStats().tool();
			add(event, Attributes.MAX_HEALTH, "paragon_max_health", stats.maxHealth());
			add(event, Attributes.MOVEMENT_SPEED, "paragon_speed", stats.movementSpeed());
			add(event, ForgeMod.BLOCK_REACH.get(), "paragon_reach", stats.reachDistance());
		}
	}

	private static void add(ItemAttributeModifierEvent event, Attribute attribute, String name, double amount)
	{
		if (amount != 0)
			event.addModifier(attribute, new AttributeModifier(
					UUID.nameUUIDFromBytes(("metallurgy:" + name + "/" + event.getSlotType().getName()).getBytes(StandardCharsets.UTF_8)),
					name, amount, AttributeModifier.Operation.ADDITION));
	}
}
