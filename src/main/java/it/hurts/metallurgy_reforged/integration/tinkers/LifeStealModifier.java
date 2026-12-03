/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.tinkers;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Sanguinite (1.12.2 life steal trait): 20% chance (+20% per point of luck) to heal 40% of the damage dealt */
public class LifeStealModifier extends Modifier implements MeleeHitModifierHook {

	@Override
	protected void registerHooks(ModuleHookMap.Builder hookBuilder)
	{
		hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
	}

	@Override
	public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt)
	{
		LivingEntity attacker = context.getAttacker();
		if (damageDealt <= 0 || attacker.getHealth() >= attacker.getMaxHealth())
			return;
		float chance = 0.2F + Math.round(context.getPlayerAttacker() != null ? context.getPlayerAttacker().getLuck() : 0) * 0.2F;
		if (attacker.getRandom().nextFloat() < chance)
			attacker.heal(damageDealt * 0.4F * modifier.getEffectiveLevel());
	}
}
