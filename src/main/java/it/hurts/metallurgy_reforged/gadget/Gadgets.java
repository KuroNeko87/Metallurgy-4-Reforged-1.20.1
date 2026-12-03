/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.block.ModBlocks;
import it.hurts.metallurgy_reforged.gadget.shield.BucklerItem;
import it.hurts.metallurgy_reforged.gadget.shield.CeruclaseShieldItem;
import it.hurts.metallurgy_reforged.gadget.shield.IceShieldBlock;
import it.hurts.metallurgy_reforged.gadget.shield.LemuriteShieldItem;
import it.hurts.metallurgy_reforged.gadget.shield.OrichalcumBucklerItem;
import it.hurts.metallurgy_reforged.gadget.shield.VulcaniteBucklerItem;
import it.hurts.metallurgy_reforged.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Shields, bucklers and the other metal gadgets (1.12.2 item/gadget) */
public final class Gadgets {

	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MetallurgyReforged.MODID);

	private static final List<RegistryObject<? extends Item>> ALL = new ArrayList<>();

	public static final RegistryObject<Item> ZINC_BUCKLER = item("zinc_buckler", () -> new BucklerItem(new Item.Properties().durability(396), 40, 8, 30));
	public static final RegistryObject<Item> VULCANITE_BUCKLER = item("vulcanite_buckler", () -> new VulcaniteBucklerItem(new Item.Properties().durability(662).fireResistant()));
	public static final RegistryObject<Item> ORICHALCUM_BUCKLER = item("orichalcum_buckler", () -> new OrichalcumBucklerItem(new Item.Properties().durability(413)));
	public static final RegistryObject<Item> LEMURITE_SHIELD = item("lemurite_shield", () -> new LemuriteShieldItem(new Item.Properties().durability(256)));
	public static final RegistryObject<Item> CERUCLASE_SHIELD = item("ceruclase_shield", () -> new CeruclaseShieldItem(new Item.Properties().durability(500)));
	public static final RegistryObject<Item> RUBRACIUM_GAUNTLET = item("rubracium_gauntlet", () -> new GauntletItem(new Item.Properties().durability(750).setNoRepair()));
	public static final RegistryObject<Item> BRASS_KNUCKLES = item("brass_knuckles", () -> new KnucklesItem(new Item.Properties().durability(250)));
	public static final RegistryObject<Item> ELECTRUM_MAGNET = item("electrum_magnet", () -> new ElectrumMagnetItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> ORE_DETECTOR = item("ore_detector", () -> new OreDetectorItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> ETHERIUM_GOGGLES = item("etherium_goggles", () -> new EtheriumGogglesItem(new Item.Properties().stacksTo(1)));

	public static final RegistryObject<IceShieldBlock> ICE_SHIELD = ModBlocks.BLOCKS.register("ice_shield", () -> new IceShieldBlock(
			BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98F).strength(0.5F, 2000F).sound(SoundType.GLASS)
					.noOcclusion().noLootTable().pushReaction(PushReaction.NORMAL)
					.isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((s, l, p) -> false)
					.isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));

	public static final RegistryObject<RecipeSerializer<OreDetectorRecipe>> ORE_DETECTOR_RECIPE = RECIPE_SERIALIZERS.register("ore_detector",
			() -> new SimpleCraftingRecipeSerializer<>(OreDetectorRecipe::new));

	private Gadgets() {}

	public static void init() {}

	public static List<RegistryObject<? extends Item>> all()
	{
		return Collections.unmodifiableList(ALL);
	}

	private static RegistryObject<Item> item(String name, Supplier<Item> item)
	{
		RegistryObject<Item> object = ModItems.ITEMS.register(name, item);
		ALL.add(object);
		return object;
	}
}
