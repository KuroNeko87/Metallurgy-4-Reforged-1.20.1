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
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.all.HaderothEffect;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class HaderothWeaponEffect extends MetallurgyEffect {

	public HaderothWeaponEffect()
	{
		super(ModMetals.HADEROTH);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	/** Apex: killing the same mob type over and over builds up bonus damage against it (+1 per kill) */
	@SubscribeEvent
	public void onKill(LivingDeathEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity killer) || !canBeApplied(killer))
			return;
		ItemStack weapon = killer.getMainHandItem();
		if (rebornRequired() && !HaderothEffect.isReborn(weapon))
			return;
		CompoundTag tag = weapon.getOrCreateTag();
		String type = EntityType.getKey(event.getEntity().getType()).toString();
		if (type.equals(tag.getString("killed_type")))
			tag.putInt("kill_count", tag.getInt("kill_count") + 1);
		else
		{
			tag.putInt("kill_count", 1);
			tag.putString("killed_type", type);
		}
	}

	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || !canBeApplied(attacker))
			return;
		CompoundTag tag = attacker.getMainHandItem().getTag();
		if (tag == null)
			return;
		int kills = tag.getInt("kill_count");
		String type = EntityType.getKey(event.getEntity().getType()).toString();
		if (kills > 0 && type.equals(tag.getString("killed_type")))
		{
			// same cap as 1.12.2: the boosted hit deals at most 12 damage
			event.setAmount(Math.min(event.getAmount() + kills, 12F));
			for (int i = 0; i < 15; i++)
				spawnParticle(event.getEntity(), 2F);
		}
	}

	private boolean rebornRequired()
	{
		MetallurgyEffect all = MetallurgyEffects.get(metal, EffectCategory.ALL);
		return all != null && all.isEnabled();
	}
}
