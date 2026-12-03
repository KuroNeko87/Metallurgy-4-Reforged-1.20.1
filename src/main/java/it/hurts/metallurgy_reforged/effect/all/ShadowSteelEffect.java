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
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class ShadowSteelEffect extends MetallurgyEffect {

	public ShadowSteelEffect()
	{
		super(ModMetals.SHADOW_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Slowly repairs itself in the dark (faster the darker it is) */
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
	{
		if (level.isClientSide || !(entity instanceof Player))
			return;
		int ticksBetween = 75 - Math.round(darkness(entity, 50));
		if (ticksBetween <= 50 && entity.tickCount % ticksBetween == 0 && stack.getDamageValue() > 0)
			stack.setDamageValue(stack.getDamageValue() - 1);
	}

	/** Port of 1.12.2 EventUtils#getDarknessLevel: maxClamp in full darkness, 0 at light level 14+ */
	public static float darkness(Entity entity, float maxClamp)
	{
		Level level = entity.level();
		BlockPos pos = entity.blockPosition();
		int sky = Math.min(level.isDay() ? level.getBrightness(LightLayer.SKY, pos) : 0, 14);
		int block = Math.min(level.getBrightness(LightLayer.BLOCK, pos), 14);
		return maxClamp - (Math.max(sky, block) * maxClamp / 14F);
	}
}
