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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VyroxeresArmorEffect extends MetallurgyEffect {

	public VyroxeresArmorEffect()
	{
		super(ModMetals.VYROXERES);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final UUID PROTECTION_UUID = UUID.fromString("91AEAB56-376B-1298-935B-2F7F68070333");

	/** Alchemist's Armor: extra armor points for every active potion effect level */
	@SubscribeEvent
	public void onEffectAdded(MobEffectEvent.Added event)
	{
		MobEffectInstance old = event.getOldEffectInstance();
		MobEffectInstance added = event.getEffectInstance();
		if (old != null && old.getAmplifier() == added.getAmplifier())
			return;
		Set<MobEffectInstance> effects = new HashSet<>(event.getEntity().getActiveEffects());
		if (old != null)
			effects.remove(old);
		effects.add(added);
		update(event.getEntity(), effects);
	}

	@SubscribeEvent
	public void onEffectRemoved(MobEffectEvent.Remove event)
	{
		if (event.getEffectInstance() != null)
			removed(event.getEntity(), event.getEffectInstance());
	}

	@SubscribeEvent
	public void onEffectExpired(MobEffectEvent.Expired event)
	{
		if (event.getEffectInstance() != null)
			removed(event.getEntity(), event.getEffectInstance());
	}

	private void removed(LivingEntity entity, MobEffectInstance instance)
	{
		Set<MobEffectInstance> effects = new HashSet<>(entity.getActiveEffects());
		effects.remove(instance);
		update(entity, effects);
	}

	private void update(LivingEntity entity, Collection<MobEffectInstance> effects)
	{
		AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
		if (armor == null || entity.level().isClientSide)
			return;
		armor.removeModifier(PROTECTION_UUID);
		int level = getLevel(entity);
		if (level == 0)
			return;
		int stacks = effects.stream().mapToInt(e -> e.getAmplifier() + 1).sum();
		if (stacks > 0)
			armor.addTransientModifier(new AttributeModifier(PROTECTION_UUID, "Vyroxeres protection",
					stacks * (level <= 2 ? level : level - 0.5), AttributeModifier.Operation.ADDITION));
	}

	@SubscribeEvent
	public void onEquipmentChange(LivingEquipmentChangeEvent event)
	{
		if (event.getSlot().getType() == EquipmentSlot.Type.ARMOR && !canBeApplied(event.getEntity()))
		{
			AttributeInstance armor = event.getEntity().getAttribute(Attributes.ARMOR);
			if (armor != null)
				armor.removeModifier(PROTECTION_UUID);
		}
	}
}
