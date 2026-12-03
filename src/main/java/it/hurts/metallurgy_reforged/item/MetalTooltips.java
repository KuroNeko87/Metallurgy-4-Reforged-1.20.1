/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item;

import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ToolStats;
import java.util.List;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Tooltips of metal tools and armor (port of ItemUtils#buildStatsTooltip / #buildEffectTooltip):
 * SHIFT shows the stats, CTRL shows the effect descriptions. Only called on the client.
 */
public final class MetalTooltips {

	private static final ChatFormatting[] SCALE = {ChatFormatting.DARK_RED, ChatFormatting.RED, ChatFormatting.GOLD,
			ChatFormatting.YELLOW, ChatFormatting.DARK_GREEN, ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE};

	/**
	 * Modifier keys, set by client setup (Screen::hasShiftDown...). On a dedicated server, where nothing should build
	 * tooltips but some mods still do, they stay false and this class never touches client classes (audit CS-003).
	 */
	public static BooleanSupplier SHIFT_DOWN = () -> false;
	public static BooleanSupplier CONTROL_DOWN = () -> false;

	private MetalTooltips() {}

	public static void append(ItemStack stack, Metal metal, @Nullable ToolType toolType, List<Component> tooltip)
	{
		appendStats(stack, metal, toolType, tooltip);
		appendEffects(stack, metal, toolType, tooltip);
	}

	private static void appendStats(ItemStack stack, Metal metal, @Nullable ToolType toolType, List<Component> tooltip)
	{
		if (MetallurgyConfig.get(MetallurgyConfig.HIDE_STATS_TOOLTIP))
			return;
		if (!SHIFT_DOWN.getAsBoolean())
		{
			tooltip.add(Component.translatable("tooltip.metallurgy.press_shift").withStyle(ChatFormatting.GRAY));
			return;
		}
		ToolStats stats = metal.getStats().tool();
		if (toolType == ToolType.PICKAXE && stats != null)
		{
			int harvest = Mth.clamp(stats.harvestLevel(), 1, 7);
			tooltip.add(Component.translatable("tooltip.metallurgy.stats.harvest_level",
					Component.literal("⭑".repeat(harvest)).withStyle(SCALE[harvest - 1])).withStyle(ChatFormatting.GRAY));
		}
		if (stack.isDamageableItem())
		{
			int max = stack.getMaxDamage();
			int left = max - stack.getDamageValue();
			float ratio = left / (float) max;
			ChatFormatting color = ratio < 0.33F ? ChatFormatting.RED : ratio < 0.66F ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
			tooltip.add(Component.translatable("tooltip.metallurgy.stats.durability",
					Component.literal(left + "/" + max).withStyle(color)).withStyle(ChatFormatting.GRAY));
		}
		if (stats != null && (toolType == ToolType.PICKAXE || toolType == ToolType.AXE || toolType == ToolType.SHOVEL))
		{
			int index = Mth.ceil(Mth.clamp(stats.efficiency() - 6, 0, 6));
			tooltip.add(Component.translatable("tooltip.metallurgy.stats.efficiency",
					Component.literal(String.valueOf(stats.efficiency())).withStyle(SCALE[index])).withStyle(ChatFormatting.GRAY));
		}
	}

	public static void appendEffects(ItemStack stack, Metal metal, @Nullable ToolType toolType, List<Component> tooltip)
	{
		Metal paragon = Paragon.get(stack);
		if (paragon != null)
			tooltip.add(Component.translatable("tooltip.metallurgy.paragon", Component.translatable("material.metallurgy." + paragon.getName() + ".name")
					.withStyle(style -> style.withColor(paragon.getStats().color()))).withStyle(ChatFormatting.GRAY));
		List<MetallurgyEffect> effects = MetallurgyEffects.forStack(stack, metal, toolType).stream().filter(MetallurgyEffect::isEnabled).toList();
		if (effects.isEmpty())
			return;
		boolean expanded = CONTROL_DOWN.getAsBoolean();
		for (MetallurgyEffect effect : effects)
		{
			tooltip.add(effect.getDisplayName());
			if (expanded)
				for (String line : effect.getDescription().getString().split("\n"))
					tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
		}
		if (!expanded)
			tooltip.add(Component.translatable("tooltip.metallurgy.press_ctrl").withStyle(ChatFormatting.GRAY));
	}
}
