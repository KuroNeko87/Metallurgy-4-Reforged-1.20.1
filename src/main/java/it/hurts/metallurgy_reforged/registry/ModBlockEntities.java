/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.registry;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.machine.AlloyerBlockEntity;
import it.hurts.metallurgy_reforged.machine.CrusherBlockEntity;
import it.hurts.metallurgy_reforged.machine.SublimationChamberBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MetallurgyReforged.MODID);

	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<AlloyerBlockEntity>> ALLOYER = BLOCK_ENTITIES.register("alloyer",
			() -> BlockEntityType.Builder.of(AlloyerBlockEntity::new, ModMachines.ALLOYER.get()).build(null));
	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<CrusherBlockEntity>> CRUSHER = BLOCK_ENTITIES.register("crusher",
			() -> BlockEntityType.Builder.of(CrusherBlockEntity::new, ModMachines.CRUSHER.get()).build(null));
	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<SublimationChamberBlockEntity>> SUBLIMATION_CHAMBER = BLOCK_ENTITIES.register("sublimation_chamber",
			() -> BlockEntityType.Builder.of(SublimationChamberBlockEntity::new, ModMachines.SUBLIMATION_CHAMBER.get()).build(null));

	private ModBlockEntities() {}
}
