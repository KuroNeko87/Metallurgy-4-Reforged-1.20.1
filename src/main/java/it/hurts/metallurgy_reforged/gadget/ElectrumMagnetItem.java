/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

/** Pulls dropped items within 6 blocks while in the inventory. Sneak + use cycles off / metals only / everything. */
public class ElectrumMagnetItem extends Item {

	private static final String STATUS = "status";
	private static final int RADIUS = 6;
	private static final String[] MODES = {"disabled", "metal_only", "enabled"};
	private static final List<TagKey<Item>> METAL_TAGS = List.of(Tags.Items.INGOTS, Tags.Items.NUGGETS, Tags.Items.DUSTS,
			Tags.Items.ORES, Tags.Items.RAW_MATERIALS, Tags.Items.STORAGE_BLOCKS);

	public ElectrumMagnetItem(Properties properties)
	{
		super(properties);
	}

	public static int getStatus(ItemStack stack)
	{
		return stack.hasTag() ? Math.min(stack.getTag().getInt(STATUS), 2) : 0;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		if (!player.isShiftKeyDown())
			return InteractionResultHolder.pass(stack);
		int status = (getStatus(stack) + 1) % 3;
		stack.getOrCreateTag().putInt(STATUS, status);
		level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.2F, 0.3F + status / 2F * 0.6F);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected)
	{
		int status = getStatus(stack);
		if (status == 0 || level.isClientSide || holder.isSpectator())
			return;
		Predicate<ItemEntity> filter = status == 1 ? item -> isMetal(item.getItem()) : item -> true;
		List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, holder.getBoundingBox().inflate(RADIUS), filter.and(Entity::isAlive));
		for (ItemEntity item : items)
		{
			Vec3 toHolder = holder.position().subtract(item.position()).normalize();
			item.setNoPickUpDelay();
			item.setDeltaMovement(toHolder.scale(0.4));
			item.hasImpulse = true;
		}
	}

	private static boolean isMetal(ItemStack stack)
	{
		if (stack.is(ItemTags.BEACON_PAYMENT_ITEMS))
			return true;
		for (TagKey<Item> tag : METAL_TAGS)
			if (stack.is(tag))
				return true;
		return false;
	}

	@Override
	public boolean isFoil(ItemStack stack)
	{
		return getStatus(stack) == 2;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.translatable("tooltip.metallurgy.electrum_magnet"));
		tooltip.add(Component.translatable("tooltip.metallurgy.electrum_magnet_mode").append(" ")
				.append(Component.translatable("tooltip.metallurgy.electrum_magnet_" + MODES[getStatus(stack)])));
		tooltip.add(Component.translatable("tooltip.metallurgy.electrum_magnet_cycle").withStyle(ChatFormatting.DARK_GRAY));
	}
}
