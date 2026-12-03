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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class SanguiniteWeaponEffect extends MetallurgyEffect {

	public SanguiniteWeaponEffect()
	{
		super(ModMetals.SANGUINITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Voracity: the hungrier you are, the more damage you deal (up to 20); kills feed you */
	@SubscribeEvent
	public void devourHit(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof Player attacker) || !canBeApplied(attacker))
			return;
		int voracity = 20 - attacker.getFoodData().getFoodLevel();
		event.setAmount(Math.min(event.getAmount() + voracity, 20F));
		for (int i = 0; i < 10; i++)
			spawnParticle(event.getEntity(), 2F);
	}

	@SubscribeEvent
	public void devourKill(LivingDeathEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof Player attacker) || !canBeApplied(attacker))
			return;
		FoodData food = attacker.getFoodData();
		food.setFoodLevel(Math.min(20, food.getFoodLevel() + Math.round(event.getEntity().getMaxHealth() / 5F)));
		attacker.addEffect(new MobEffectInstance(MobEffects.HUNGER, 80));
	}
}
