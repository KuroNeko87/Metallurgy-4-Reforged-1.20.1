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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class OrichalcumEffect extends MetallurgyEffect {

	public OrichalcumEffect()
	{
		super(ModMetals.ORICHALCUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	/** Kills repair your orichalcum gear by the victim's max health */
	@SubscribeEvent
	public void onKill(LivingDeathEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity killer) || !canBeApplied(killer))
			return;
		int repair = (int) event.getEntity().getMaxHealth();
		for (ItemStack equip : killer.getAllSlots())
		{
			if (Paragon.isMadeOf(equip, metal) && equip.isDamageableItem())
			{
				equip.setDamageValue(Math.max(0, equip.getDamageValue() - repair));
				Vec3 look = killer.getLookAngle().scale(0.5);
				for (int i = 0; i < 2; i++)
					spawnParticle(killer.level(), killer.getX() + look.x, killer.getY() + 1.1, killer.getZ() + look.z, 0.4F);
			}
		}
	}
}
