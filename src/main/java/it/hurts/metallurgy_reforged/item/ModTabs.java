/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.item;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.block.BlockType;
import it.hurts.metallurgy_reforged.block.ModBlocks;
import it.hurts.metallurgy_reforged.block.OreVariant;
import it.hurts.metallurgy_reforged.fluid.ModFluids;
import it.hurts.metallurgy_reforged.gadget.Gadgets;
import it.hurts.metallurgy_reforged.integration.farmersdelight.FarmersDelightCompat;
import it.hurts.metallurgy_reforged.integration.spartan.SpartanWeapons;
import it.hurts.metallurgy_reforged.integration.tinkers.MoltenMetals;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.misc.MiscBlocks;
import it.hurts.metallurgy_reforged.misc.MiscItems;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {

	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MetallurgyReforged.MODID);

	public static final RegistryObject<CreativeModeTab> MATERIALS = tab("materials",
			ModMetals.ADAMANTINE::getIngot, (metal, out) -> {
				for (ItemType type : ItemType.values())
					if (metal.ownsItem(type))
						out.accept(metal.getItem(type));
				if (metal.getRaw() != null)
					out.accept(metal.getRaw());
			}, out -> {
				ModItems.getExtraItems().forEach(item -> out.accept(item.get()));
				MiscItems.materials().forEach(item -> out.accept(item.get()));
			});

	public static final RegistryObject<CreativeModeTab> ORES = tab("ores",
			() -> ModMetals.ADAMANTINE.getOre().asItem(), (metal, out) -> {
				for (OreVariant variant : OreVariant.values())
					if (metal.getOre(variant) != null)
						out.accept(metal.getOre(variant).asItem());
			}, out -> MiscBlocks.ores().forEach(block -> out.accept(block.get().asItem())));

	public static final RegistryObject<CreativeModeTab> BLOCKS = tab("blocks",
			() -> ModMetals.ADAMANTINE.getBlock(BlockType.BLOCK).asItem(), (metal, out) -> {
				for (BlockType type : BlockType.values())
					if (metal.ownsBlock(type))
						out.accept(metal.getBlock(type).asItem());
				if (metal.getRawBlock() != null)
					out.accept(metal.getRawBlock().asItem());
			}, out -> {
				ModBlocks.getExtraBlocks().forEach(block -> out.accept(block.get().asItem()));
				MiscBlocks.building().forEach(block -> out.accept(block.get().asItem()));
			});

	public static final RegistryObject<CreativeModeTab> TOOLS = tab("tools",
			() -> ModMetals.ADAMANTINE.getTool(ToolType.PICKAXE), (metal, out) -> {
				for (ToolType type : ToolType.values())
					if (metal.getTool(type) != null)
						out.accept(metal.getTool(type));
			}, out -> {
				SpartanWeapons.items().forEach(item -> out.accept(item.get()));
				FarmersDelightCompat.items().forEach(item -> out.accept(item.get()));
			});

	public static final RegistryObject<CreativeModeTab> ARMOR = tab("armor",
			() -> ModMetals.ADAMANTINE.getArmor(ArmorItem.Type.CHESTPLATE), (metal, out) -> {
				for (ArmorItem.Type type : ArmorItem.Type.values())
					if (metal.getArmor(type) != null)
						out.accept(metal.getArmor(type));
			});

	public static final RegistryObject<CreativeModeTab> MACHINES = TABS.register("machines", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.metallurgy.machines"))
			.icon(() -> new ItemStack(ModMachines.ALLOYER.get()))
			.displayItems((params, output) -> {
				output.accept(ModMachines.ALLOYER.get());
				output.accept(ModMachines.CRUSHER.get());
				output.accept(ModMachines.SUBLIMATION_CHAMBER.get());
				ModMachines.fuels().forEach(fuel -> output.accept(fuel.get()));
			})
			.build());

	public static final RegistryObject<CreativeModeTab> SPECIAL = TABS.register("special", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.metallurgy.special"))
			.icon(() -> new ItemStack(MiscBlocks.VULCANITE_TNT.get()))
			.displayItems((params, output) -> {
				output.accept(MiscBlocks.VULCANITE_TNT.get());
				output.accept(MiscBlocks.PHOSPHORUS_LAMP.get());
				MiscItems.gadgets().forEach(item -> output.accept(item.get()));
				Gadgets.all().forEach(item -> output.accept(item.get()));
				output.accept(ModFluids.TAR_BUCKET.get());
				MoltenMetals.all().forEach(molten -> output.accept(molten.bucket().get()));
			})
			.build());

	private ModTabs() {}

	private static RegistryObject<CreativeModeTab> tab(String name, Supplier<Item> icon, BiConsumer<Metal, Output> filler)
	{
		return tab(name, icon, filler, out -> {});
	}

	private static RegistryObject<CreativeModeTab> tab(String name, Supplier<Item> icon, BiConsumer<Metal, Output> filler, Consumer<Output> extras)
	{
		return TABS.register(name, () -> CreativeModeTab.builder()
				.title(Component.translatable("itemGroup.metallurgy." + name))
				.icon(() -> new ItemStack(icon.get()))
				.displayItems((params, output) -> {
					for (Metal metal : ModMetals.all())
						filler.accept(metal, item -> output.accept(new ItemStack(item)));
					extras.accept(item -> output.accept(new ItemStack(item)));
				})
				.build());
	}

	@FunctionalInterface
	private interface Output {
		void accept(Item item);
	}
}
