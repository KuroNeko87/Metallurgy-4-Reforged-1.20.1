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
import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import it.hurts.metallurgy_reforged.material.ModMetals;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class VulcaniteArmorEffect extends MetallurgyEffect implements ProgressiveEffect {

	public VulcaniteArmorEffect()
	{
		super(ModMetals.VULCANITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final int RADIUS = 5;

	/** Eruption: after 5 hits taken, everything around you explodes */
	@SubscribeEvent
	public void onPlayerHurt(LivingHurtEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || player.level().isClientSide)
			return;
		int level = getLevel(player);
		if (level == 0)
			return;
		EffectBundle data = getBundle(player);
		int hits = data.getInt("hits");
		if (hits > 4)
		{
			List<Entity> enemies = player.level().getEntities(player, new AABB(player.getX() - RADIUS, player.getY() - 1, player.getZ() - RADIUS,
					player.getX() + RADIUS, player.getY() + 1, player.getZ() + RADIUS));

			for (Entity enemy : enemies)
			{
				player.level().explode(player, enemy.getX(), enemy.getY() + 1.1, enemy.getZ(), 0.7F + level * 0.1F, level > 2, Level.ExplosionInteraction.NONE);
				for (int i = 0; i < 10; i++)
					spawnParticle(enemy, 2.5F);
			}
			if (level > 2)
				player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200));
			data.put("hits", 0);
			ModTriggers.fire(ModTriggers.LOYAL_FRIENDS, player);
		}
		else
		{
			data.put("hits", hits + 1);
			data.put("inactive", false);
		}
		data.markDirty(player);
	}

	/** The hit counter resets after a few seconds without being hit */
	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		EffectBundle bundle = getBundle(player);
		if (step == 1 && !bundle.getBool("inactive"))
			bundle.put("inactive", true);
		if (step == 3 && bundle.getBool("inactive"))
			bundle.put("hits", 0);
	}
}
