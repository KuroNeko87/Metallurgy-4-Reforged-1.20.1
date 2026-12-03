/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.block.MetalOreBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

public class AngmallenArmorEffect extends MetallurgyEffect {

	public AngmallenArmorEffect()
	{
		super(ModMetals.ANGMALLEN);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final int RADIUS = 4;

	/** Reactive II: rings a bell near rare (tier 4+) Metallurgy ores */
	@SubscribeEvent
	public void detectNearbyOres(TickEvent.PlayerTickEvent event)
	{
		Player player = event.player;
		if (event.phase != TickEvent.Phase.END || !player.level().isClientSide || player.tickCount % 20 != 0 || !canBeApplied(player))
			return;
		if (player.getRandom().nextFloat() < getLevel(player) * 0.25F * 0.4F)
		{
			BlockPos ore = findRareOre(player.level(), player.blockPosition());
			if (ore != null)
				player.level().playLocalSound(ore.getX(), ore.getY(), ore.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.75F, 1F, true);
		}
	}

	private static BlockPos findRareOre(Level level, BlockPos center)
	{
		BlockPos nearest = null;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS - 1, RADIUS - 1, RADIUS - 1)))
		{
			if (level.getBlockState(pos).getBlock() instanceof MetalOreBlock ore && ore.getMetal().getStats().oreHarvest() > 3)
				if (nearest == null || pos.distSqr(center) < nearest.distSqr(center))
					nearest = pos.immutable();
		}
		return nearest;
	}
}
