/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.network;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: the player pressed jump in mid air while wearing amordrine armor */
public record AmordrineJumpPacket() {

	public void encode(FriendlyByteBuf buf)
	{
	}

	public static AmordrineJumpPacket decode(FriendlyByteBuf buf)
	{
		return new AmordrineJumpPacket();
	}

	public void handle(Supplier<NetworkEvent.Context> context)
	{
		context.get().enqueueWork(() -> {
			ServerPlayer player = context.get().getSender();
			MetallurgyEffect effect = MetallurgyEffects.get(ModMetals.AMORDRINE, EffectCategory.ARMOR);
			if (player == null || effect == null || player.onGround())
				return;
			// the server decides the number of jumps (1.12.2 trusted the client)
			int maxJumps = effect.getLevel(player);
			PlayerEffectData data = PlayerEffectData.get(player);
			if (data.amordrineJumps < maxJumps)
			{
				data.amordrineJumps++;
				player.jumpFromGround();
				player.setDeltaMovement(player.getDeltaMovement().add(0, 0.15, 0));
				player.hurtMarked = true;
				player.fallDistance = 0;
			}
		});
		context.get().setPacketHandled(true);
	}
}
