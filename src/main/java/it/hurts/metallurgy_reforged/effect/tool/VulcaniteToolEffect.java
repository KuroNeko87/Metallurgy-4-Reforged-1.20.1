/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.tool;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.List;

public class VulcaniteToolEffect extends MetallurgyEffect {

	public VulcaniteToolEffect()
	{
		super(ModMetals.VULCANITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Fissure: chance (higher with Fortune) to also break a random adjacent block */
	@SubscribeEvent
	public void handleFissure(BlockEvent.BreakEvent event)
	{
		Player player = event.getPlayer();
		if (!canBeApplied(player) || !(event.getLevel() instanceof Level level) || level.isClientSide)
			return;
		ItemStack tool = player.getMainHandItem();
		int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
		if (Math.random() >= 0.4 + 0.2 * fortune)
			return;
		List<BlockPos> adjacent = new ArrayList<>();
		for (Direction dir : Direction.values())
			if (!level.isEmptyBlock(event.getPos().relative(dir)))
				adjacent.add(event.getPos().relative(dir));
		if (adjacent.isEmpty())
			return;
		BlockPos target = adjacent.get(level.random.nextInt(adjacent.size()));
		if (canToolHarvest(tool, level.getBlockState(target), level, target))
			level.destroyBlock(target, true, player);
		for (int i = 0; i < 10; i++)
			spawnParticle(level, target, 1.5F);
		level.playSound(null, target, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 2F, 1.5F);
	}
}
