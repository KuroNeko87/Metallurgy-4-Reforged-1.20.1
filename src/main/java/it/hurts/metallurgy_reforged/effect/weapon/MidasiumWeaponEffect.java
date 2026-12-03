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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.List;

public class MidasiumWeaponEffect extends MetallurgyEffect {

	public MidasiumWeaponEffect()
	{
		super(ModMetals.MIDASIUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Greed: chance (higher with Looting) to multiply mob drops or turn them into gold */
	@SubscribeEvent
	public void onDrops(LivingDropsEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		int looting = event.getLootingLevel();
		if (Math.random() > (looting + 1) * 0.3F)
			return;
		List<ItemStack> equipment = new ArrayList<>();
		event.getEntity().getAllSlots().forEach(equipment::add);
		for (ItemEntity drop : event.getDrops())
			if (equipment.stream().noneMatch(eq -> eq == drop.getItem()))
				applyGreed(drop, looting);
		spawnParticle(event.getEntity().level(), event.getEntity().blockPosition(), 1F);
	}

	/** Also used by the midasium tools */
	public static void applyGreed(ItemEntity drop, int fortuneOrLooting)
	{
		drop.setItem(greed(drop.getItem(), fortuneOrLooting));
	}

	public static ItemStack greed(ItemStack stack, int fortuneOrLooting)
	{
		if (Math.random() <= 0.03 + fortuneOrLooting * 0.05)
			return new ItemStack(Items.GOLD_INGOT, stack.getCount());
		// NOTE: the 1.12.2 formula had an operator precedence bug; this is the intended "more looting, more often +2"
		float doubleChance = fortuneOrLooting / (fortuneOrLooting + 1F);
		ItemStack copy = stack.copy();
		copy.grow(Math.random() < doubleChance ? 2 : 1);
		return copy;
	}
}
