/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import com.mojang.blaze3d.platform.InputConstants;
import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.armor.EtheriumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.KrikArmorEffect;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.network.AmordrineJumpPacket;
import it.hurts.metallurgy_reforged.network.KrikLevelPacket;
import it.hurts.metallurgy_reforged.network.MetallurgyNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Client side of the effects: Amordrine double jump, Krik altitude keys, Etherium fog */
@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, value = Dist.CLIENT)
public final class EffectClientEvents {

	public static final KeyMapping KRIK_UP = new KeyMapping("key.metallurgy.krik_up", KeyConflictContext.IN_GAME,
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UP, "key.categories.metallurgy");
	public static final KeyMapping KRIK_DOWN = new KeyMapping("key.metallurgy.krik_down", KeyConflictContext.IN_GAME,
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DOWN, "key.categories.metallurgy");

	private static boolean wasJumping;
	/** Ticks spent in the air: the press that starts a normal jump must not count as a mid-air jump */
	private static int airTicks;

	private static final ResourceLocation KRIK_OVERLAY = MetallurgyReforged.id("textures/gui/krik_overlay.png");

	/** Krik altitude bar in the bottom-right corner (port of KrikArmorHUD): current level and the limit */
	private static final IGuiOverlay KRIK_HUD = (gui, graphics, partialTick, width, height) -> {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || Minecraft.getInstance().options.hideGui || !KrikArmorEffect.isActive(player))
			return;
		int level = PlayerEffectData.get(player).krikHeight;
		int max = KrikArmorEffect.maxLevel(player);
		graphics.blit(KRIK_OVERLAY, width - 15, height - 60, 0, 0, 8, 58);
		if (level > 0)
			graphics.blit(KRIK_OVERLAY, width - 13, height - 4 - level * 2, 10, 0, 4, level * 2);
		graphics.blit(KRIK_OVERLAY, width - 13, height - 6 - max * 2, 22, 0, 4, 2);
	};

	private EffectClientEvents() {}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event)
	{
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		// START: runs before the player moves, so onGround is still true on the tick a normal jump starts
		if (event.phase != TickEvent.Phase.START || player == null || mc.screen != null)
			return;

		// Amordrine: jump pressed again in mid air
		airTicks = player.onGround() ? 0 : airTicks + 1;
		boolean jumping = mc.options.keyJump.isDown();
		if (jumping && !wasJumping && airTicks > 1 && !player.getAbilities().flying && !player.isInWater())
		{
			MetallurgyEffect amordrine = MetallurgyEffects.get(ModMetals.AMORDRINE, EffectCategory.ARMOR);
			if (amordrine != null && amordrine.getLevel(player) > PlayerEffectData.get(player).amordrineJumps)
			{
				PlayerEffectData.get(player).amordrineJumps++;
				MetallurgyNetwork.toServer(new AmordrineJumpPacket());
			}
		}
		if (player.onGround())
			PlayerEffectData.get(player).amordrineJumps = 0;
		wasJumping = jumping;

		// Krik: altitude keys
		while (KRIK_UP.consumeClick())
			changeKrik(player, true);
		while (KRIK_DOWN.consumeClick())
			changeKrik(player, false);
	}

	private static void changeKrik(LocalPlayer player, boolean up)
	{
		if (!KrikArmorEffect.isActive(player))
			return;
		PlayerEffectData data = PlayerEffectData.get(player);
		if (up && data.krikHeight < KrikArmorEffect.maxLevel(player))
			data.krikHeight++;
		else if (!up && data.krikHeight > 0)
			data.krikHeight--;
		else
			return;
		MetallurgyNetwork.toServer(new KrikLevelPacket(up));
	}

	/** Etherium: thick fog while phasing through blocks */
	@SubscribeEvent
	public static void onFog(ViewportEvent.RenderFog event)
	{
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null && MetallurgyEffects.get(ModMetals.ETHERIUM, EffectCategory.ARMOR) instanceof EtheriumArmorEffect etherium && etherium.isPhasing(player))
		{
			event.setNearPlaneDistance(0F);
			event.setFarPlaneDistance(4F);
			event.setCanceled(true);
		}
	}

	/** Forget the effect roster of the server we just left (audit CS-005) */
	@SubscribeEvent
	public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event)
	{
		EffectsConfig.setServerDisabled(null);
	}

	@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static final class KeyRegistration {

		@SubscribeEvent
		public static void registerKeys(RegisterKeyMappingsEvent event)
		{
			event.register(KRIK_UP);
			event.register(KRIK_DOWN);
		}

		@SubscribeEvent
		public static void registerOverlays(RegisterGuiOverlaysEvent event)
		{
			event.registerAboveAll("krik_altitude", KRIK_HUD);
		}
	}
}
