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
import it.hurts.metallurgy_reforged.util.EntityData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SanguiniteArmorEffect extends MetallurgyEffect {

	public SanguiniteArmorEffect()
	{
		super(ModMetals.SANGUINITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final String STATE = "metallurgy_corpse_state";
	private static final String TIMER = "metallurgy_corpse_timer";

	/**
	 * Necromastery: mobs you kill rise again at 40% health after 2 seconds and drop double loot on their second death.
	 * NOTE: 1.12.2 replayed the death animation backwards using internals that 1.20.1 no longer exposes; the corpse
	 * now lies still (no AI) with particles instead.
	 */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void raise(LivingDeathEvent event)
	{
		if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide || event.isCanceled())
			return;
		if (!(event.getSource().getEntity() instanceof Player killer) || getLevel(killer) == 0)
			return;
		CompoundTag data = mob.getPersistentData();
		if (data.getInt(STATE) != 0)
			return;
		event.setCanceled(true);
		mob.setHealth(1F);
		mob.setNoAi(true);
		mob.setInvulnerable(true);
		data.putInt(STATE, 1);
		data.putInt(TIMER, 40);
		mob.level().playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.HOSTILE, 0.6F, 0.6F);
	}

	@SubscribeEvent
	public void corpseTick(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		CompoundTag data = EntityData.peek(entity);
		if (data == null || entity.level().isClientSide || data.getInt(STATE) != 1 || !(entity instanceof Mob mob))
			return;
		int timer = data.getInt(TIMER) - 1;
		data.putInt(TIMER, timer);
		spawnParticle(mob, 2F);
		if (timer <= 0)
		{
			mob.setNoAi(false);
			mob.setInvulnerable(false);
			mob.setHealth(mob.getMaxHealth() * 0.4F);
			data.putInt(STATE, 2);
			for (int i = 0; i < 20; i++)
				spawnParticle(mob, 3F);
		}
	}

	@SubscribeEvent
	public void doubleLoot(LivingDropsEvent event)
	{
		if (event.getEntity().getPersistentData().getInt(STATE) != 2)
			return;
		List<ItemEntity> extra = new ArrayList<>();
		for (ItemEntity drop : event.getDrops())
			extra.add(new ItemEntity(drop.level(), drop.getX(), drop.getY(), drop.getZ(), drop.getItem().copy()));
		event.getDrops().addAll(extra);
	}
}
