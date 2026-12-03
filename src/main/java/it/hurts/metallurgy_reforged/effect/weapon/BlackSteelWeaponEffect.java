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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class BlackSteelWeaponEffect extends MetallurgyEffect {

	public BlackSteelWeaponEffect()
	{
		super(ModMetals.BLACK_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Mountain: holding the weapon absorbs a quarter of the damage you take, damaging the weapon instead */
	@SubscribeEvent
	public void onHurt(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (!canBeApplied(entity))
			return;
		float absorbed = event.getAmount() * 0.25F;
		entity.getMainHandItem().hurtAndBreak((int) (absorbed * 2), entity, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		event.setAmount(event.getAmount() - absorbed);
		if (!entity.level().isClientSide)
		{
			entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7F, 0.7F);
			for (int i = 0; i < 10; i++)
				spawnParticle(entity, 3F);
		}
	}
}
