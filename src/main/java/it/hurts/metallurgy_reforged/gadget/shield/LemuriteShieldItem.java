/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget.shield;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * While raised the player is invisible: not rendered, mobs drop them as a target (see GadgetEvents).
 * Cooldown and durability cost scale with how long it was used (max 10 s).
 */
public class LemuriteShieldItem extends MetalShieldItem {

	private static final int MAX_USE = 200;
	/** set while the shield made its user invisible, so the invisibility can be cleared if the use is interrupted */
	public static final String FLAG = "metallurgy_lemurite_invisible";

	public LemuriteShieldItem(Properties properties)
	{
		super(properties, MAX_USE, 17);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		if (!player.getCooldowns().isOnCooldown(this))
		{
			player.setInvisible(true);
			player.getPersistentData().putBoolean(FLAG, true);
			puff(player);
		}
		return super.use(level, player, hand);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft)
	{
		end(entity, Math.max(MAX_USE - timeLeft, 20), stack);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity)
	{
		end(entity, MAX_USE, stack);
		return stack;
	}

	private void end(LivingEntity entity, int cooldown, ItemStack stack)
	{
		puff(entity);
		clearInvisibility(entity);
		if (entity instanceof Player player)
		{
			player.getCooldowns().addCooldown(this, cooldown);
			if (!player.getAbilities().instabuild)
				stack.hurtAndBreak(Math.round(cooldown / 8F), player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
		}
	}

	public static void clearInvisibility(LivingEntity entity)
	{
		entity.getPersistentData().remove(FLAG);
		if (!entity.hasEffect(MobEffects.INVISIBILITY))
			entity.setInvisible(false);
	}

	private static void puff(LivingEntity entity)
	{
		if (entity.level() instanceof ServerLevel level)
			level.sendParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getY() + 1, entity.getZ(), 1, 0, 0, 0, 0);
	}
}
