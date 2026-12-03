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
import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.all.ShadowSteelEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.UUID;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class ShadowSteelArmorEffect extends MetallurgyEffect implements ProgressiveEffect {

	public ShadowSteelArmorEffect()
	{
		super(ModMetals.SHADOW_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final UUID SPEED_UUID = UUID.fromString("91AEAB56-376B-1298-935B-2F7F68070635");

	/**
	 * Eclipse: when hurt, in the dark you become untouchable and faster for a few seconds; in the light you burn and
	 * blind everything around you. Then a cooldown (shorter with more pieces).
	 */
	@SubscribeEvent
	public void triggerEclipse(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		int level = getLevel(entity);
		if (level == 0 || entity.level().isClientSide)
			return;
		boolean dark = ShadowSteelEffect.darkness(entity, 1) > 0.5F;
		if (entity instanceof Player player)
		{
			if (onCooldown(player))
				return;
			EffectBundle bundle = getBundle(player);
			if (bundle.isEffectInProgress())
			{
				if (bundle.getBool("dark"))
					event.setCanceled(true);
				return;
			}
			bundle.put("dark", dark);
			bundle.incrementStep(player);
		}
		if (dark)
		{
			event.setCanceled(true);
			AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
			if (entity instanceof Player && speed != null && speed.getModifier(SPEED_UUID) == null)
				speed.addTransientModifier(new AttributeModifier(SPEED_UUID, "Shadow steel eclipse", 0.2 * level, AttributeModifier.Operation.MULTIPLY_TOTAL));
			else if (!(entity instanceof Player))
				entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 3, level - 1));
			for (int i = 0; i < 20; i++)
				spawnParticle(entity, 2F);
		}
		else
		{
			for (Entity nearby : entity.level().getEntities(entity, new AABB(entity.getX() - 3, entity.getY() - 1, entity.getZ() - 3,
					entity.getX() + 3, entity.getY() + 1, entity.getZ() + 3), e -> e instanceof LivingEntity))
			{
				nearby.hurt(entity.level().damageSources().inFire(), 3 * level);
				((LivingEntity) nearby).addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 + 10 * level));
			}
		}
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (step == maxSteps)
		{
			AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
			if (speed != null)
				speed.removeModifier(SPEED_UUID);
			setArmorCooldown(player, 20 * (30 - 5 * Math.max(1, getLevel(player))));
		}
	}

	private boolean onCooldown(Player player)
	{
		ItemStack repr = getArmorRepr(player);
		return !repr.isEmpty() && player.getCooldowns().isOnCooldown(repr.getItem());
	}

	private void setArmorCooldown(Player player, int ticks)
	{
		for (ArmorItem.Type type : ArmorItem.Type.values())
			if (metal.getArmor(type) != null)
				player.getCooldowns().addCooldown(metal.getArmor(type), ticks);
	}
}
