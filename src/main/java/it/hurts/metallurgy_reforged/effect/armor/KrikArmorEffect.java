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
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

public class KrikArmorEffect extends MetallurgyEffect {

	public KrikArmorEffect()
	{
		super(ModMetals.KRIK);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final int STEP = 255 / 27;

	/** Full set: hover at an altitude level you choose with the Krik keys (up/down arrows by default); no fall damage */
	@SubscribeEvent
	public void hover(TickEvent.PlayerTickEvent event)
	{
		Player player = event.player;
		if (event.phase != TickEvent.Phase.END || getLevel(player) < 4)
			return;
		PlayerEffectData data = PlayerEffectData.get(player);
		int maxLevel = maxLevel(player);
		if (data.krikHeight > maxLevel)
			data.krikHeight = maxLevel;
		double target = data.krikHeight * STEP;
		Vec3 motion = player.getDeltaMovement();
		if (player.getY() < target)
			player.setDeltaMovement(motion.x, 0.4, motion.z);
		else if (Math.round(player.getY()) == (long) target)
			player.setDeltaMovement(motion.x, 0, motion.z);
	}

	@SubscribeEvent
	public void cancelFall(LivingFallEvent event)
	{
		if (event.getEntity() instanceof Player && getLevel(event.getEntity()) == 4)
			event.setCanceled(true);
	}

	public static boolean isActive(Player player)
	{
		MetallurgyEffect effect = MetallurgyEffects.get(ModMetals.KRIK, EffectCategory.ARMOR);
		return effect != null && effect.getLevel(player) >= 4;
	}

	/** Max altitude level = number of empty main inventory slots (same as 1.12.2) */
	public static int maxLevel(Player player)
	{
		int count = 0;
		for (int i = 9; i < 36; i++)
			if (player.getInventory().getItem(i).isEmpty())
				count++;
		return count;
	}
}
