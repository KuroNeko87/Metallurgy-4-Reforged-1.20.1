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
import it.hurts.metallurgy_reforged.item.tool.IMetalTool;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;

import javax.annotation.Nullable;

public class PlatinumEffect extends MetallurgyEffect {

	public PlatinumEffect()
	{
		super(ModMetals.PLATINUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Flawless: platinum tools and weapons become unbreakable once held (not armor) */
	@Override
	public boolean appliesTo(@Nullable ToolType toolType)
	{
		return toolType != null;
	}

	@Override
	public int getLevel(LivingEntity entity)
	{
		if (entity == null || !isEnabled())
			return 0;
		ItemStack held = entity.getMainHandItem();
		return held.getItem() instanceof IMetalTool && Paragon.isMadeOf(held, metal) ? 1 : 0;
	}

	@SubscribeEvent
	public void onEquip(LivingEquipmentChangeEvent event)
	{
		if (event.getSlot() == EquipmentSlot.MAINHAND && canBeApplied(event.getEntity()))
			event.getTo().getOrCreateTag().putBoolean("Unbreakable", true);
	}
}
