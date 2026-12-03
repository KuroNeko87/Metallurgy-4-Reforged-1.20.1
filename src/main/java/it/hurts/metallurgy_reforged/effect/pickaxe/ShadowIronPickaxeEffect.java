/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.pickaxe;

import it.hurts.metallurgy_reforged.effect.OreDrops;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.block.MetalOreBlock;
import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class ShadowIronPickaxeEffect extends MetallurgyEffect {

	public ShadowIronPickaxeEffect()
	{
		super(ModMetals.SHADOW_IRON);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.PICKAXE;
	}

	/** Mining shadow iron ore can give the raw ore of a metal of the same or the next tier */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		if (!(state.getBlock() instanceof MetalOreBlock ore) || ore.getMetal() != metal || drops.stream().noneMatch(d -> d.getItem() == metal.getRaw()))
			return;
		if (level.random.nextInt(10) >= 3 + fortune * 3)
			return;
		int tier = metal.getStats().oreHarvest();
		ItemStack newOre = OreDrops.randomRawOre(metal, t -> t == tier || t == tier + 1, level.random);
		if (newOre.isEmpty())
			return;
		drops.clear();
		drops.add(newOre);
		for (int i = 0; i < 4; i++)
			level.playSound(null, pos, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, 1.25F, (float) (1 + Math.random() * 0.5));
	}
}
