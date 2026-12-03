/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.tool;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class IgnatiusToolEffect extends MetallurgyEffect {

	public IgnatiusToolEffect()
	{
		super(ModMetals.IGNATIUS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Autosmelt: chance (higher with Fortune) to smelt the drops */
	@Override
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
		if (smeltDrops(level, drops, fortune))
			for (int i = 0; i < 10; i++)
				spawnParticle(level, pos, 2F);
	}

	/** Also used by the ignatius weapons on mob drops. @return whether the drops were smelted */
	public static boolean smeltDrops(Level level, List<ItemStack> drops, int fortune)
	{
		if (Math.random() >= (fortune + 1) / 4F)
			return false;
		for (int i = 0; i < drops.size(); i++)
		{
			ItemStack drop = drops.get(i);
			ItemStack smelted = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(drop), level)
					.map(recipe -> recipe.getResultItem(level.registryAccess()).copy())
					.orElse(ItemStack.EMPTY);
			if (!smelted.isEmpty())
			{
				smelted.setCount(drop.getCount());
				drops.set(i, smelted);
			}
		}
		return true;
	}
}
