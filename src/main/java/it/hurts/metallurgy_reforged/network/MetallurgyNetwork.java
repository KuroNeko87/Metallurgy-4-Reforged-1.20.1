/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class MetallurgyNetwork {

	private static final String VERSION = "2";  // 2: KrikSyncPacket, ServerSettingsPacket
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(MetallurgyReforged.id("main"),
			() -> VERSION, VERSION::equals, VERSION::equals);

	private MetallurgyNetwork() {}

	public static void register()
	{
		int id = 0;
		CHANNEL.registerMessage(id++, SyncBundlePacket.class, SyncBundlePacket::encode, SyncBundlePacket::decode,
				SyncBundlePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(id++, TotemAnimationPacket.class, TotemAnimationPacket::encode, TotemAnimationPacket::decode,
				TotemAnimationPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(id++, AmordrineJumpPacket.class, AmordrineJumpPacket::encode, AmordrineJumpPacket::decode,
				AmordrineJumpPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
		CHANNEL.registerMessage(id++, KrikLevelPacket.class, KrikLevelPacket::encode, KrikLevelPacket::decode,
				KrikLevelPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
		CHANNEL.registerMessage(id++, KrikSyncPacket.class, KrikSyncPacket::encode, KrikSyncPacket::decode,
				KrikSyncPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(id++, ServerSettingsPacket.class, ServerSettingsPacket::encode, ServerSettingsPacket::decode,
				ServerSettingsPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	public static void toPlayer(ServerPlayer player, Object packet)
	{
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
	}

	public static void toTrackingAndSelf(Entity entity, Object packet)
	{
		CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
	}

	public static void toServer(Object packet)
	{
		CHANNEL.sendToServer(packet);
	}
}
