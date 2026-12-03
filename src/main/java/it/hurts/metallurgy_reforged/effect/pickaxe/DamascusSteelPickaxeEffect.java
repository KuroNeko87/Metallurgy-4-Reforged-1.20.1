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
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.level.BlockEvent;

public class DamascusSteelPickaxeEffect extends MetallurgyEffect {

	public DamascusSteelPickaxeEffect()
	{
		super(ModMetals.DAMASCUS_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.PICKAXE;
	}

	/** Ores sometimes drop extra experience, more for higher tier ores */
	@SubscribeEvent
	public void onOreBroken(BlockEvent.BreakEvent event)
	{
		if (!canBeApplied(event.getPlayer()) || !event.getState().is(Tags.Blocks.ORES) || !event.getPlayer().getRandom().nextBoolean())
			return;
		event.setExpToDrop(event.getExpToDrop() + OreDrops.requiredLevel(event.getState()) + 1);
	}
}
