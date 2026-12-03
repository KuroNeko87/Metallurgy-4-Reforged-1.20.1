/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class OrichalcumArmorEffect extends MetallurgyEffect {

	public OrichalcumArmorEffect()
	{
		super(ModMetals.ORICHALCUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Killing a mob that was targeting you gives strength based on how many others are still after you */
	@SubscribeEvent
	public void onKill(LivingDeathEvent event)
	{
		if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || !(event.getEntity() instanceof Mob victim))
			return;
		int level = getLevel(attacker);
		if (level == 0 || victim.getTarget() != attacker)
			return;
		AABB box = new AABB(attacker.blockPosition()).inflate(2 + level * 3);
		int mobs = attacker.level().getEntitiesOfClass(Mob.class, box, mob -> mob.isAlive() && mob != victim && mob.getTarget() == attacker).size();
		if (mobs > 0)
			attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, level * 3 * 20, Math.min(mobs - 1, 5)));
	}
}
