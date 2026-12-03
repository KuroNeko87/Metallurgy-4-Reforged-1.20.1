/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.weapon;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.item.tool.IMetalTool;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MithrilWeaponEffect extends MetallurgyEffect implements ProgressiveEffect {

	public MithrilWeaponEffect()
	{
		super(ModMetals.MITHRIL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Arcane strike: one second after a hit, the target takes extra magic damage (30% of the weapon's damage) */
	@SubscribeEvent
	public void startDelay(LivingDamageEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof Player player) || player.level().isClientSide || !canBeApplied(player))
			return;
		EffectBundle bundle = getBundle(player);
		bundle.setEffectStack(player.getMainHandItem(), player);
		bundle.incrementStep(player);
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (level.isClientSide || !(effectStack.getItem() instanceof IMetalTool tool) || tool.getMetal().getStats().tool() == null)
			return;
		LivingEntity target = player.getLastHurtMob();
		if (target == null || !target.isAlive())
			return;
		target.hurt(level.damageSources().magic(), Math.max(1, tool.getMetal().getStats().tool().damage() * 0.3F));
		for (int i = 0; i < 10; i++)
			spawnParticle(level, target.getX(), target.getY() + 0.6 * target.getBbHeight(), target.getZ(), 2F);
	}
}
