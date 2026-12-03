/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.weapon;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.effect.tool.IgnatiusToolEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.List;

public class IgnatiusWeaponEffect extends MetallurgyEffect {

	public IgnatiusWeaponEffect()
	{
		super(ModMetals.IGNATIUS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Mobs killed sometimes drop their loot already cooked/smelted (more often with Looting) */
	@SubscribeEvent
	public void smeltLoot(LivingDropsEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity killer) || !canBeApplied(killer))
			return;
		List<ItemEntity> entities = new ArrayList<>(event.getDrops());
		List<ItemStack> stacks = new ArrayList<>();
		entities.forEach(e -> stacks.add(e.getItem()));
		if (IgnatiusToolEffect.smeltDrops(event.getEntity().level(), stacks, event.getLootingLevel()))
		{
			for (int i = 0; i < entities.size(); i++)
				entities.get(i).setItem(stacks.get(i));
			for (int i = 0; i < 15; i++)
				spawnParticle(event.getEntity().level(), event.getEntity().blockPosition(), 2F);
		}
	}
}
