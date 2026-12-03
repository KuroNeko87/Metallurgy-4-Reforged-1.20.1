/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Metal detector: craft it with up to 3 metal ingots to tune it to those ores. Using it scans an 8 block radius for
 * 4 seconds, outlining the ores through walls and lighting the matching LEDs. 25 uses per tuned metal, after which it
 * goes back to an untuned detector.
 */
public class OreDetectorItem extends Item {

	public static final int SCAN_TICKS = 100;

	public OreDetectorItem(Properties properties)
	{
		super(properties);
	}

	public static List<Metal> getMetals(ItemStack detector)
	{
		List<Metal> metals = new ArrayList<>();
		CompoundTag tag = detector.getTag();
		if (tag == null)
			return metals;
		for (int i = 1; i <= 3; i++)
		{
			Metal metal = ModMetals.get(tag.getString("metal_" + i));
			if (metal != null)
				metals.add(metal);
		}
		return metals;
	}

	public static ItemStack withMetals(ItemStack detector, List<Metal> metals)
	{
		ItemStack out = new ItemStack(detector.getItem());
		if (detector.hasTag())
			out.setTag(detector.getTag().copy());
		CompoundTag tag = out.getOrCreateTag();
		for (int i = 1; i <= 3; i++)
			tag.remove("metal_" + i);
		for (int i = 0; i < metals.size(); i++)
			tag.putString("metal_" + (i + 1), metals.get(i).getName());
		out.setDamageValue(0);
		if (metals.isEmpty())
			out.removeTagKey("Damage");
		return out;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		List<Metal> metals = getMetals(stack);
		if (metals.isEmpty())
			return InteractionResultHolder.fail(stack);
		if (player.getCooldowns().isOnCooldown(this))
			return InteractionResultHolder.pass(stack);
		level.playSound(player, player.blockPosition(), ModSounds.METAL_DETECTOR_PING.get(), SoundSource.PLAYERS, 1F, 1F);
		player.getCooldowns().addCooldown(this, SCAN_TICKS);
		if (!level.isClientSide && !player.getAbilities().instabuild)
		{
			int damage = stack.getDamageValue() + 1;
			if (damage >= getMaxDamage(stack))
				player.setItemInHand(hand, withMetals(stack, List.of()));
			else
				stack.setDamageValue(damage);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public boolean isDamageable(ItemStack stack)
	{
		return !getMetals(stack).isEmpty();
	}

	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return getMetals(stack).size() * 25;
	}

	@Override
	public boolean isBarVisible(ItemStack stack)
	{
		return !getMetals(stack).isEmpty();
	}

	@Override
	public int getBarWidth(ItemStack stack)
	{
		int max = getMaxDamage(stack);
		return max <= 0 ? 13 : Math.round(13F - stack.getDamageValue() * 13F / max);
	}

	/** Fades between the colours of the tuned metals */
	@Override
	public int getBarColor(ItemStack stack)
	{
		List<Metal> metals = getMetals(stack);
		if (metals.isEmpty())
			return 0xFFFFFF;
		double time = System.currentTimeMillis() / 1000D;
		int from = (int) time % metals.size();
		int to = (from + 1) % metals.size();
		float factor = (float) (time - Math.floor(time));
		int a = metals.get(from).getStats().color(), b = metals.get(to).getStats().color();
		int r = (int) Mth.lerp(factor, a >> 16 & 0xFF, b >> 16 & 0xFF);
		int g = (int) Mth.lerp(factor, a >> 8 & 0xFF, b >> 8 & 0xFF);
		int bl = (int) Mth.lerp(factor, a & 0xFF, b & 0xFF);
		return r << 16 | g << 8 | bl;
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
	{
		return slotChanged;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
	{
		List<Metal> metals = getMetals(stack);
		if (metals.isEmpty())
			tooltip.add(Component.translatable("tooltip.metallurgy.ore_detector_empty").withStyle(ChatFormatting.GRAY));
		for (int i = 0; i < metals.size(); i++)
			tooltip.add(Component.translatable("tooltip.metallurgy.ore_detector_metal", i + 1,
					Component.translatable("material.metallurgy." + metals.get(i).getName() + ".name")).withStyle(ChatFormatting.GRAY));
	}
}
