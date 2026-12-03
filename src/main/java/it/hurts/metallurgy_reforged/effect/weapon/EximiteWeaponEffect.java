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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class EximiteWeaponEffect extends MetallurgyEffect {

	public EximiteWeaponEffect()
	{
		super(ModMetals.EXIMITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** 50% more damage and more loot in the End */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (event.getSource().getEntity() instanceof LivingEntity attacker && canBeApplied(attacker)
				&& event.getEntity().level().dimension() == Level.END)
		{
			event.setAmount(event.getAmount() * 1.5F);
			for (int i = 0; i < 15; i++)
				spawnParticle(event.getEntity(), 2F);
		}
	}

	@SubscribeEvent
	public void onDrops(LivingDropsEvent event)
	{
		if (event.getSource().getEntity() instanceof LivingEntity attacker && canBeApplied(attacker)
				&& event.getEntity() instanceof Mob && event.getEntity().level().dimension() == Level.END)
			for (ItemEntity drop : event.getDrops())
				drop.getItem().grow(attacker.getRandom().nextInt(3));
	}
}
