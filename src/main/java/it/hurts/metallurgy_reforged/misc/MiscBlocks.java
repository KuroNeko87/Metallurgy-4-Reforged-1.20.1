/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import it.hurts.metallurgy_reforged.block.ModBlocks;
import it.hurts.metallurgy_reforged.fluid.ModFluids;
import it.hurts.metallurgy_reforged.fluid.TarBlock;
import it.hurts.metallurgy_reforged.item.ModItems;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Non-metal ores, storage blocks, roads and gadget blocks (1.12.2 ModBlocks "misc" section) */
public final class MiscBlocks {

	private static final List<RegistryObject<? extends Block>> ORES = new ArrayList<>();
	private static final List<RegistryObject<? extends Block>> BUILDING = new ArrayList<>();

	public static final RegistryObject<Block> SULFUR_ORE = ore("sulfur_ore", false);
	public static final RegistryObject<Block> SULFUR_DEEPSLATE_ORE = ore("sulfur_deepslate_ore", true);
	public static final RegistryObject<Block> PHOSPHORITE_ORE = ore("phosphorite_ore", false);
	public static final RegistryObject<Block> PHOSPHORITE_DEEPSLATE_ORE = ore("phosphorite_deepslate_ore", true);
	public static final RegistryObject<Block> POTASH_ORE = ore("potash_ore", false);
	public static final RegistryObject<Block> POTASH_DEEPSLATE_ORE = ore("potash_deepslate_ore", true);
	public static final RegistryObject<Block> TAR_ORE = ore("tar_ore", false);

	public static final RegistryObject<Block> SULFUR_BLOCK = building("sulfur_block", () -> new Block(storage(MapColor.COLOR_YELLOW)));
	public static final RegistryObject<Block> BITUMEN_BLOCK = building("bitumen_block", () -> new Block(storage(MapColor.COLOR_BLACK)));
	public static final RegistryObject<Block> CHARCOAL_BLOCK = building("charcoal_block", () -> new Block(storage(MapColor.COLOR_BLACK)));
	public static final RegistryObject<Block> ROAD = building("road_block", () -> new RoadBlock(road()));
	public static final RegistryObject<Block> STRIPED_ROAD = building("striped_road_block", () -> new RoadBlock(road()));

	public static final RegistryObject<Block> VULCANITE_TNT = ModBlocks.registerWithItem("vulcanite_tnt",
			() -> new VulcaniteTntBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).instabreak().sound(SoundType.GRASS).ignitedByLava()));
	public static final RegistryObject<Block> PHOSPHORUS_LAMP = ModBlocks.registerWithItem("phosphorus_lamp",
			() -> new PhosphorusLampBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4F, 6F)
					.requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion().lightLevel(state -> 8)));

	public static final RegistryObject<TarBlock> TAR = ModBlocks.BLOCKS.register("tar", () -> new TarBlock(ModFluids.TAR,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).replaceable().noCollission().strength(100F)
					.pushReaction(PushReaction.DESTROY).noLootTable().liquid().sound(SoundType.EMPTY)));

	private MiscBlocks() {}

	public static void init() {}

	public static List<RegistryObject<? extends Block>> ores()
	{
		return Collections.unmodifiableList(ORES);
	}

	public static List<RegistryObject<? extends Block>> building()
	{
		return Collections.unmodifiableList(BUILDING);
	}

	// 1.12.2: hardness 3, harvest level 1 (stone pickaxe), cobblestone-tier blast resistance
	private static RegistryObject<Block> ore(String name, boolean deepslate)
	{
		BlockBehaviour.Properties props = BlockBehaviour.Properties.of().requiresCorrectToolForDrops()
				.instrument(NoteBlockInstrument.BASEDRUM);
		props = deepslate
				? props.mapColor(MapColor.DEEPSLATE).strength(4.5F, 6F).sound(SoundType.DEEPSLATE)
				: props.mapColor(MapColor.STONE).strength(3F, 6F);
		BlockBehaviour.Properties finalProps = props;
		RegistryObject<Block> block = ModBlocks.registerWithItem(name, () -> new DropExperienceBlock(finalProps, UniformInt.of(0, 2)));
		ORES.add(block);
		return block;
	}

	private static RegistryObject<Block> building(String name, Supplier<Block> supplier)
	{
		RegistryObject<Block> block = ModBlocks.BLOCKS.register(name, supplier);
		ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
		BUILDING.add(block);
		return block;
	}

	private static BlockBehaviour.Properties storage(MapColor color)
	{
		return BlockBehaviour.Properties.of().mapColor(color).strength(3F, 6F).requiresCorrectToolForDrops()
				.instrument(NoteBlockInstrument.BASEDRUM);
	}

	private static BlockBehaviour.Properties road()
	{
		// speed boost: RoadBlock#getSpeedFactor (config road_speed)
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3F, 6F).requiresCorrectToolForDrops()
				.instrument(NoteBlockInstrument.BASEDRUM);
	}
}
