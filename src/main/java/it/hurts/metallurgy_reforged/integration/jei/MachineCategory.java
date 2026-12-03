/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.jei;

import it.hurts.metallurgy_reforged.item.FuelItem;
import it.hurts.metallurgy_reforged.machine.FueledMachineBlockEntity;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Shared look of the machine categories: slots, a fuel flame and a progress arrow borrowed from the furnace GUI */
public abstract class MachineCategory<T> implements IRecipeCategory<T> {

	private static final ResourceLocation FURNACE = new ResourceLocation("minecraft", "textures/gui/container/furnace.png");

	protected final IGuiHelper gui;
	private final RecipeType<T> type;
	private final Component title;
	private final IDrawable background, icon, slot;
	private final IDrawableStatic emptyArrow, emptyFlame;
	private final IDrawableAnimated arrow, flame;
	private final int arrowX, arrowY;

	protected MachineCategory(IGuiHelper gui, RecipeType<T> type, String titleKey, ItemLike machine, int width, int height, int arrowX, int arrowY)
	{
		this.arrowX = arrowX;
		this.arrowY = arrowY;
		this.gui = gui;
		this.type = type;
		this.title = Component.translatable(titleKey);
		this.background = gui.createBlankDrawable(width, height);
		this.icon = gui.createDrawableItemStack(new ItemStack(machine));
		this.slot = gui.getSlotDrawable();
		this.emptyArrow = gui.createDrawable(FURNACE, 79, 35, 24, 17);
		this.emptyFlame = gui.createDrawable(FURNACE, 57, 37, 14, 14);
		this.arrow = gui.drawableBuilder(FURNACE, 176, 14, 24, 17).buildAnimated(100, IDrawableAnimated.StartDirection.LEFT, false);
		this.flame = gui.drawableBuilder(FURNACE, 176, 0, 14, 14).buildAnimated(300, IDrawableAnimated.StartDirection.TOP, true);
	}

	@Override
	public RecipeType<T> getRecipeType()
	{
		return type;
	}

	@Override
	public Component getTitle()
	{
		return title;
	}

	@Override
	@SuppressWarnings("removal")
	public IDrawable getBackground()
	{
		return background;
	}

	@Override
	public IDrawable getIcon()
	{
		return icon;
	}

	protected void slot(GuiGraphics graphics, int x, int y)
	{
		slot.draw(graphics, x - 1, y - 1);
	}

	protected void arrow(GuiGraphics graphics)
	{
		emptyArrow.draw(graphics, arrowX, arrowY);
		arrow.draw(graphics, arrowX, arrowY);
	}

	/** Hovering the progress arrow shows the processing time and the fuel speed boosts (read from the machine and fuel items) */
	@Override
	public void getTooltip(ITooltipBuilder tooltip, T recipe, IRecipeSlotsView slots, double mouseX, double mouseY)
	{
		if (mouseX < arrowX || mouseX >= arrowX + 24 || mouseY < arrowY || mouseY >= arrowY + 17)
			return;
		int ticks = FueledMachineBlockEntity.TOTAL_PROCESS_TIME;
		tooltip.add(Component.translatable("jei.metallurgy.process_time", ticks / 20F, ticks));
		for (var fuel : ModMachines.fuels())
			if (fuel.get() instanceof FuelItem item && item.getMachineSpeedBoost() > 1)
				tooltip.add(Component.translatable("jei.metallurgy.fuel_speed", fuel.get().getDescription(), item.getMachineSpeedBoost())
						.withStyle(ChatFormatting.GRAY));
	}

	protected void flame(GuiGraphics graphics, int x, int y)
	{
		emptyFlame.draw(graphics, x, y);
		flame.draw(graphics, x, y);
	}

	protected static void text(GuiGraphics graphics, Component text, int x, int y)
	{
		graphics.drawString(Minecraft.getInstance().font, text, x, y, 0xFF404040, false);
	}

	protected static void experience(GuiGraphics graphics, float xp, int x, int y)
	{
		if (xp > 0)
			graphics.drawString(Minecraft.getInstance().font, Component.translatable("gui.jei.category.smelting.experience", xp).withStyle(ChatFormatting.DARK_GRAY), x, y, 0xFF808080, false);
	}
}
