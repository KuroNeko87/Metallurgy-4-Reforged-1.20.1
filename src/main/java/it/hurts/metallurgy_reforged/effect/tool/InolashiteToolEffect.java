/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.tool;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class InolashiteToolEffect extends MetallurgyEffect {

	public InolashiteToolEffect()
	{
		super(ModMetals.INOLASHITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	private static final int RANGE = 6;

	/**
	 * Right click: dig a straight tunnel up to 6 blocks in the direction you're facing and teleport to its far end
	 * (10 s cooldown). Looking roughly horizontally digs a 1x2 tunnel (snapped to N/S/E/W); looking steeply up or
	 * down digs a 1x1 shaft. The tunnel stops at the first block the tool can't harvest.
	 * NOTE: 1.12.2 followed the exact view ray, which made scattered "staircase" holes instead of a tunnel.
	 */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		ItemStack tool = player.getItemInHand(hand);
		if (!canBeApplied(player) || player.getCooldowns().isOnCooldown(tool.getItem()))
			return;
		float pitch = player.getXRot();
		Direction dir = pitch <= -60 ? Direction.UP : pitch >= 60 ? Direction.DOWN : player.getDirection();
		boolean horizontal = dir.getAxis().isHorizontal();
		BlockPos feet = player.blockPosition();
		// shafts start above the head / below the feet
		BlockPos start = dir == Direction.UP ? feet.above(2) : dir == Direction.DOWN ? feet.below() : feet.relative(dir);

		BlockPos lastFree = null;
		for (int i = 0; i < RANGE; i++)
		{
			BlockPos base = start.relative(dir, i);
			List<BlockPos> column = horizontal ? List.of(base, base.above()) : List.of(base);
			boolean blocked = false;
			for (BlockPos dig : column)
			{
				BlockState state = level.getBlockState(dig);
				if (state.getCollisionShape(level, dig).isEmpty())
					continue;
				if (!canToolHarvest(tool, state, level, dig))
				{
					blocked = true;
					break;
				}
				if (!level.isClientSide)
				{
					level.destroyBlock(dig, true, player);
					tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
				}
			}
			if (blocked)
				break;
			// where the player would stand at this step of the tunnel
			BlockPos stand = horizontal ? base : dir == Direction.UP ? base.below() : base;
			lastFree = stand;
		}
		player.swing(hand);
		if (lastFree == null)
			return;
		// going down: land on the first solid block below the shaft end
		if (dir == Direction.DOWN && !level.isClientSide)
			while (lastFree.getY() > level.getMinBuildHeight() && isFree(level, lastFree.below()))
				lastFree = lastFree.below();
		teleport(level, player, lastFree.getX() + 0.5, lastFree.getY(), lastFree.getZ() + 0.5);
		level.playSound(player, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 1F);
		player.getCooldowns().addCooldown(tool.getItem(), 20 * 10);
		player.invulnerableTime = 20;
	}

	private static boolean isFree(Level level, BlockPos pos)
	{
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	private static void teleport(Level level, Player player, double x, double y, double z)
	{
		if (level.isClientSide)
		{
			for (int j = 0; j < 128; j++)
			{
				double d = j / 127D;
				level.addParticle(ParticleTypes.PORTAL,
						player.getX() + (x - player.getX()) * d + (Math.random() - 0.5) * player.getBbWidth() * 2,
						player.getY() + (y - player.getY()) * d + Math.random() * player.getBbHeight(),
						player.getZ() + (z - player.getZ()) * d + (Math.random() - 0.5) * player.getBbWidth() * 2,
						(Math.random() - 0.5) * 0.2, (Math.random() - 0.5) * 0.2, (Math.random() - 0.5) * 0.2);
			}
		}
		else
			player.teleportTo(x, y, z);
	}
}
