/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.machine.FueledMachineBlockEntity;
import it.hurts.metallurgy_reforged.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Shared screen code: the 1.12.2 machine GUIs are 176x196 and draw only the title (no "Inventory" label).
 */
public abstract class MachineScreen<T extends MachineMenu> extends AbstractContainerScreen<T> {

	protected final ResourceLocation texture;
	private final int titleColor;

	protected MachineScreen(T menu, Inventory inventory, Component title, ResourceLocation texture, int titleColor)
	{
		super(menu, inventory, title);
		this.texture = texture;
		this.titleColor = titleColor;
		this.imageWidth = 176;
		this.imageHeight = 196;
	}

	@Override
	protected void init()
	{
		super.init();
		this.titleLabelX = 10;
		this.titleLabelY = 9;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
	{
		renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY)
	{
		graphics.drawString(font, title, titleLabelX, titleLabelY, titleColor, false);
	}

	protected int burnLeftScaled(int pixels)
	{
		int total = menu.getTotalBurnTime();
		return total == 0 ? 0 : menu.getBurnTime() * pixels / total;
	}

	protected int progressScaled(int pixels)
	{
		return menu.getProgress() * pixels / FueledMachineBlockEntity.TOTAL_PROCESS_TIME;
	}
}
