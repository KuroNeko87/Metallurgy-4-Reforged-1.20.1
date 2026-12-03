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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public class ElectrumWeaponEffect extends MetallurgyEffect {

	public ElectrumWeaponEffect()
	{
		super(ModMetals.ELECTRUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	public static final String MAGNET = "magnet";

	/** Magnet: right click pulls the creature you are looking at (up to 8 blocks) towards you (6 s cooldown) */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		ItemStack weapon = player.getItemInHand(hand);
		if (!canBeApplied(player) || player.getCooldowns().isOnCooldown(weapon.getItem()))
			return;
		if (level.isClientSide)
			level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.SHULKER_OPEN, SoundSource.PLAYERS, 1F, 1F, false);
		Vec3 eye = player.getEyePosition();
		Vec3 longLook = player.getLookAngle().scale(8);
		Optional<Entity> target = level.getEntities(player, player.getBoundingBox().expandTowards(longLook).inflate(1),
						e -> !e.isSpectator() && e.isAlive() && e.isPickable())
				.stream()
				.filter(e -> e.getBoundingBox().inflate(0.3).clip(eye, eye.add(longLook)).isPresent())
				.min(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
		if (target.isEmpty())
			return;
		Entity entity = target.get();
		Vec3 toTarget = entity.getEyePosition().subtract(eye);
		Vec3 look = player.getLookAngle();
		entity.setDeltaMovement(look.scale(-toTarget.length() * 0.25));
		entity.hurtMarked = true;
		int density = (int) (toTarget.length() * 5);
		for (int i = 0; i < density; i++)
		{
			Vec3 point = eye.add(toTarget.scale(i / (double) density));
			spawnParticle(level, point.x, point.y, point.z, 1.5F);
		}
		player.getCooldowns().addCooldown(weapon.getItem(), 120);
		weapon.getOrCreateTag().putBoolean(MAGNET, true);
	}
}
