/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.machine.MachineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Looping machine sound that stops by itself when the machine stops working or is removed.
 * Replaces the 1.12.2 start/stop ambience packets.
 */
public class MachineAmbienceSound extends AbstractTickableSoundInstance {

	private final BlockPos pos;
	private final Block block;

	public MachineAmbienceSound(SoundEvent sound, BlockPos pos, Block block)
	{
		super(sound, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
		this.pos = pos;
		this.block = block;
		this.looping = true;
		this.delay = 0;
		this.volume = 1F;
		this.x = pos.getX() + 0.5;
		this.y = pos.getY() + 0.5;
		this.z = pos.getZ() + 0.5;
	}

	@Override
	public void tick()
	{
		var level = Minecraft.getInstance().level;
		BlockState state = level == null ? null : level.getBlockState(pos);
		if (state == null || !state.is(block) || !state.getValue(MachineBlock.LIT))
			stop();
	}
}
