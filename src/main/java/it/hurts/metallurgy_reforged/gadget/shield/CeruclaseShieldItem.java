/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget.shield;

import it.hurts.metallurgy_reforged.gadget.Gadgets;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Raising it builds a hollow sphere of ice (radius 5) around the player, which melts away once lowered */
public class CeruclaseShieldItem extends MetalShieldItem {

	private static final String POS_KEY = "metallurgy_ice_shield_pos";
	private static final int RANGE = 5;

	public CeruclaseShieldItem(Properties properties)
	{
		super(properties, 200, 18);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		UseAnim other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND).getUseAnimation();
		if (!level.isClientSide && !player.getPersistentData().contains(POS_KEY) && other != UseAnim.EAT && other != UseAnim.DRINK)
		{
			BlockPos centre = player.blockPosition();
			player.fallDistance /= 2F;
			buildSphere(level, centre);
			player.getPersistentData().putLong(POS_KEY, centre.asLong());
			level.playSound(null, centre, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1F, 2F);
		}
		return super.use(level, player, hand);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft)
	{
		removeShield(level, entity);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity)
	{
		removeShield(level, entity);
		return stack;
	}

	public static void removeShield(Level level, Entity entity)
	{
		if (level.isClientSide)
			return;
		CompoundTag data = entity.getPersistentData();
		if (!data.contains(POS_KEY))
			return;
		BlockPos centre = BlockPos.of(data.getLong(POS_KEY));
		data.remove(POS_KEY);
		forEachShellPos(centre, pos -> {
			if (level.getBlockState(pos).is(Gadgets.ICE_SHIELD.get()))
				level.scheduleTick(pos, Gadgets.ICE_SHIELD.get(), 10 + level.random.nextInt(11));
		});
		if (entity instanceof Player player)
			player.getCooldowns().addCooldown(Gadgets.CERUCLASE_SHIELD.get(), 140);
	}

	private static void buildSphere(Level level, BlockPos centre)
	{
		BlockState ice = Gadgets.ICE_SHIELD.get().defaultBlockState();
		forEachShellPos(centre, pos -> {
			BlockState state = level.getBlockState(pos);
			if (state.canBeReplaced() && state.getFluidState().isEmpty() || state.getBlock() instanceof BushBlock)
				level.setBlockAndUpdate(pos, ice);
		});
	}

	private static void forEachShellPos(BlockPos centre, java.util.function.Consumer<BlockPos> action)
	{
		for (int x = -RANGE - 1; x <= RANGE + 1; x++)
			for (int y = -RANGE - 1; y <= RANGE + 1; y++)
				for (int z = -RANGE - 1; z <= RANGE + 1; z++)
					if (Math.ceil(Math.sqrt(x * x + y * y + z * z)) == RANGE)
						action.accept(centre.offset(x, y, z));
	}
}
