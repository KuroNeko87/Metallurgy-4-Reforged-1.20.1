/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.registry;

import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.block.ModBlocks;
import it.hurts.metallurgy_reforged.item.FuelItem;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.machine.AlloyerBlock;
import it.hurts.metallurgy_reforged.machine.CrusherBlock;
import it.hurts.metallurgy_reforged.machine.SublimationChamberBlock;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/**
 * Machines and machine fuels.
 */
public final class ModMachines {

	public static final RegistryObject<AlloyerBlock> ALLOYER = ModBlocks.registerWithItem("alloyer", AlloyerBlock::new);
	public static final RegistryObject<CrusherBlock> CRUSHER = ModBlocks.registerWithItem("crusher", CrusherBlock::new);
	public static final RegistryObject<SublimationChamberBlock> SUBLIMATION_CHAMBER = ModBlocks.registerWithItem("sublimation_chamber", SublimationChamberBlock::new);

	// 1.12.2 defaults: thermite = 8 items smelted (coal strength), x2 machine speed; infused ignatius = 24 items, x3
	public static final RegistryObject<Item> THERMITE_DUST = ModItems.ITEMS.register("thermite_dust", () -> new FuelItem(() -> MetallurgyConfig.get(MetallurgyConfig.THERMITE_FUEL) * 200, 2, "tooltip.metallurgy.thermite"));
	public static final RegistryObject<Item> IGNATIUS_FUEL = ModItems.ITEMS.register("ignatius_fuel", () -> new FuelItem(() -> MetallurgyConfig.get(MetallurgyConfig.IGNATIUS_FUEL) * 200, 3, "tooltip.metallurgy.ignatius_fuel"));

	private ModMachines() {}

	/** Forces class loading so the entries above are registered */
	public static void init() {}

	public static List<RegistryObject<? extends Item>> fuels()
	{
		return List.of(THERMITE_DUST, IGNATIUS_FUEL);
	}
}
