/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.jei;

import it.hurts.metallurgy_reforged.recipe.AlloyingRecipe;
import it.hurts.metallurgy_reforged.registry.ModMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;
import java.util.List;

public class AlloyingCategory extends MachineCategory<AlloyingRecipe> {

	public AlloyingCategory(IGuiHelper gui)
	{
		super(gui, MetallurgyJeiPlugin.ALLOYING, "block.metallurgy.alloyer", ModMachines.ALLOYER.get(), 116, 44);
	}

	private static List<ItemStack> stacks(Ingredient ingredient, int count)
	{
		return Arrays.stream(ingredient.getItems()).map(stack -> stack.copyWithCount(count)).toList();
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, AlloyingRecipe recipe, IFocusGroup focuses)
	{
		builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addItemStacks(stacks(recipe.getFirst(), recipe.getFirstCount()));
		builder.addSlot(RecipeIngredientRole.INPUT, 23, 1).addItemStacks(stacks(recipe.getSecond(), recipe.getSecondCount()));
		builder.addSlot(RecipeIngredientRole.OUTPUT, 81, 1).addItemStack(recipe.getResult());
	}

	@Override
	public void draw(AlloyingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY)
	{
		slot(graphics, 1, 1);
		slot(graphics, 23, 1);
		slot(graphics, 81, 1);
		arrow(graphics, 49, 1);
		flame(graphics, 13, 21);
		experience(graphics, recipe.getExperience(), 46, 24);
	}
}
