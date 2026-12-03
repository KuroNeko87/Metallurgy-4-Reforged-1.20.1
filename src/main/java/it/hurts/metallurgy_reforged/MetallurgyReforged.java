/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged;

import it.hurts.metallurgy_reforged.advancement.ModTriggers;
import it.hurts.metallurgy_reforged.block.ModBlocks;
import it.hurts.metallurgy_reforged.config.ClientConfig;
import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.entity.ModEntities;
import it.hurts.metallurgy_reforged.fluid.ModFluids;
import it.hurts.metallurgy_reforged.gadget.Gadgets;
import it.hurts.metallurgy_reforged.integration.farmersdelight.FarmersDelightCompat;
import it.hurts.metallurgy_reforged.integration.spartan.SpartanWeapons;
import it.hurts.metallurgy_reforged.integration.tinkers.TinkersCompat;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.item.ModTabs;
import it.hurts.metallurgy_reforged.loot.ModLootModifiers;
import it.hurts.metallurgy_reforged.material.MaterialLoader;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import it.hurts.metallurgy_reforged.misc.MiscItems;
import it.hurts.metallurgy_reforged.network.MetallurgyNetwork;
import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.registry.ModBlockEntities;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import it.hurts.metallurgy_reforged.registry.ModMenus;
import it.hurts.metallurgy_reforged.registry.ModSounds;
import it.hurts.metallurgy_reforged.world.ModPlacements;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MetallurgyReforged.MODID)
public class MetallurgyReforged {

	public static final String MODID = "metallurgy";
	public static final Logger LOGGER = LoggerFactory.getLogger("Metallurgy");

	public MetallurgyReforged()
	{
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

		// Materials are data-driven (materials.json) and must be known before registration
		MetallurgyConfig.register();
		ClientConfig.register();
		ModMetals.init(MaterialLoader.load());
		ModMachines.init();
		MiscBlocks.init();
		MiscItems.init();
		ModFluids.init();
		Gadgets.init();
		SpartanWeapons.init();
		FarmersDelightCompat.init();
		TinkersCompat.init(modBus);
		MetallurgyEffects.init();
		MetallurgyNetwork.register();

		ModBlocks.BLOCKS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModTabs.TABS.register(modBus);
		ModBlockEntities.BLOCK_ENTITIES.register(modBus);
		ModMenus.MENUS.register(modBus);
		ModSounds.SOUNDS.register(modBus);
		ModRecipes.register(modBus);
		ModLootModifiers.SERIALIZERS.register(modBus);
		ModFluids.FLUID_TYPES.register(modBus);
		ModFluids.FLUIDS.register(modBus);
		ModEntities.ENTITIES.register(modBus);
		ModPlacements.PLACEMENTS.register(modBus);
		modBus.addListener((FMLCommonSetupEvent event) ->
				event.enqueueWork(ModTriggers::register));
		Gadgets.RECIPE_SERIALIZERS.register(modBus);
	}

	public static ResourceLocation id(String path)
	{
		return new ResourceLocation(MODID, path);
	}
}
