/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

import com.google.common.base.Suppliers;
import it.hurts.metallurgy_reforged.block.BlockType;
import it.hurts.metallurgy_reforged.block.MetalOreBlock;
import it.hurts.metallurgy_reforged.block.OreVariant;
import it.hurts.metallurgy_reforged.block.ModBlocks;
import it.hurts.metallurgy_reforged.item.ItemType;
import it.hurts.metallurgy_reforged.item.MetalItem;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class Metal {

	/**
	 * Metals that vanilla 1.20.1 already has: their ingot, storage block, ore and raw ore come from vanilla,
	 * Metallurgy only adds the extras (dust, nugget, decorative blocks, tools, armor).
	 */
	private static final Map<String, VanillaParts> VANILLA = Map.of(
			"copper", new VanillaParts(() -> Items.COPPER_INGOT, () -> Blocks.COPPER_BLOCK));

	private record VanillaParts(Supplier<Item> ingot, Supplier<Block> block) {}

	private final MetalStats stats;
	@Nullable
	private final VanillaParts vanilla;

	private final Map<ItemType, RegistryObject<MetalItem>> items = new EnumMap<>(ItemType.class);
	private final Map<BlockType, RegistryObject<Block>> blocks = new EnumMap<>(BlockType.class);
	private final Map<OreVariant, RegistryObject<MetalOreBlock>> ores = new EnumMap<>(OreVariant.class);
	@Nullable
	private final RegistryObject<Item> raw;
	@Nullable
	private final RegistryObject<Block> rawBlock;
	private final Map<ToolType, RegistryObject<Item>> tools = new EnumMap<>(ToolType.class);
	private final Map<ArmorItem.Type, RegistryObject<MetalArmorItem>> armor = new EnumMap<>(ArmorItem.Type.class);

	@Nullable
	private final Tier tier;
	@Nullable
	private final MetalArmorMaterial armorMaterial;

	Metal(MetalStats stats)
	{
		this.stats = stats;
		String name = stats.name();
		this.vanilla = VANILLA.get(name);

		for (ItemType type : ItemType.values())
			if (vanilla == null || type != ItemType.INGOT)
				items.put(type, ModItems.ITEMS.register(name + "_" + type.getSuffix(), () -> new MetalItem(this, type)));

		for (BlockType type : BlockType.values())
			if (vanilla == null || type != BlockType.BLOCK)
				blocks.put(type, ModBlocks.registerWithItem(name + "_" + type.getSuffix(), () -> type.create(this)));

		if (!stats.isAlloy() && vanilla == null)
		{
			raw = ModItems.ITEMS.register("raw_" + name, () -> new Item(new Item.Properties()));
			rawBlock = ModBlocks.registerWithItem("raw_" + name + "_block", () -> new Block(
					BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON).instrument(NoteBlockInstrument.BASEDRUM)
							.requiresCorrectToolForDrops().strength(5.0F, 6.0F)));
		}
		else
		{
			raw = null;
			rawBlock = null;
		}

		if (!stats.isAlloy() && vanilla == null)
			for (OreVariant variant : OreVariant.values())
				if (OreVariant.variantsFor(name).contains(variant))
					ores.put(variant, ModBlocks.registerWithItem(variant.oreName(name), () -> new MetalOreBlock(this, variant)));

		Supplier<Ingredient> repair = Suppliers.memoize(() -> Ingredient.of(getIngot()));

		if (stats.tool() != null)
		{
			tier = MetalTiers.createAndRegister(stats, repair);
			for (ToolType type : ToolType.values())
				tools.put(type, ModItems.ITEMS.register(name + "_" + type.getSuffix(), () -> type.create(this, tier)));
		}
		else
			tier = null;

		if (stats.armor() != null)
		{
			armorMaterial = new MetalArmorMaterial(stats, repair);
			for (ArmorItem.Type type : ArmorItem.Type.values())
				armor.put(type, ModItems.ITEMS.register(name + "_" + type.getName(), () -> new MetalArmorItem(this, armorMaterial, type)));
		}
		else
			armorMaterial = null;
	}

	public MetalStats getStats() { return stats; }

	public String getName() { return stats.name(); }

	public boolean isAlloy() { return stats.isAlloy(); }

	public boolean hasToolSet() { return tier != null; }

	public boolean hasArmorSet() { return armorMaterial != null; }

	/** @return true if the ingot/block/ore of this metal are vanilla's (copper) */
	public boolean isVanillaBased() { return vanilla != null; }

	/** @return the ingot (vanilla's for copper) */
	public Item getIngot() { return getItem(ItemType.INGOT); }

	public Item getDust() { return getItem(ItemType.DUST); }

	public Item getNugget() { return getItem(ItemType.NUGGET); }

	public Item getItem(ItemType type)
	{
		if (vanilla != null && type == ItemType.INGOT)
			return vanilla.ingot().get();
		return items.get(type).get();
	}

	/** @return true if this item type is registered by Metallurgy (false for the vanilla copper ingot) */
	public boolean ownsItem(ItemType type) { return items.containsKey(type); }

	public Block getBlock(BlockType type)
	{
		if (vanilla != null && type == BlockType.BLOCK)
			return vanilla.block().get();
		return blocks.get(type).get();
	}

	/** @return true if this block type is registered by Metallurgy (false for the vanilla copper block) */
	public boolean ownsBlock(BlockType type) { return blocks.containsKey(type); }

	/**
	 * @return the main ore (stone, netherrack or end stone), or null for alloys and vanilla-based metals
	 */
	@Nullable
	public MetalOreBlock getOre() { return ores.isEmpty() ? null : ores.get(OreVariant.baseFor(getName())).get(); }

	/** @return the raw ore item, or null for alloys and vanilla-based metals */
	@Nullable
	public Item getRaw() { return raw == null ? null : raw.get(); }

	@Nullable
	public Block getRawBlock() { return rawBlock == null ? null : rawBlock.get(); }

	/**
	 * @return the ore in the given variant, or null if this metal has no such ore
	 */
	@Nullable
	public MetalOreBlock getOre(OreVariant variant) { return ores.containsKey(variant) ? ores.get(variant).get() : null; }

	@Nullable
	public Item getTool(ToolType type) { return tools.containsKey(type) ? tools.get(type).get() : null; }

	@Nullable
	public MetalArmorItem getArmor(ArmorItem.Type type) { return armor.containsKey(type) ? armor.get(type).get() : null; }

	@Nullable
	public Tier getTier() { return tier; }

	@Nullable
	public MetalArmorMaterial getArmorMaterial() { return armorMaterial; }

	public Map<ToolType, RegistryObject<Item>> getToolEntries() { return Collections.unmodifiableMap(tools); }

	public Map<ArmorItem.Type, RegistryObject<MetalArmorItem>> getArmorEntries() { return Collections.unmodifiableMap(armor); }
}
