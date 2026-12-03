/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.tinkers;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.List;

/** Midasium (1.12.2 duplication trait): mobs killed with the tool have a 50% chance to drop their loot twice */
public class DuplicationModifier extends Modifier implements ProcessLootModifierHook {

	@Override
	protected void registerHooks(ModuleHookMap.Builder hookBuilder)
	{
		hookBuilder.addHook(this, ModifierHooks.PROCESS_LOOT);
	}

	@Override
	public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context)
	{
		Entity killed = context.getParamOrNull(LootContextParams.THIS_ENTITY);
		if (!(killed instanceof LivingEntity) || killed instanceof Player || generatedLoot.isEmpty())
			return;
		if (context.getRandom().nextFloat() >= 0.5F)
			return;
		List<ItemStack> copies = new ArrayList<>();
		for (ItemStack stack : generatedLoot)
			copies.add(stack.copy());
		generatedLoot.addAll(copies);
	}
}
