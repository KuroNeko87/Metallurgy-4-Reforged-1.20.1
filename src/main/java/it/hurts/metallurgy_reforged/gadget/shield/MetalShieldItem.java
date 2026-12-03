/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget.shield;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Base of the Metallurgy shields and bucklers (port of ItemShieldBase) */
public abstract class MetalShieldItem extends ShieldItem {

	private final int useDuration;
	private final int enchantability;

	protected MetalShieldItem(Properties properties, int useDuration, int enchantability)
	{
		super(properties);
		this.useDuration = useDuration;
		this.enchantability = enchantability;
	}

	@Override
	public int getUseDuration(ItemStack stack)
	{
		return useDuration;
	}

	@Override
	public int getEnchantmentValue()
	{
		return enchantability;
	}

	@Override
	public String getDescriptionId(ItemStack stack)
	{
		return getDescriptionId();
	}

	/** Called on the server when this shield blocks an attack */
	public void onDamageBlocked(LivingEntity user, DamageSource source, float amount) {}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
	{
		String key = "tooltip." + getDescriptionId().substring("item.".length());
		for (String line : Component.translatable(key).getString().split("\n"))
			tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
	}
}
