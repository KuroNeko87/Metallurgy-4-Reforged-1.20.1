/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.machine.CrusherMenu;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class CrusherScreen extends MachineScreen<CrusherMenu> {

	private static final ResourceLocation TEXTURE = MetallurgyReforged.id("textures/gui/crusher.png");

	public CrusherScreen(CrusherMenu menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title, TEXTURE, ModMetals.OURECLASE.getStats().color());
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY)
	{
		int x = leftPos, y = topPos;
		graphics.blit(TEXTURE, x, y, 0, 0, 175, 196);
		// same coordinates as the 1.12.2 GuiCrusher, +31 on y
		if (menu.isBurning())
		{
			int k = burnLeftScaled(16);
			graphics.blit(TEXTURE, x + 128, y + 31 + 46 - k, 176, 77 - k, 17, k + 1);
		}
		int l = progressScaled(33);
		if (l > 0)
		{
			graphics.blit(TEXTURE, x + 93, y + 31 + 66 - l, 176, 32 - l, 7, l);
			graphics.blit(TEXTURE, x + 60, y + 31 + 14, 177, 33, 21, 18);
		}
	}
}
