/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.metallurgy_reforged.entity.VulcaniteTnt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Same as the vanilla primed TNT renderer, showing the V.T.N.T. block */
public class VulcaniteTntRenderer extends EntityRenderer<VulcaniteTnt> {

	private final BlockRenderDispatcher blockRenderer;

	public VulcaniteTntRenderer(EntityRendererProvider.Context context)
	{
		super(context);
		this.shadowRadius = 0.5F;
		this.blockRenderer = context.getBlockRenderDispatcher();
	}

	@Override
	public void render(VulcaniteTnt entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light)
	{
		pose.pushPose();
		pose.translate(0F, 0.5F, 0F);
		int fuse = entity.getFuse();
		if (fuse - partialTicks + 1F < 10F)
		{
			float f = 1F - (fuse - partialTicks + 1F) / 10F;
			f = Mth.clamp(f, 0F, 1F);
			f *= f;
			f *= f;
			float scale = 1F + f * 0.3F;
			pose.scale(scale, scale, scale);
		}
		pose.mulPose(Axis.YP.rotationDegrees(-90F));
		pose.translate(-0.5F, -0.5F, 0.5F);
		pose.mulPose(Axis.YP.rotationDegrees(90F));
		TntMinecartRenderer.renderWhiteSolidBlock(blockRenderer, entity.getRenderState(), pose, buffer, light, fuse / 5 % 2 == 0);
		pose.popPose();
		super.render(entity, yaw, partialTicks, pose, buffer, light);
	}

	@Override
	@SuppressWarnings("deprecation")
	public ResourceLocation getTextureLocation(VulcaniteTnt entity)
	{
		return TextureAtlas.LOCATION_BLOCKS;
	}
}
