/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.all;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.item.tool.IMetalTool;
import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.Iterator;

public class AmordrineEffect extends MetallurgyEffect {

	public AmordrineEffect()
	{
		super(ModMetals.AMORDRINE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Soulbound: amordrine tools and armor stay with you when you die */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void keepOnDeath(LivingDropsEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || !isEnabled() || player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))
			return;
		Iterator<ItemEntity> it = event.getDrops().iterator();
		while (it.hasNext())
		{
			ItemStack stack = it.next().getItem();
			if (isEquipment(stack, metal))
			{
				player.getInventory().add(stack);
				it.remove();
			}
		}
	}

	@SubscribeEvent
	public void copyToRespawned(PlayerEvent.Clone event)
	{
		if (!event.isWasDeath() || !isEnabled() || event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))
			return;
		for (ItemStack stack : event.getOriginal().getInventory().items)
			if (isEquipment(stack, metal))
				event.getEntity().getInventory().add(stack.copy());
	}

	static boolean isEquipment(ItemStack stack, Metal metal)
	{
		return Paragon.isMadeOf(stack, metal) && (stack.getItem() instanceof MetalArmorItem || stack.getItem() instanceof IMetalTool);
	}
}
