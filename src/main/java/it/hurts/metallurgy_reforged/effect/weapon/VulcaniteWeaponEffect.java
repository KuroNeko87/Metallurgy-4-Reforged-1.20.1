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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class VulcaniteWeaponEffect extends MetallurgyEffect implements ProgressiveEffect {

	public VulcaniteWeaponEffect()
	{
		super(ModMetals.VULCANITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	public static final String PRIMED = "primed";

	/** Right click to prime the weapon: the next hit makes the target explode (if you wait too long, it explodes on you) */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		ItemStack weapon = player.getItemInHand(hand);
		if (!canBeApplied(player) || player.getCooldowns().isOnCooldown(weapon.getItem()) || (weapon.hasTag() && weapon.getTag().getBoolean(PRIMED)))
			return;
		player.playSound(SoundEvents.TNT_PRIMED, 0.75F, 1.25F);
		if (level.isClientSide)
			return;
		weapon.getOrCreateTag().putBoolean(PRIMED, true);
		EffectBundle bundle = getBundle(player);
		bundle.resetProgress(player);
		bundle.incrementStep(player);
		// 1.12.2: 2.5 s fuse. The blast grows as the fuse burns down (power uses the remaining cooldown below)
		player.getCooldowns().addCooldown(weapon.getItem(), 50);
	}

	@SubscribeEvent
	public void explodeEnemy(LivingDamageEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || attacker.level().isClientSide || !canBeApplied(attacker))
			return;
		ItemStack weapon = attacker.getMainHandItem();
		if (!weapon.hasTag() || !weapon.getTag().getBoolean(PRIMED))
			return;
		weapon.getTag().putBoolean(PRIMED, false);
		LivingEntity target = event.getEntity();
		float cooldown = attacker instanceof Player player ? player.getCooldowns().getCooldownPercent(weapon.getItem(), 0) : 1F;
		float power = 0.32F + (1F - cooldown) * 1.1F;
		attacker.level().explode(attacker, target.getX(), target.getY(), target.getZ(), power, Level.ExplosionInteraction.NONE);
		target.knockback(2F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
		if (attacker instanceof Player player)
			getBundle(player).resetProgress(player);
	}

	/** Primed for too long (6 s): it blows up in your hands */
	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (level.isClientSide || step != maxSteps)
			return;
		ItemStack weapon = player.getMainHandItem();
		if (weapon.hasTag() && weapon.getTag().getBoolean(PRIMED))
		{
			weapon.getTag().putBoolean(PRIMED, false);
			level.explode(null, player.getX(), player.getY() + 0.65, player.getZ(), 0.8F, Level.ExplosionInteraction.NONE);
		}
	}
}
