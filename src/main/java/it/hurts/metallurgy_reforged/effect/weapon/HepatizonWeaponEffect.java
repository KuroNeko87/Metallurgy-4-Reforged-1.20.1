/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.weapon;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class HepatizonWeaponEffect extends MetallurgyEffect {

	public HepatizonWeaponEffect()
	{
		super(ModMetals.HEPATIZON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Disarm: 1 in 8 hits makes the target drop a random piece of equipment */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		if (target.getRandom().nextInt(8) != 0)
			return;
		List<EquipmentSlot> equipped = new ArrayList<>();
		for (EquipmentSlot slot : EquipmentSlot.values())
			if (!target.getItemBySlot(slot).isEmpty())
				equipped.add(slot);
		if (equipped.isEmpty())
			return;
		EquipmentSlot slot = equipped.get(target.getRandom().nextInt(equipped.size()));
		ItemStack stack = target.getItemBySlot(slot);
		target.setItemSlot(slot, ItemStack.EMPTY);
		if (stack.isDamageableItem())
			stack.setDamageValue(stack.getMaxDamage() - (target.getRandom().nextInt(Math.max(1, stack.getMaxDamage() / 2)) + 1));
		target.spawnAtLocation(stack, target.getBbHeight() / 2);
		for (int i = 0; i < 10; i++)
			spawnParticle(target, 2.5F);
	}
}
