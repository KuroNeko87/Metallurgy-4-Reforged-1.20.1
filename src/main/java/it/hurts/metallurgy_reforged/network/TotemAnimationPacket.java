/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: totem-like "death protection" animation showing the adamantine armor piece that saved the entity */
public record TotemAnimationPacket(int entityId, ItemStack stack) {

	public void encode(FriendlyByteBuf buf)
	{
		buf.writeVarInt(entityId);
		buf.writeItem(stack);
	}

	public static TotemAnimationPacket decode(FriendlyByteBuf buf)
	{
		return new TotemAnimationPacket(buf.readVarInt(), buf.readItem());
	}

	public void handle(Supplier<NetworkEvent.Context> context)
	{
		context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.totemAnimation(this)));
		context.get().setPacketHandled(true);
	}
}
