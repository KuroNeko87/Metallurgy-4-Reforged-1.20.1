/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.machine.AlloyerBlockEntity;
import it.hurts.metallurgy_reforged.machine.FueledMachineBlockEntity;
import it.hurts.metallurgy_reforged.machine.MachineBlock;
import it.hurts.metallurgy_reforged.machine.SublimationChamberBlockEntity;
import it.hurts.metallurgy_reforged.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Client-side machine tickers: start the looping ambience a little after the machine starts working,
 * like the 1.12.2 timing (alloyer 4.5 s, crusher 6 s, chamber 1.5 s).
 */
public final class MachineClient {

	private MachineClient() {}

	public static void tickMachine(Level level, BlockPos pos, BlockState state, FueledMachineBlockEntity be)
	{
		boolean alloyer = be instanceof AlloyerBlockEntity;
		be.ambienceSound = tick(pos, state, be.ambienceSound, be.clientLitTicks,
				alloyer ? ModSounds.ALLOYER_AMBIENCE.get() : ModSounds.CRUSHER_AMBIENCE.get(), alloyer ? 90 : 120);
		be.clientLitTicks = state.getValue(MachineBlock.LIT) ? be.clientLitTicks + 1 : 0;
	}

	public static void tickChamber(Level level, BlockPos pos, BlockState state, SublimationChamberBlockEntity be)
	{
		be.ambienceSound = tick(pos, state, be.ambienceSound, be.clientLitTicks, ModSounds.SUBLIMATION_CHAMBER_AMBIENCE.get(), 30);
		be.clientLitTicks = state.getValue(MachineBlock.LIT) ? be.clientLitTicks + 1 : 0;
	}

	private static Object tick(BlockPos pos, BlockState state, Object current, int litTicks, SoundEvent sound, int delay)
	{
		if (!state.getValue(MachineBlock.LIT) || litTicks < delay)
			return current;
		if (current instanceof MachineAmbienceSound playing && !playing.isStopped())
			return current;
		MachineAmbienceSound instance = new MachineAmbienceSound(sound, pos, state.getBlock());
		Minecraft.getInstance().getSoundManager().play(instance);
		return instance;
	}
}
