/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.client.ClientPacketHandlers;
import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Server -> client at login (audit CS-005): the effects the server turned off, so tooltips and client-side
 * prediction match the server, and a fingerprint of the server's metal stats, so a player whose
 * config/metallurgy/materials.json differs is told why the numbers they see are wrong.
 */
public record ServerSettingsPacket(Set<String> disabledEffects, int materialsFingerprint) {

	public static ServerSettingsPacket create()
	{
		return new ServerSettingsPacket(EffectsConfig.disabledKeys(), ModMetals.fingerprint());
	}

	public void encode(FriendlyByteBuf buf)
	{
		buf.writeCollection(disabledEffects, FriendlyByteBuf::writeUtf);
		buf.writeInt(materialsFingerprint);
	}

	public static ServerSettingsPacket decode(FriendlyByteBuf buf)
	{
		return new ServerSettingsPacket(buf.readCollection(HashSet::new, FriendlyByteBuf::readUtf), buf.readInt());
	}

	public void handle(Supplier<NetworkEvent.Context> context)
	{
		context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.serverSettings(this)));
		context.get().setPacketHandled(true);
	}
}
