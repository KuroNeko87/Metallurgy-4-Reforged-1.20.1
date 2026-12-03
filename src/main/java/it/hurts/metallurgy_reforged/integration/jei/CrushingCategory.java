/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.jei;

import it.hurts.metallurgy_reforged.recipe.CrushingRecipe;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

public class CrushingCategory extends MachineCategory<CrushingRecipe> {

	public CrushingCategory(IGuiHelper gui)
	{
		super(gui, MetallurgyJeiPlugin.CRUSHING, "block.metallurgy.crusher", ModMachines.CRUSHER.get(), 100, 44, 27, 1);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, CrushingRecipe recipe, IFocusGroup focuses)
	{
		builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addIngredients(recipe.getIngredient());
		builder.addSlot(RecipeIngredientRole.OUTPUT, 61, 1).addItemStack(recipe.getResult());
	}

	@Override
	public void draw(CrushingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY)
	{
		slot(graphics, 1, 1);
		slot(graphics, 61, 1);
		arrow(graphics);
		flame(graphics, 2, 21);
		experience(graphics, recipe.getExperience(), 26, 24);
	}
}
