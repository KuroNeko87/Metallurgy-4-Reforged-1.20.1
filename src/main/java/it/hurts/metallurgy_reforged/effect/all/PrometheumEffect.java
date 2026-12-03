/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.all;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PrometheumEffect extends MetallurgyEffect {

	public PrometheumEffect()
	{
		super(ModMetals.PROMETHEUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Photosynthesis: slowly repairs itself in daylight under the open sky (Overworld) */
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
	{
		if (level.isClientSide || entity.tickCount % 100 != 0)
			return;
		if (level.dimension() == Level.OVERWORLD && level.isDay() && level.canSeeSky(entity.blockPosition())
				&& Math.random() < 0.5 && stack.getDamageValue() > 0)
			stack.setDamageValue(stack.getDamageValue() - 1);
	}
}
