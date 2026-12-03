/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.effect.all.HaderothEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;

public class HaderothArmorEffect extends MetallurgyEffect {

	public HaderothArmorEffect()
	{
		super(ModMetals.HADEROTH);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Adaptability: reborn (Metamorph) haderoth armor pieces each give an immunity */
	@SubscribeEvent
	public void buffWearer(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || !isEnabled() || !isHaderothAllEnabled())
			return;
		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			if (slot.getType() != EquipmentSlot.Type.ARMOR)
				continue;
			ItemStack stack = entity.getItemBySlot(slot);
			if (!HaderothEffect.isReborn(stack) || !Paragon.isMadeOf(stack, metal))
				continue;
			switch (slot)
			{
				case HEAD -> entity.removeEffect(MobEffects.HUNGER);
				case CHEST -> {
					if (entity.tickCount % 40 == 0)
						entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false));
				}
				case LEGS -> entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
				case FEET -> entity.removeEffect(MobEffects.LEVITATION);
				default -> { }
			}
		}
	}

	private boolean isHaderothAllEnabled()
	{
		MetallurgyEffect all = MetallurgyEffects.get(metal, EffectCategory.ALL);
		return all != null && all.isEnabled();
	}
}
