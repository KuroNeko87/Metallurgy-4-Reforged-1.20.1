/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.client;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.effect.tool.ElectrumToolEffect;
import it.hurts.metallurgy_reforged.effect.weapon.CelenegilWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.ElectrumWeaponEffect;
import it.hurts.metallurgy_reforged.entity.ModEntities;
import it.hurts.metallurgy_reforged.fluid.ModFluids;
import it.hurts.metallurgy_reforged.gadget.ElectrumMagnetItem;
import it.hurts.metallurgy_reforged.gadget.Gadgets;
import it.hurts.metallurgy_reforged.gadget.OreDetectorItem;
import it.hurts.metallurgy_reforged.integration.tinkers.MoltenMetals;
import it.hurts.metallurgy_reforged.item.MetalTooltips;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.machine.MachineTickers;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.registry.ModBlockEntities;
import it.hurts.metallurgy_reforged.registry.ModMenus;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.minecraftforge.client.model.DynamicFluidContainerModel;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

	private ClientSetup() {}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event)
	{
		MachineTickers.clientMachine = MachineClient::tickMachine;
		MachineTickers.clientChamber = MachineClient::tickChamber;
		MetalTooltips.SHIFT_DOWN = Screen::hasShiftDown;
		MetalTooltips.CONTROL_DOWN = Screen::hasControlDown;
		event.enqueueWork(() -> {
			MenuScreens.register(ModMenus.ALLOYER.get(), AlloyerScreen::new);
			MenuScreens.register(ModMenus.CRUSHER.get(), CrusherScreen::new);
			registerActiveModels();
			registerGadgetModels();
		});
	}

	/** "active" item model predicate (port of the 1.12.2 setupModelOverrides): toggled tools and paragon tartarite */
	private static void registerActiveModels()
	{
		ResourceLocation active = MetallurgyReforged.id("active");
		for (ToolType type : ToolType.values())
		{
			Item celenegil = ModMetals.CELENEGIL.getTool(type);
			if (celenegil != null)
				ItemProperties.register(celenegil, active, (stack, level, entity, seed) -> flag(stack, CelenegilWeaponEffect.GLORY));
			Item electrum = ModMetals.ELECTRUM.getTool(type);
			if (electrum != null)
				ItemProperties.register(electrum, active, (stack, level, entity, seed) ->
						Math.max(flag(stack, ElectrumToolEffect.VOLTAGE), flag(stack, ElectrumWeaponEffect.MAGNET)));
			Item tartarite = ModMetals.TARTARITE.getTool(type);
			if (tartarite != null)
				ItemProperties.register(tartarite, active, (stack, level, entity, seed) -> Paragon.get(stack) != null ? 1F : 0F);
		}
	}

	private static void registerGadgetModels()
	{
		ResourceLocation blocking = new ResourceLocation("blocking");
		for (var shield : List.of(Gadgets.ZINC_BUCKLER, Gadgets.VULCANITE_BUCKLER, Gadgets.ORICHALCUM_BUCKLER, Gadgets.LEMURITE_SHIELD, Gadgets.CERUCLASE_SHIELD))
			ItemProperties.register(shield.get(), blocking, (stack, level, entity, seed) ->
					entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1F : 0F);
		ItemProperties.register(Gadgets.ELECTRUM_MAGNET.get(), MetallurgyReforged.id("active"), (stack, level, entity, seed) ->
				ElectrumMagnetItem.getStatus(stack) > 0 ? 1F : 0F);
	}

	private static float flag(ItemStack stack, String key)
	{
		return stack.hasTag() && stack.getTag().getBoolean(key) ? 1F : 0F;
	}

	/** Tints the fluid layer of the tar bucket (forge:fluid_container model) with the fluid colour */
	@SubscribeEvent
	public static void onItemColors(RegisterColorHandlersEvent.Item event)
	{
		event.register(new DynamicFluidContainerModel.Colors(), ModFluids.TAR_BUCKET.get());
		for (var molten : MoltenMetals.all())
			event.register(new DynamicFluidContainerModel.Colors(), molten.bucket().get());
		// metal detector LEDs: colour of the tuned metal, blinking (inverted) while that ore is detected
		event.register((stack, tint) -> {
			List<Metal> metals = OreDetectorItem.getMetals(stack);
			if (tint < 0 || tint >= metals.size())
				return 0xFF404040;
			int color = metals.get(tint).getStats().color() & 0xFFFFFF;
			var level = Minecraft.getInstance().level;
			if (GadgetClientEvents.isLedLit(tint) && level != null && level.getGameTime() % 10 > 4)
				color ^= 0xFFFFFF;
			return 0xFF000000 | color;
		}, Gadgets.ORE_DETECTOR.get());
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event)
	{
		event.registerEntityRenderer(ModEntities.VULCANITE_TNT.get(), VulcaniteTntRenderer::new);
		event.registerEntityRenderer(ModEntities.PIER_KNIGHT.get(), PierKnightRenderer::new);
		event.registerBlockEntityRenderer(ModBlockEntities.SUBLIMATION_CHAMBER.get(), SublimationChamberRenderer::new);
	}

	/** Machine recipes are not in the vanilla recipe book: avoids "Unknown recipe category" log spam */
	@SubscribeEvent
	public static void onRecipeBook(RegisterRecipeBookCategoriesEvent event)
	{
		event.registerRecipeCategoryFinder(ModRecipes.ALLOYING.get(), recipe -> RecipeBookCategories.UNKNOWN);
		event.registerRecipeCategoryFinder(ModRecipes.CRUSHING.get(), recipe -> RecipeBookCategories.UNKNOWN);
		event.registerRecipeCategoryFinder(ModRecipes.SUBLIMATION.get(), recipe -> RecipeBookCategories.UNKNOWN);
	}
}
