/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Custom worldgen placement modifiers (metallurgy:near_structure) */
public final class ModPlacements {

	public static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, "metallurgy");

	public static final RegistryObject<PlacementModifierType<NearStructureFilter>> NEAR_STRUCTURE =
			PLACEMENTS.register("near_structure", () -> () -> NearStructureFilter.CODEC);

	private ModPlacements() {}
}
