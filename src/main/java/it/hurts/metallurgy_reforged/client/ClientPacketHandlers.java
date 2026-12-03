/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.network.KrikSyncPacket;
import it.hurts.metallurgy_reforged.network.ServerSettingsPacket;
import it.hurts.metallurgy_reforged.network.SyncBundlePacket;
import it.hurts.metallurgy_reforged.network.TotemAnimationPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

public final class ClientPacketHandlers {

	private ClientPacketHandlers() {}

	public static void syncBundle(SyncBundlePacket packet)
	{
		var player = Minecraft.getInstance().player;
		if (player == null)
			return;
		EffectBundle bundle = PlayerEffectData.get(player).bundle(packet.key());
		if (bundle != null)
			bundle.load(packet.data());
	}

	public static void krikSync(KrikSyncPacket packet)
	{
		var player = Minecraft.getInstance().player;
		if (player != null)
			PlayerEffectData.get(player).krikHeight = packet.height();
	}

	public static void serverSettings(ServerSettingsPacket packet)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.hasSingleplayerServer())  // own world (or LAN host): the local config is already the server's
			return;
		EffectsConfig.setServerDisabled(packet.disabledEffects());
		if (packet.materialsFingerprint() != ModMetals.fingerprint() && mc.player != null)
			mc.player.displayClientMessage(Component.translatable("message.metallurgy.materials_mismatch")
					.withStyle(net.minecraft.ChatFormatting.YELLOW), false);
	}

	public static void totemAnimation(TotemAnimationPacket packet)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;
		Entity entity = mc.level.getEntity(packet.entityId());
		if (entity == null)
			return;
		mc.particleEngine.createTrackingEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);
		mc.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TOTEM_USE, entity.getSoundSource(), 1F, 1F, false);
		if (entity == mc.player)
			mc.gameRenderer.displayItemActivation(packet.stack());
	}
}
