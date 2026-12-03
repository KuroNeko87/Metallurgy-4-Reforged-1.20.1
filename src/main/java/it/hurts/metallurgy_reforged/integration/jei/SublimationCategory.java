/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.jei;

import it.hurts.metallurgy_reforged.recipe.SublimationRecipe;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

/** Sublimation chamber: an input that becomes an area potion effect */
public class SublimationCategory extends MachineCategory<SublimationRecipe> {

	public SublimationCategory(IGuiHelper gui)
	{
		super(gui, MetallurgyJeiPlugin.SUBLIMATION, "block.metallurgy.sublimation_chamber", ModMachines.SUBLIMATION_CHAMBER.get(), 150, 44, 22, 1);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, SublimationRecipe recipe, IFocusGroup focuses)
	{
		builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addItemStacks(
				Arrays.stream(recipe.getIngredient().getItems()).map(stack -> stack.copyWithCount(recipe.getCount())).toList());
		builder.addSlot(RecipeIngredientRole.CATALYST, 1, 23).addItemStack(new ItemStack(ModMachines.SUBLIMATION_CHAMBER.get()));
	}

	@Override
	public void draw(SublimationRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY)
	{
		slot(graphics, 1, 1);
		arrow(graphics);
		Component effect = Component.translatable(recipe.getEffect().getDescriptionId());
		if (recipe.getAmplifier() > 0)
			effect = Component.translatable("potion.withAmplifier", effect, Component.translatable("potion.potency." + recipe.getAmplifier()));
		text(graphics, Component.translatable("gui.jei_compat.sublimation_effect_name").append(": ").append(effect), 50, 2);
		text(graphics, Component.translatable("gui.jei_compat.sublimation_effect_duration").append(": " + recipe.getDuration() / 20 + " ")
				.append(Component.translatable("gui.jei_compat.sublimation_chamber.seconds")), 50, 14);
	}

	/** The chamber does not use the fueled machine timing, so no processing-time tooltip */
	@Override
	public void getTooltip(ITooltipBuilder tooltip, SublimationRecipe recipe, IRecipeSlotsView slots, double mouseX, double mouseY)
	{
	}
}
