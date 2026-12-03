/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.machine.AlloyerMenu;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class AlloyerScreen extends MachineScreen<AlloyerMenu> {

	private static final ResourceLocation TEXTURE = MetallurgyReforged.id("textures/gui/alloyer.png");

	public AlloyerScreen(AlloyerMenu menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title, TEXTURE, ModMetals.OSMIUM.getStats().color());
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY)
	{
		int x = leftPos, y = topPos;
		graphics.blit(TEXTURE, x, y, 0, 0, 175, 196);
		// same coordinates as the 1.12.2 GuiAlloyer, +31 on y
		if (menu.isBurning())
		{
			int k = burnLeftScaled(17);
			graphics.blit(TEXTURE, x + 110, y + 31 + 30 + 16 - k, 176, 77 - k, 17, k + 2);
		}
		int l = progressScaled(33);
		if (l > 0)
		{
			graphics.blit(TEXTURE, x + 40, y + 31 + 66 - l, 176, 32 - l, 7, l);
			int m = progressScaled(70);
			graphics.blit(TEXTURE, x + 52, y + 31 + 1, 176, 81, 10, 1 + m);
		}
	}
}
