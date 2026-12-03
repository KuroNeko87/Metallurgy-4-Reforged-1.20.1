/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.entity.PierKnight;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Player-shaped knight with the PierKnight100 skin */
public class PierKnightRenderer extends HumanoidMobRenderer<PierKnight, PlayerModel<PierKnight>> {

	private static final ResourceLocation SKIN = MetallurgyReforged.id("textures/models/pierknight_skin.png");

	public PierKnightRenderer(EntityRendererProvider.Context context)
	{
		super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
	}

	@Override
	protected void scale(PierKnight knight, PoseStack pose, float partialTicks)
	{
		if (knight.getEntityData().get(PierKnight.WIDE))
			pose.scale(3F, 1F, 1F);
	}

	@Override
	protected float getFlipDegrees(PierKnight knight)
	{
		return 0F; // vanishes in smoke instead of falling over
	}

	@Override
	public ResourceLocation getTextureLocation(PierKnight knight)
	{
		return SKIN;
	}
}
