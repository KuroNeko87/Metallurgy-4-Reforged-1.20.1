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

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class AngmallenWeaponEffect extends MetallurgyEffect {

	public AngmallenWeaponEffect()
	{
		super(ModMetals.ANGMALLEN);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Reactive I: 75% more damage against armored targets */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		LivingEntity target = event.getEntity();

		boolean armored = false;
		for (ItemStack stack : target.getArmorSlots())
			if (stack.getItem() instanceof ArmorItem)
				armored = true;
		if (armored)
		{
			event.setAmount(event.getAmount() * 1.75F);
			for (int i = 0; i < 10; i++)
				spawnParticle(target, 1.5F);
		}
	}
}
