/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.metallurgy_reforged.machine.SublimationChamberBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Shows the metal blocks inside the chamber (port of the 1.12.2 SublimationChamberTESR) */
public class SublimationChamberRenderer implements BlockEntityRenderer<SublimationChamberBlockEntity> {

	public SublimationChamberRenderer(BlockEntityRendererProvider.Context context)
	{
	}

	@Override
	public void render(SublimationChamberBlockEntity chamber, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay)
	{
		ItemStack metal = chamber.getMetal();
		if (metal.isEmpty())
			return;
		pose.pushPose();
		pose.translate(0.5, 0.25, 0.5);
		pose.scale(1.7F, 1.7F, 1.7F);
		Minecraft.getInstance().getItemRenderer().renderStatic(metal, ItemDisplayContext.GROUND, light, overlay, pose, buffers,
				chamber.getLevel(), (int) chamber.getBlockPos().asLong());
		pose.popPose();
	}
}
