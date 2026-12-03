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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class DesichalkosToolEffect extends MetallurgyEffect {

	public DesichalkosToolEffect()
	{
		super(ModMetals.DESICHALKOS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Mined blocks go straight into the inventory */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		drops.removeIf(stack -> player.getInventory().add(stack));
	}

	@Override
	public boolean modifiesDropsLast()
	{
		return true;
	}
}
