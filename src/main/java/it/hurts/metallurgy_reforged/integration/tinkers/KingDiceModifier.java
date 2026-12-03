/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.tinkers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

/** Desichalkos (1.12.2 king's dice trait): every hit gives the target a random effect for 4 seconds, good or bad */
public class KingDiceModifier extends Modifier implements MeleeHitModifierHook {

	@Override
	protected void registerHooks(ModuleHookMap.Builder hookBuilder)
	{
		hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
	}

	@Override
	public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt)
	{
		LivingEntity target = context.getLivingTarget();
		if (target == null || !target.isAlive())
			return;
		List<MobEffect> effects = BuiltInRegistries.MOB_EFFECT.stream().filter(effect -> !effect.isInstantenous()).toList();
		if (!effects.isEmpty())
			target.addEffect(new MobEffectInstance(effects.get(target.getRandom().nextInt(effects.size())), 80, 0), context.getAttacker());
	}
}
