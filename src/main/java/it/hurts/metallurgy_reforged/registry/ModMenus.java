/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.registry;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.machine.AlloyerMenu;
import it.hurts.metallurgy_reforged.machine.CrusherMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {

	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MetallurgyReforged.MODID);

	public static final RegistryObject<MenuType<AlloyerMenu>> ALLOYER = MENUS.register("alloyer",
			() -> new MenuType<>(AlloyerMenu::new, FeatureFlags.VANILLA_SET));
	public static final RegistryObject<MenuType<CrusherMenu>> CRUSHER = MENUS.register("crusher",
			() -> new MenuType<>(CrusherMenu::new, FeatureFlags.VANILLA_SET));

	private ModMenus() {}
}
