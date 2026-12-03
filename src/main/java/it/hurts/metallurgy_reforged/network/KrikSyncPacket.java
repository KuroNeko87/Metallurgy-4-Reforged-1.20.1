/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: the saved Krik armor altitude level, sent on login, respawn and dimension change (audit CS-004) */
public record KrikSyncPacket(int height) {

	public void encode(FriendlyByteBuf buf)
	{
		buf.writeVarInt(height);
	}

	public static KrikSyncPacket decode(FriendlyByteBuf buf)
	{
		return new KrikSyncPacket(buf.readVarInt());
	}

	public void handle(Supplier<NetworkEvent.Context> context)
	{
		context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.krikSync(this)));
		context.get().setPacketHandled(true);
	}
}
