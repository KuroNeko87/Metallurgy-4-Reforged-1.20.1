/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.tinkers;

import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

/**
 * Tinkers' Construct traits ported from 1.12.2 that need code (only loaded with Tinkers' Construct).
 * The simpler ones (withering, obscure, vulcan, opistognathus) are data modifiers in data/metallurgy/tinkering/modifiers.
 */
final class TinkersModifiers {

	private static final ModifierDeferredRegister MODIFIERS = ModifierDeferredRegister.create("metallurgy");

	static final StaticModifier<LifeStealModifier> LIFE_STEAL = MODIFIERS.register("life_steal", LifeStealModifier::new);
	static final StaticModifier<KingDiceModifier> KING_DICE = MODIFIERS.register("king_dice", KingDiceModifier::new);
	static final StaticModifier<DuplicationModifier> DUPLICATION = MODIFIERS.register("duplication", DuplicationModifier::new);

	private TinkersModifiers() {}

	static void register(IEventBus modBus)
	{
		MODIFIERS.register(modBus);
	}
}
