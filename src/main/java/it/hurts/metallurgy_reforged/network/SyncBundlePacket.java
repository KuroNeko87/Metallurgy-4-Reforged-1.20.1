/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.client.ClientPacketHandlers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: state of one progressive effect bundle */
public record SyncBundlePacket(String key, CompoundTag data) {

	public void encode(FriendlyByteBuf buf)
	{
		buf.writeUtf(key);
		buf.writeNbt(data);
	}

	public static SyncBundlePacket decode(FriendlyByteBuf buf)
	{
		return new SyncBundlePacket(buf.readUtf(), buf.readNbt());
	}

	public void handle(Supplier<NetworkEvent.Context> context)
	{
		context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.syncBundle(this)));
		context.get().setPacketHandled(true);
	}
}
