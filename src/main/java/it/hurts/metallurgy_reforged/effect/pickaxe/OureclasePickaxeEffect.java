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
import it.hurts.metallurgy_reforged.registry.ModSounds;

public class OureclasePickaxeEffect extends MetallurgyEffect {

	public OureclasePickaxeEffect()
	{
		super(ModMetals.OURECLASE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.PICKAXE;
	}

	/** Raw ores come out already crushed into dust */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		boolean changed = false;
		for (int i = 0; i < drops.size(); i++)
		{
			ItemStack dust = OreDrops.dustForRaw(drops.get(i));
			if (!dust.isEmpty())
			{
				drops.set(i, dust);
				changed = true;
			}
		}
		if (changed)
		{
			level.playSound(null, pos, ModSounds.CRUSHER_IMPACT.get(), SoundSource.BLOCKS, 0.8F, 1.2F);
			for (int i = 0; i < 5; i++)
				spawnParticle(level, pos, 3F);
		}
	}
}
