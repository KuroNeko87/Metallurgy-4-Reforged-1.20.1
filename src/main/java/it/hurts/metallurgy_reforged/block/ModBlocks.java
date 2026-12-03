/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.block;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModBlocks {

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MetallurgyReforged.MODID);

	/** Non-metal blocks, listed in the creative tab after the metal blocks */
	private static final List<RegistryObject<? extends Block>> EXTRA_BLOCKS = new ArrayList<>();

	/** Machine frame, needed to craft the decorative metal blocks */
	public static final RegistryObject<Block> BIMETAL_STRUCTURE = extra("bimetal_structure_block", () -> new Block(
			BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3F, 5F).sound(SoundType.METAL)
					.requiresCorrectToolForDrops().noOcclusion()));

	/** Decorative variants for the vanilla metals (no plain "block": vanilla already has it) */
	public static final Map<BlockType, RegistryObject<Block>> IRON_DECORATIVE = vanillaDecorative("iron");
	public static final Map<BlockType, RegistryObject<Block>> GOLD_DECORATIVE = vanillaDecorative("gold");

	private ModBlocks() {}

	private static <T extends Block> RegistryObject<T> extra(String name, Supplier<T> block)
	{
		RegistryObject<T> object = registerWithItem(name, block);
		EXTRA_BLOCKS.add(object);
		return object;
	}

	private static Map<BlockType, RegistryObject<Block>> vanillaDecorative(String metal)
	{
		Map<BlockType, RegistryObject<Block>> map = new EnumMap<>(BlockType.class);
		for (BlockType type : BlockType.values())
			if (type != BlockType.BLOCK)
				map.put(type, extra(metal + "_" + type.getSuffix(), () -> type.create(3F, 5F)));
		return map;
	}

	public static List<RegistryObject<? extends Block>> getExtraBlocks()
	{
		return Collections.unmodifiableList(EXTRA_BLOCKS);
	}

	public static <T extends Block> RegistryObject<T> registerWithItem(String name, Supplier<T> block)
	{
		RegistryObject<T> object = BLOCKS.register(name, block);
		ModItems.ITEMS.register(name, () -> new BlockItem(object.get(), new Item.Properties()));
		return object;
	}
}
