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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CarmotWeaponEffect extends MetallurgyEffect implements ProgressiveEffect {

	public CarmotWeaponEffect()
	{
		super(ModMetals.CARMOT);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Chain attack: hits echo onto mobs of the same kind near the target */
	@SubscribeEvent
	public void chainAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getEntity() instanceof Player attacker) || attacker.level().isClientSide || !canBeApplied(attacker))
			return;
		EffectBundle data = getBundle(attacker);
		data.put("id", event.getEntity().getId());
		data.put("amount", event.getAmount());
		data.incrementStep(attacker);
	}

	@Override
	public void onStep(Level level, Player attacker, ItemStack effectStack, int maxSteps, int step)
	{
		if (level.isClientSide)
			return;
		EffectBundle data = getBundle(attacker);
		Entity attacked = level.getEntity(data.getInt("id"));
		if (!(attacked instanceof LivingEntity))
			return;
		for (Entity entity : level.getEntitiesOfClass(attacked.getClass(), attacked.getBoundingBox().inflate(2)))
		{
			if (entity == attacked)
				continue;
			entity.hurt(level.damageSources().generic(), data.getFloat("amount"));
			for (int i = 0; i < 5; i++)
				spawnParticle(entity, 1.5F);
		}
	}
}
