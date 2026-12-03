/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import net.minecraft.world.level.block.entity.BlockEntityTicker;

import javax.annotation.Nullable;

/**
 * Client-side machine tickers (sounds, particles), set by client setup. Common block code only reads these fields,
 * so it never references the client package; on a dedicated server they stay null (audit CS-002).
 */
public final class MachineTickers {

	@Nullable
	public static BlockEntityTicker<FueledMachineBlockEntity> clientMachine;
	@Nullable
	public static BlockEntityTicker<SublimationChamberBlockEntity> clientChamber;

	private MachineTickers() {}
}
