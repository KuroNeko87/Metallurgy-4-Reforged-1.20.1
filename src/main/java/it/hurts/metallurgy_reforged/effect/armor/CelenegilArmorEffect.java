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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CelenegilArmorEffect extends MetallurgyEffect implements ProgressiveEffect {

	public CelenegilArmorEffect()
	{
		super(ModMetals.CELENEGIL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final int RADIUS = 5;

	/** Glory: after 5 hits taken, clears your effects, gives regeneration and blasts enemies away */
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

			player.removeAllEffects();
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 + 20 * level, 1));
			for (Entity enemy : enemies)
			{
				Vec3 push = new Vec3(enemy.getX() - player.getX(), 0.6, enemy.getZ() - player.getZ()).normalize();
				enemy.push(push.x * 1.5, push.y, push.z * 1.5);
				enemy.hurtMarked = true;
			}
			for (int i = 0; i < 60; i++)
				spawnParticle(player.level(), player.getX() + 0.7 - Math.random() * 1.4, player.getY() + 0.5, player.getZ() + 0.7 - Math.random() * 1.4, 4F);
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
