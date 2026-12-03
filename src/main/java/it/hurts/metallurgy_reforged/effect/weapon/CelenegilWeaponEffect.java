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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

public class CelenegilWeaponEffect extends MetallurgyEffect {

	public CelenegilWeaponEffect()
	{
		super(ModMetals.CELENEGIL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	public static final String GLORY = "glory_seeker";

	/** Glory Seeker (right click to toggle): +35% damage, kills give speed and strength, but a hit that doesn't kill puts the weapon on a 5 s cooldown */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		if (!canBeApplied(player))
			return;
		CompoundTag tag = player.getItemInHand(hand).getOrCreateTag();
		boolean enabled = !tag.getBoolean(GLORY);
		tag.putBoolean(GLORY, enabled);
		if (level.isClientSide)
			level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1F, enabled ? 1F : 0.5F, false);
	}

	@SubscribeEvent
	public void onAttack(LivingDamageEvent event)
	{
		if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		ItemStack weapon = attacker.getMainHandItem();
		if (attacker instanceof Player player && player.getCooldowns().isOnCooldown(weapon.getItem()))
		{
			event.setCanceled(true);
			return;
		}
		if (!weapon.hasTag() || !weapon.getTag().getBoolean(GLORY))
			return;
		event.setAmount(event.getAmount() * 1.35F);
		if (event.getEntity().getHealth() - event.getAmount() <= 0)
		{
			attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 0));
			attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 0));
		}
		else if (attacker instanceof Player player)
			player.getCooldowns().addCooldown(weapon.getItem(), 100);
	}
}
