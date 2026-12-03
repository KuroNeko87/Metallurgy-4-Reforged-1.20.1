/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.advancement.ModTriggers;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.material.ModMetals;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ShadowIronArmorEffect extends MetallurgyEffect {

	public ShadowIronArmorEffect()
	{
		super(ModMetals.SHADOW_IRON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Evasion: chance to dodge an attack, damaging a random armor piece instead */
	@SubscribeEvent
	public void evade(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		int level = getLevel(entity);
		if (level == 0 || Math.random() >= level / 10F)
			return;
		List<EquipmentSlot> slots = new ArrayList<>();
		for (EquipmentSlot slot : EquipmentSlot.values())
			if (slot.getType() == EquipmentSlot.Type.ARMOR && entity.getItemBySlot(slot).getItem() instanceof MetalArmorItem armor && armor.getMetal() == metal)
				slots.add(slot);
		if (slots.isEmpty())
			return;
		EquipmentSlot slot = slots.get(entity.getRandom().nextInt(slots.size()));
		ItemStack piece = entity.getItemBySlot(slot);
		piece.hurtAndBreak(Math.round(event.getAmount() / 200F * piece.getMaxDamage()), entity, e -> e.broadcastBreakEvent(slot));
		event.setCanceled(true);
		ModTriggers.fire(ModTriggers.LOYAL_FRIENDS, entity);
		Vec3 look = entity.getLookAngle().scale(0.5);
		entity.level().playSound(null, entity.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1F, 1F);
		for (int i = 0; i < 10; i++)
			spawnParticle(entity.level(), entity.getX() + look.x, entity.getY() + 1.1, entity.getZ() + look.z, 1.25F);
	}
}
