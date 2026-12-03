/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.gadget.EtheriumGogglesItem;
import it.hurts.metallurgy_reforged.gadget.KnucklesItem;
import it.hurts.metallurgy_reforged.gadget.OreDetectorItem;
import it.hurts.metallurgy_reforged.gadget.OreScanner;
import it.hurts.metallurgy_reforged.gadget.shield.BucklerItem;
import it.hurts.metallurgy_reforged.gadget.shield.LemuriteShieldItem;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.registry.ModSounds;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client side of the gadgets: buckler controls, lemurite invisibility, metal detector, goggles, brass knuckles */
@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, value = Dist.CLIENT)
public final class GadgetClientEvents {

	private static final int SCAN_RADIUS = 8;
	private static final TagKey<Block> REDSTONE_COMPONENTS = TagKey.create(Registries.BLOCK, MetallurgyReforged.id("redstone_components"));

	/** metal detector: lit LEDs (one per tuned metal) and the ores to outline */
	private static final boolean[] LIT_LEDS = new boolean[3];
	private static final List<Outline> DETECTED = new ArrayList<>();
	/** etherium goggles: redstone components to draw through walls, farthest first */
	private static final List<BlockPos> REDSTONE = new ArrayList<>();
	private static int sprintToggleTimer;
	private static ModelPart knuckleRight, knuckleLeft;
	private static final ResourceLocation KNUCKLES_TEXTURE = MetallurgyReforged.id("textures/item/gadgets/brass_knuckles.png");

	private record Outline(BlockPos pos, int color) {}

	private GadgetClientEvents() {}

	public static boolean isLedLit(int index)
	{
		return index >= 0 && index < LIT_LEDS.length && LIT_LEDS[index];
	}

