/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.effect.armor.KrikArmorEffect;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: change the Krik hover altitude level */
public record KrikLevelPacket(boolean up) {

	public void encode(FriendlyByteBuf buf)
	{
		buf.writeBoolean(up);
	}

	public static KrikLevelPacket decode(FriendlyByteBuf buf)
	{
		return new KrikLevelPacket(buf.readBoolean());
	}

	public void handle(Supplier<NetworkEvent.Context> context)
	{
		context.get().enqueueWork(() -> {
			ServerPlayer player = context.get().getSender();
			if (player == null || !KrikArmorEffect.isActive(player))
				return;
			PlayerEffectData data = PlayerEffectData.get(player);
			if (up && data.krikHeight < KrikArmorEffect.maxLevel(player))
				data.krikHeight++;
			else if (!up && data.krikHeight > 0)
				data.krikHeight--;
		});
		context.get().setPacketHandled(true);
	}
}
