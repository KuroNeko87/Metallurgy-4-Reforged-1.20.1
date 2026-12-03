/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.fluid;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Liquid tar (port of the 1.12.2 molten_tar fluid): thick, slow, forms lakes and cools into tar ore */
public final class ModFluids {

	public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MetallurgyReforged.MODID);
	public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, MetallurgyReforged.MODID);

	public static final RegistryObject<FluidType> TAR_TYPE = FLUID_TYPES.register("tar", () -> new TarFluidType(FluidType.Properties.create()
			.descriptionId("block.metallurgy.tar")
			.density(3000)
			.viscosity(6000)
			.temperature(400)
			.motionScale(0.002)
			.canSwim(false)
			.canDrown(true)
			.fallDistanceModifier(0F)
			.sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
			.sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)));

	public static final RegistryObject<FlowingFluid> TAR = FLUIDS.register("tar", () -> new ForgeFlowingFluid.Source(properties()));
	public static final RegistryObject<FlowingFluid> TAR_FLOWING = FLUIDS.register("flowing_tar", () -> new ForgeFlowingFluid.Flowing(properties()));

	public static final RegistryObject<Item> TAR_BUCKET = ModItems.ITEMS.register("tar_bucket",
			() -> new BucketItem(TAR, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

	private ModFluids() {}

	public static void init() {}

	private static class TarFluidType extends FluidType {

		private static final ResourceLocation STILL = new ResourceLocation(MetallurgyReforged.MODID, "block/molten_metal_still");
		private static final ResourceLocation FLOWING = new ResourceLocation(MetallurgyReforged.MODID, "block/molten_metal_flow");
		private static final ResourceLocation OVERLAY = new ResourceLocation(MetallurgyReforged.MODID, "textures/effects/fluid_tar.png");

		TarFluidType(Properties properties)
		{
			super(properties);
		}

		@Override
		public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
		{
			consumer.accept(new IClientFluidTypeExtensions() {
				@Override
				public ResourceLocation getStillTexture()
				{
					return STILL;
				}

				@Override
				public ResourceLocation getFlowingTexture()
				{
					return FLOWING;
				}

				@Override
				public ResourceLocation getRenderOverlayTexture(Minecraft minecraft)
				{
					return OVERLAY;
				}

				@Override
				public int getTintColor()
				{
					return 0xFF111419;
				}

				@Override
				public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor)
				{
					return new Vector3f(0.07F, 0.08F, 0.1F);
				}

				@Override
				public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, float nearDistance, float farDistance, FogShape shape)
				{
					RenderSystem.setShaderFogStart(0F);
					RenderSystem.setShaderFogEnd(2F);
				}
			});
		}
	}

	private static ForgeFlowingFluid.Properties properties()
	{
		return new ForgeFlowingFluid.Properties(TAR_TYPE, TAR, TAR_FLOWING)
				.block(MiscBlocks.TAR)
				.bucket(TAR_BUCKET)
				.slopeFindDistance(2)
				.levelDecreasePerBlock(2)
				.tickRate(30)
				.explosionResistance(100F);
	}
}
