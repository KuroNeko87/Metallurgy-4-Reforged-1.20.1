/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.advancement.ModTriggers;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DesichalkosArmorEffect extends MetallurgyEffect {

	public DesichalkosArmorEffect()
	{
		super(ModMetals.DESICHALKOS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Void shield: after 10 s without damage, charges one absorbed hit per armor piece every 7 s */
	@SubscribeEvent
	public void charge(LivingEvent.LivingTickEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || player.level().isClientSide)
			return;
		int level = getLevel(player);
		if (level == 0)
			return;
		PlayerEffectData data = PlayerEffectData.get(player);
		if (data.desichalkosAbsorbLevel > level)
			data.desichalkosAbsorbLevel = level;
		if (data.desichalkosTimeWithoutTakingDamage < 200)
			data.desichalkosTimeWithoutTakingDamage++;
		else if (player.tickCount % 140 == 0 && data.desichalkosAbsorbLevel < level)
		{
			player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.AMBIENT, 1.5F, 1.3F);
			for (int i = 0; i < 30; i++)
				spawnParticle(player, 3F);
			data.desichalkosAbsorbLevel++;
		}
	}

	@SubscribeEvent
	public void onHurt(LivingHurtEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || player.level().isClientSide)
			return;
		PlayerEffectData data = PlayerEffectData.get(player);
		if (data.desichalkosAbsorbLevel > 0 && canBeApplied(player))
		{
			event.setCanceled(true);
			for (int i = 0; i < 30; i++)
				spawnParticle(player, 3F);
			data.desichalkosAbsorbLevel--;
			player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.AMBIENT, 1.5F, 0.3F);
			ModTriggers.fire(ModTriggers.LOYAL_FRIENDS, player);
		}
		data.desichalkosTimeWithoutTakingDamage = 0;
	}
}
