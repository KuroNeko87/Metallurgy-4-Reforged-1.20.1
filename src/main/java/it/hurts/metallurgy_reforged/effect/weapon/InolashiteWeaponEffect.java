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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class InolashiteWeaponEffect extends MetallurgyEffect implements ProgressiveEffect {

	public InolashiteWeaponEffect()
	{
		super(ModMetals.INOLASHITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Echo: every hit is followed by a second hit half a second later */
	@SubscribeEvent
	public void doubleHit(LivingDamageEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof Player attacker) || attacker.level().isClientSide || !canBeApplied(attacker))
			return;
		EffectBundle bundle = getBundle(attacker);
		if (!bundle.isEffectInProgress())
			bundle.incrementStep(attacker);
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		LivingEntity target = player.getLastHurtMob();
		if (level.isClientSide || target == null || !target.isAlive())
			return;
		AttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
		double base = attackSpeed.getBaseValue();
		attackSpeed.setBaseValue(1000);
		player.resetAttackStrengthTicker();
		target.invulnerableTime = 0;
		player.attack(target);
		player.swing(InteractionHand.MAIN_HAND, true);
		attackSpeed.setBaseValue(base);
	}
}
