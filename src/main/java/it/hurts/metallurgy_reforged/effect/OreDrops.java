/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import it.hurts.metallurgy_reforged.block.MetalOreBlock;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.MetalTiers;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.IntPredicate;

/** Helpers for the ore-related pickaxe effects, adapted to raw ore drops */
public final class OreDrops {

	private OreDrops() {}

	/** @return a random raw ore of another Metallurgy metal whose ore tier passes the test, or empty */
	public static ItemStack randomRawOre(Metal exclude, IntPredicate tier, RandomSource random)
	{
		List<Metal> candidates = ModMetals.all().stream()
				.filter(m -> m != exclude && m.getRaw() != null && tier.test(m.getStats().oreHarvest()))
				.toList();
		return candidates.isEmpty() ? ItemStack.EMPTY : new ItemStack(candidates.get(random.nextInt(candidates.size())).getRaw());
	}

	/** @return the dust matching a raw ore stack (Metallurgy raw ores and vanilla raw iron/gold/copper), or empty */
	public static ItemStack dustForRaw(ItemStack stack)
	{
		Item dust = null;
		if (stack.is(Items.RAW_IRON))
			dust = ModItems.IRON_DUST.get();
		else if (stack.is(Items.RAW_GOLD))
			dust = ModItems.GOLD_DUST.get();
		else if (stack.is(Items.RAW_COPPER))
			dust = ModMetals.COPPER.getDust();
		else
			for (Metal metal : ModMetals.all())
				if (metal.getRaw() != null && stack.is(metal.getRaw()))
					dust = metal.getDust();
		return dust == null ? ItemStack.EMPTY : new ItemStack(dust, stack.getCount());
	}

	/** @return the harvest level a block needs (Metallurgy ores: their tier, others: from the vanilla/forge tags) */
	public static int requiredLevel(BlockState state)
	{
		if (state.getBlock() instanceof MetalOreBlock ore)
			return ore.getMetal().getStats().oreHarvest();
		for (int level = MetalTiers.MAX_LEVEL; level > 0; level--)
		{
			TagKey<Block> tag = MetalTiers.needsTag(level);
			if (tag != null && state.is(tag))
				return level;
		}
		return 0;
	}
}
