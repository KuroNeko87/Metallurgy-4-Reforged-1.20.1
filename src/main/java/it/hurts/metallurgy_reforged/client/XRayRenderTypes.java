/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

import java.util.OptionalDouble;

/** Render types drawn on top of the world (no depth test): metal detector outlines and goggles redstone view */
public final class XRayRenderTypes extends RenderType {

	public static final RenderType LINES = create("metallurgy_xray_lines", DefaultVertexFormat.POSITION_COLOR_NORMAL,
			VertexFormat.Mode.LINES, 256, false, false, CompositeState.builder()
					.setShaderState(RENDERTYPE_LINES_SHADER)
					.setLineState(new LineStateShard(OptionalDouble.of(2.0)))
					.setLayeringState(VIEW_OFFSET_Z_LAYERING)
					.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
					.setOutputState(ITEM_ENTITY_TARGET)
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(NO_DEPTH_TEST)
					.createCompositeState(false));

	public static final RenderType BLOCKS = create("metallurgy_xray_blocks", DefaultVertexFormat.BLOCK,
			VertexFormat.Mode.QUADS, 262144, false, true, CompositeState.builder()
					.setShaderState(RENDERTYPE_TRANSLUCENT_SHADER)
					.setTextureState(BLOCK_SHEET_MIPPED)
					.setLightmapState(LIGHTMAP)
					.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
					.setWriteMaskState(COLOR_WRITE)
					.setDepthTestState(NO_DEPTH_TEST)
					.createCompositeState(false));

	private XRayRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear)
	{
		super(name, format, mode, size, crumbling, sort, setup, clear);
	}
}
