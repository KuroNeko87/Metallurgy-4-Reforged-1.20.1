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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public class KalendriteArmorEffect extends MetallurgyEffect {

	public KalendriteArmorEffect()
	{
		super(ModMetals.KALENDRITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final String TIMESTAMP = "damage_timestamp";

	/** Second Wind: regeneration after not taking damage for a while (sooner with more pieces) */
	@SubscribeEvent
	public void registerDamageTimestamp(LivingDamageEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (!canBeApplied(entity))
			return;
		ItemStack armor = getArmorRepr(entity);
		if (armor.hasTag() && entity.hasEffect(MobEffects.REGENERATION))
			entity.removeEffect(MobEffects.REGENERATION);
		armor.getOrCreateTag().putLong(TIMESTAMP, entity.level().getGameTime());
	}

	@SubscribeEvent
	public void regenHealth(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || entity.tickCount % 4 != 0)
			return;
		int level = getLevel(entity);
		if (level == 0)
			return;
		CompoundTag data = getArmorRepr(entity).getTag();
		if (data != null && data.contains(TIMESTAMP))
		{
			long delta = entity.level().getGameTime() - data.getLong(TIMESTAMP);
			int delay = 20 << (5 - level);
			MobEffectInstance regen = entity.getEffect(MobEffects.REGENERATION);
			if (delta >= delay && (regen == null || regen.getDuration() <= 200))
				entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 410, level - 1));
		}
	}
}
