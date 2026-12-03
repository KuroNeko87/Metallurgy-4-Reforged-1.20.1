/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Flint and Vulcanite: always sets a 3x3 patch of fire; sneak-use pours a lava source (20 s cooldown, 25 durability).
 */
public class VulcaniteLighterItem extends IgnatiusLighterItem {

	public VulcaniteLighterItem(Properties properties)
	{
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		Player player = context.getPlayer();
		if (player == null)
			return InteractionResult.PASS;
		if (igniteTnt(context))
			return InteractionResult.sidedSuccess(context.getLevel().isClientSide);

		Level level = context.getLevel();
		BlockPos target = context.getClickedPos().relative(context.getClickedFace());
		if (!player.mayUseItemAt(target, context.getClickedFace(), context.getItemInHand()))
			return InteractionResult.FAIL;

		if (!player.isShiftKeyDown())
		{
			level.playSound(player, target, SoundEvents.GHAST_SHOOT, SoundSource.BLOCKS, 1F, 2F);
			fireArea(level, target, player);
			damage(context, 1);
			return InteractionResult.sidedSuccess(level.isClientSide);
		}

		BlockState existing = level.getBlockState(target);
		if (!existing.canBeReplaced())
			return InteractionResult.FAIL;
		level.playSound(player, target, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1F, 1F);
		if (!level.isClientSide)
			level.setBlock(target, Blocks.LAVA.defaultBlockState(), 11);
		if (!player.getAbilities().instabuild)
			player.getCooldowns().addCooldown(this, 400);
		damage(context, 25);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}
}
