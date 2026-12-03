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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;

public class AdamantineEffect extends MetallurgyEffect {

	public AdamantineEffect()
	{
		super(ModMetals.ADAMANTINE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Inclusions: eating repairs your adamantine gear... */
	@SubscribeEvent
	public void onFinishedEating(LivingEntityUseItemEvent.Finish event)
	{
		LivingEntity entity = event.getEntity();
		FoodProperties food = event.getItem().getFoodProperties(entity);
		if (food == null || !isEnabled())
			return;
		int repair = food.getNutrition() * 2;
		boolean repaired = false;
		for (ItemStack stack : entity.getAllSlots())
			repaired |= repair(stack, repair, entity);
		if (entity instanceof Player player)
		{
			Inventory inventory = player.getInventory();
			for (int i = 0; i < inventory.items.size(); i++)
				if (i != inventory.selected)
					repaired |= repair(inventory.items.get(i), repair, entity);
		}
		if (repaired && entity.level().isClientSide)
			entity.level().playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.5F, 3F, false);
	}

	private boolean repair(ItemStack stack, int amount, LivingEntity entity)
	{
		if (stack.getDamageValue() <= 0 || !Paragon.isMadeOf(stack, metal))
			return false;
		if (!entity.level().isClientSide)
			stack.setDamageValue(Math.max(stack.getDamageValue() - amount, 0));
		return true;
	}

	/** ...but being hungry slowly damages them */
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
	{
		if (level.isClientSide || !(entity instanceof Player player))
			return;
		float food = player.getFoodData().getFoodLevel() / 20F;
		if (food >= 0.85F)
			return;
		int wait = (1 + Mth.floor(8 * food)) * 20;
		if (player.tickCount % wait == 0)
		{
			stack.hurtAndBreak(2, player, p -> { });
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PAINTING_BREAK, SoundSource.PLAYERS, 0.3F, 0.8F);
			for (int i = 0; i < 5; i++)
				spawnParticle(player, 1F);
		}
	}
}
