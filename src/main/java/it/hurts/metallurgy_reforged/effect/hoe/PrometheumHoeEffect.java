/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.hoe;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class PrometheumHoeEffect extends MetallurgyEffect {

	public PrometheumHoeEffect()
	{
		super(ModMetals.PROMETHEUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.HOE;
	}

	/** Guards against the extra loot rolls below re-entering this effect */
	private static final ThreadLocal<Boolean> ROLLING = ThreadLocal.withInitial(() -> false);

	/** Fertile: crops and melons drop more, grass and leaves are rolled 4 extra times */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		if (ROLLING.get())
			return;
		boolean hadEffect = false;
		Block block = state.getBlock();
		if (block instanceof CropBlock || state.is(Blocks.MELON))
		{
			for (ItemStack drop : drops)
			{
				if (Math.random() < 0.5)
				{
					// NOTE: 1.12.2 had a precedence bug here; this is the intended +1 or +2
					drop.grow(Math.random() < 0.5 ? 1 : 2);
					hadEffect = true;
				}
			}
			if (hadEffect)
				for (int i = 0; i < 20; i++)
					spawnParticle(level, pos, 1F);
		}
		else if (block instanceof TallGrassBlock || block instanceof DoublePlantBlock || state.is(BlockTags.LEAVES))
		{
			ROLLING.set(true);
			try
			{
				for (int i = 0; i < 4; i++)
				{
					List<ItemStack> extra = Block.getDrops(state, level, pos, null, player, tool);
					if (!extra.isEmpty())
					{
						drops.addAll(extra);
						hadEffect = true;
					}
				}
			}
			finally
			{
				ROLLING.set(false);
			}
		}
		if (hadEffect)
			tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
	}
}