	// ---------------------------------------------------------------- ticking

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.START)
			return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null)
		{
			DETECTED.clear();
			REDSTONE.clear();
			Arrays.fill(LIT_LEDS, false);
			return;
		}
		if (sprintToggleTimer > 0)
			sprintToggleTimer--;
		bucklerAttack(mc, player);
		long time = mc.level.getGameTime();
		if (time % 5 == 0)
			scanOres(mc.level, player);
		if (time % 10 == 0)
			scanRedstone(mc.level, player);
		if (time % 10 == 5)
			for (int i = 0; i < LIT_LEDS.length; i++)
				if (LIT_LEDS[i])
					player.playSound(ModSounds.METAL_DETECTOR_BEEPS.get(i).get(), 1F, 1F);
	}

	/** Attacking is normally impossible while an item is in use: bucklers allow it */
	private static void bucklerAttack(Minecraft mc, LocalPlayer player)
	{
		if (!(player.isUsingItem() && player.getUseItem().getItem() instanceof BucklerItem) || mc.gameMode == null)
			return;
		while (mc.options.keyAttack.consumeClick())
		{
			HitResult hit = mc.hitResult;
			if (hit instanceof EntityHitResult entityHit)
				mc.gameMode.attack(player, entityHit.getEntity());
			else
			{
				player.resetAttackStrengthTicker();
				ForgeHooks.onEmptyLeftClick(player);
			}
			player.swing(InteractionHand.MAIN_HAND);
		}
	}

	private static void scanOres(Level level, LocalPlayer player)
	{
		DETECTED.clear();
		Arrays.fill(LIT_LEDS, false);
		ItemStack detector = ItemStack.EMPTY;
		for (InteractionHand hand : InteractionHand.values())
			if (player.getItemInHand(hand).getItem() instanceof OreDetectorItem)
				detector = player.getItemInHand(hand);
		if (detector.isEmpty() || player.getCooldowns().getCooldownPercent(detector.getItem(), 0F) <= 0.2F)
			return;
		List<Metal> metals = OreDetectorItem.getMetals(detector);
		Map<Block, Integer> wanted = new HashMap<>();
		for (int i = 0; i < metals.size(); i++)
			for (Block ore : OreScanner.oresOf(metals.get(i)))
				wanted.putIfAbsent(ore, i);
		if (wanted.isEmpty())
			return;
		BlockPos centre = player.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-SCAN_RADIUS, -SCAN_RADIUS, -SCAN_RADIUS), centre.offset(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS)))
		{
			Integer index = wanted.get(level.getBlockState(pos).getBlock());
			if (index == null)
				continue;
			LIT_LEDS[index] = true;
			DETECTED.add(new Outline(pos.immutable(), metals.get(index).getStats().color()));
		}
	}

	private static void scanRedstone(Level level, LocalPlayer player)
	{
		REDSTONE.clear();
		if (!(player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof EtheriumGogglesItem))
			return;
		BlockPos centre = BlockPos.containing(player.getEyePosition());
		for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-SCAN_RADIUS, -SCAN_RADIUS, -SCAN_RADIUS), centre.offset(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS)))
			if (isRedstoneComponent(level.getBlockState(pos)))
				REDSTONE.add(pos.immutable());
		REDSTONE.sort(Comparator.comparingDouble((BlockPos p) -> p.distSqr(centre)).reversed());
	}

	private static boolean isRedstoneComponent(BlockState state)
	{
		if (state.isAir() || state.getRenderShape() != RenderShape.MODEL)
			return false;
		return state.is(REDSTONE_COMPONENTS) || state.isSignalSource() || state.hasProperty(BlockStateProperties.POWERED)
				|| state.hasProperty(BlockStateProperties.POWER) || state.hasProperty(BlockStateProperties.TRIGGERED)
				|| state.hasProperty(BlockStateProperties.EXTENDED);
	}

	// ---------------------------------------------------------------- bucklers & lemurite

	@SubscribeEvent
	public static void onMovementInput(MovementInputUpdateEvent event)
	{
		if (!(event.getEntity().isUsingItem() && event.getEntity().getUseItem().getItem() instanceof BucklerItem))
			return;
		// vanilla slows the player to 20% while an item is in use: undo that for bucklers
		var input = event.getInput();
		input.forwardImpulse *= 5F;
		input.leftImpulse *= 5F;
		if (input.forwardImpulse > 0.8F)
		{
			if (sprintToggleTimer != 0 || Minecraft.getInstance().options.keySprint.isDown())
				event.getEntity().setSprinting(true);
			else
				sprintToggleTimer = 7;
		}
	}

	@SubscribeEvent
	public static void onRenderPlayer(RenderPlayerEvent.Pre event)
	{
		if (event.getEntity().isUsingItem() && event.getEntity().getUseItem().getItem() instanceof LemuriteShieldItem)
			event.setCanceled(true);
	}

	// ---------------------------------------------------------------- world overlays

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event)
	{
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || DETECTED.isEmpty() && REDSTONE.isEmpty())
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;
		Vec3 cam = event.getCamera().getPosition();
		PoseStack pose = event.getPoseStack();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

		if (!REDSTONE.isEmpty())
		{
			VertexConsumer blocks = buffers.getBuffer(XRayRenderTypes.BLOCKS);
			MultiBufferSource onlyXray = type -> blocks;
			for (BlockPos pos : REDSTONE)
			{
				BlockState state = mc.level.getBlockState(pos);
				if (!isRedstoneComponent(state))
					continue;
				pose.pushPose();
				pose.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
				mc.getBlockRenderer().renderSingleBlock(state, pose, onlyXray, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, XRayRenderTypes.BLOCKS);
				pose.popPose();
			}
			buffers.endBatch(XRayRenderTypes.BLOCKS);
		}

		if (!DETECTED.isEmpty())
		{
			VertexConsumer lines = buffers.getBuffer(XRayRenderTypes.LINES);
			for (Outline outline : DETECTED)
			{
				BlockPos pos = outline.pos();
				float r = (outline.color() >> 16 & 0xFF) / 255F, g = (outline.color() >> 8 & 0xFF) / 255F, b = (outline.color() & 0xFF) / 255F;
				double x = pos.getX() - cam.x, y = pos.getY() - cam.y, z = pos.getZ() - cam.z;
				LevelRenderer.renderLineBox(pose, lines, x, y, z, x + 1, y + 1, z + 1, r, g, b, 1F);
			}
			buffers.endBatch(XRayRenderTypes.LINES);
		}
	}

	// ---------------------------------------------------------------- brass knuckles (first person: bare arm + knuckles)

	@SubscribeEvent
	public static void onRenderHand(RenderHandEvent event)
	{
		if (!(event.getItemStack().getItem() instanceof KnucklesItem))
			return;
		Minecraft mc = Minecraft.getInstance();
		AbstractClientPlayer player = mc.player;
		if (player == null || player.isInvisible())
			return;
		event.setCanceled(true);
		HumanoidArm arm = event.getHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		PoseStack pose = event.getPoseStack();
		pose.pushPose();
		renderArm(pose, event.getMultiBufferSource(), event.getPackedLight(), event.getEquipProgress(), event.getSwingProgress(), arm, player);
		pose.popPose();
	}

	/** Same transforms as the vanilla empty-hand rendering (ItemInHandRenderer#renderPlayerArm) */
	private static void renderArm(PoseStack pose, MultiBufferSource buffers, int light, float equip, float swing, HumanoidArm side, AbstractClientPlayer player)
	{
		boolean right = side != HumanoidArm.LEFT;
		float f = right ? 1F : -1F;
		float sqrtSwing = Mth.sqrt(swing);
		float x = -0.3F * Mth.sin(sqrtSwing * (float) Math.PI);
		float y = 0.4F * Mth.sin(sqrtSwing * ((float) Math.PI * 2F));
		float z = -0.4F * Mth.sin(swing * (float) Math.PI);
		pose.translate(f * (x + 0.64000005F), y - 0.6F + equip * -0.6F, z - 0.71999997F);
		pose.mulPose(Axis.YP.rotationDegrees(f * 45F));
		float s1 = Mth.sin(swing * swing * (float) Math.PI);
		float s2 = Mth.sin(sqrtSwing * (float) Math.PI);
		pose.mulPose(Axis.YP.rotationDegrees(f * s2 * 70F));
		pose.mulPose(Axis.ZP.rotationDegrees(f * s1 * -20F));
		pose.translate(f * -1F, 3.6F, 3.5F);
		pose.mulPose(Axis.ZP.rotationDegrees(f * 120F));
		pose.mulPose(Axis.XP.rotationDegrees(200F));
		pose.mulPose(Axis.YP.rotationDegrees(f * -135F));
		pose.translate(f * 5.6F, 0F, 0F);

		PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
		if (right)
			renderer.renderRightHand(pose, buffers, light, player);
		else
			renderer.renderLeftHand(pose, buffers, light, player);

		ensureKnuckleModels();
		ModelPart armPart = right ? renderer.getModel().rightArm : renderer.getModel().leftArm;
		pose.pushPose();
		armPart.translateAndRotate(pose);
		(right ? knuckleRight : knuckleLeft).render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(KNUCKLES_TEXTURE)), light, OverlayTexture.NO_OVERLAY);
		pose.popPose();
	}

	private static void ensureKnuckleModels()
	{
		if (knuckleRight != null)
			return;
		knuckleRight = knuckle(-3.25F);
		knuckleLeft = knuckle(-1.25F);
	}

	private static ModelPart knuckle(float minX)
	{
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("knuckle", CubeListBuilder.create().texOffs(0, 0).addBox(minX, 8.25F, -2.6F, 4.5F, 2F, 1F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 16, 16).bakeRoot();
	}
}
