/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.misc;

import it.hurts.metallurgy_reforged.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Non-metal materials and gadgets */
public final class MiscItems {

	private static final List<RegistryObject<? extends Item>> MATERIALS = new ArrayList<>();
	private static final List<RegistryObject<? extends Item>> GADGETS = new ArrayList<>();

	public static final RegistryObject<Item> SULFUR_DUST = material("sulfur_dust", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> PHOSPHORUS = material("phosphorus", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> POTASH = material("potash", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> TAR = material("tar", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> BITUMEN = material("bitumen", () -> new TooltipItem(new Item.Properties(), "tooltip.metallurgy.bitumen"));

	public static final RegistryObject<Item> POTASH_FERTILIZER = gadget("potash_fertilizer", () -> new PotashFertilizerItem(new Item.Properties()));
	public static final RegistryObject<Item> FLINT_AND_IGNATIUS = gadget("flint_and_ignatius", () -> new IgnatiusLighterItem(new Item.Properties().durability(150)));
	public static final RegistryObject<Item> FLINT_AND_VULCANITE = gadget("flint_and_vulcanite", () -> new VulcaniteLighterItem(new Item.Properties().durability(500)));

	private MiscItems() {}

	public static void init() {}

	public static List<RegistryObject<? extends Item>> materials()
	{
		return Collections.unmodifiableList(MATERIALS);
	}

	public static List<RegistryObject<? extends Item>> gadgets()
	{
		return Collections.unmodifiableList(GADGETS);
	}

	private static RegistryObject<Item> material(String name, Supplier<Item> item)
	{
		RegistryObject<Item> object = ModItems.ITEMS.register(name, item);
		MATERIALS.add(object);
		return object;
	}

	private static RegistryObject<Item> gadget(String name, Supplier<Item> item)
	{
		RegistryObject<Item> object = ModItems.ITEMS.register(name, item);
		GADGETS.add(object);
		return object;
	}

	public static class TooltipItem extends Item {

		private final String tooltip;

		public TooltipItem(Properties properties, String tooltip)
		{
			super(properties);
			this.tooltip = tooltip;
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag)
		{
			lines.add(Component.translatable(tooltip).withStyle(ChatFormatting.GRAY));
		}
	}
}
