/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.pickaxe;

import it.hurts.metallurgy_reforged.block.MetalOreBlock;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.OreDrops;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AngmallenPickaxeEffect extends MetallurgyEffect {

	public AngmallenPickaxeEffect()
	{
		super(ModMetals.ANGMALLEN);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.PICKAXE;
	}

	/** Transmute: chance (higher with Fortune) for a Metallurgy ore to drop the raw ore of another metal of similar tier */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		if (!(state.getBlock() instanceof MetalOreBlock ore) || drops.stream().noneMatch(d -> d.getItem() == ore.getMetal().getRaw()))
			return;
		if (level.random.nextInt(10) >= 3 + fortune * 3)
			return;
		int tier = ore.getMetal().getStats().oreHarvest();
		ItemStack transmuted = OreDrops.randomRawOre(ore.getMetal(), t -> t >= tier - 1 && t <= tier + 1, level.random);
		if (transmuted.isEmpty())
			return;
		drops.clear();
		drops.add(transmuted);
		tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1F, 1F);
		for (int i = 0; i < 20; i++)
			spawnParticle(level, pos, 1.3F);
	}
}
