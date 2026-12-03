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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class QuicksilverWeaponEffect extends MetallurgyEffect implements ProgressiveEffect {

	public QuicksilverWeaponEffect()
	{
		super(ModMetals.QUICKSILVER);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Swift strike: after a hit you dash through the target, hitting it again on the way */
	@SubscribeEvent
	public void swiftStrike(LivingDamageEvent event)
	{
		if (event.isCanceled() || !(event.getSource().getDirectEntity() instanceof Player attacker) || attacker.level().isClientSide || !canBeApplied(attacker))
			return;
		EffectBundle bundle = getBundle(attacker);
		if (!bundle.isEffectInProgress())
			bundle.incrementStep(attacker);
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (level.isClientSide)
			return;
		EffectBundle bundle = getBundle(player);
		LivingEntity target = player.getLastHurtMob();
		if (step < maxSteps && target != null)
		{
			if (step == 1)
			{
				Vec3 velocity = target.position().subtract(player.position()).scale(0.6);
				bundle.put("vx", (float) velocity.x);
				bundle.put("vy", (float) velocity.y);
				bundle.put("vz", (float) velocity.z);
			}
			player.setDeltaMovement(bundle.getFloat("vx"), bundle.getFloat("vy"), bundle.getFloat("vz"));
			player.hurtMarked = true;
			if (target.getBoundingBox().intersects(player.getBoundingBox()))
			{
				target.invulnerableTime = 0;
				target.hurt(level.damageSources().playerAttack(player), 4F);
				for (int i = 0; i < 10; i++)
					spawnParticle(target, 2F);
			}
			player.setInvulnerable(true);
		}
		else
		{
			player.setDeltaMovement(Vec3.ZERO);
			player.hurtMarked = true;
			player.setInvulnerable(false);
		}
	}
}
