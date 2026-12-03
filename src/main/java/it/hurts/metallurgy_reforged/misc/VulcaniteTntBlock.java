/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import it.hurts.metallurgy_reforged.entity.VulcaniteTnt;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** V.T.N.T.: mining explosive (port of BlockMetallurgyTNT / ExplosiveType.VULCANITE) */
public class VulcaniteTntBlock extends TntBlock {

	public VulcaniteTntBlock(Properties properties)
	{
		super(properties);
	}

	@Override
	public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter)
	{
		prime(level, pos, igniter);
	}

	public static void prime(Level level, BlockPos pos, @Nullable LivingEntity igniter)
	{
		if (level.isClientSide)
			return;
		VulcaniteTnt tnt = new VulcaniteTnt(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, igniter);
		level.addFreshEntity(tnt);
		level.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1F, 1F);
		level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
	}

	@Override
	public void wasExploded(Level level, BlockPos pos, Explosion explosion)
	{
		if (level.isClientSide)
			return;
		VulcaniteTnt tnt = new VulcaniteTnt(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, explosion.getIndirectSourceEntity());
		int fuse = tnt.getFuse();
		tnt.setFuse((short) (level.random.nextInt(fuse / 4) + fuse / 8));
		level.addFreshEntity(tnt);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
	{
		for (String line : Component.translatable("tooltip.metallurgy.vulcanite_tnt").getString().split("\n"))
			tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
	}
}
