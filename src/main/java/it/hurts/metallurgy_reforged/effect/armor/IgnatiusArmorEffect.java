/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class IgnatiusArmorEffect extends MetallurgyEffect implements ProgressiveEffect {

	public IgnatiusArmorEffect()
	{
		super(ModMetals.IGNATIUS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Hot-Blooded: immune to fire; lava immunity for a while (longer with more pieces, then 10 s cooldown); water hurts */
	@SubscribeEvent
	public void lavaBath(LivingAttackEvent event)
	{
		LivingEntity entity = event.getEntity();
		int level = getLevel(entity);
		if (level == 0)
			return;
		DamageSource source = event.getSource();
		boolean lava = source.is(DamageTypes.LAVA);
		if (lava && entity instanceof Player player)
		{
			if (onCooldown(player))
				return;
			EffectBundle bundle = getBundle(player);
			if (!bundle.isEffectInProgress())
				bundle.incrementStep(player.level().isClientSide ? null : player);
		}
		if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE) || lava)
		{
			if (lava && entity.tickCount % 25 == 0)
				entity.heal(event.getAmount() * (level / 6F));
			event.setCanceled(true);
		}
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		int immunitySteps = getLevel(player) * (maxSteps / 10);
		if (step >= immunitySteps)
		{
			getBundle(player).resetProgress(level.isClientSide ? null : player);
			setArmorCooldown(player, 200);
		}
	}

	@SubscribeEvent
	public void waterDamage(LivingEvent.LivingTickEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || !canBeApplied(entity) || !entity.isInWaterOrRain() || entity.hasEffect(MobEffects.FIRE_RESISTANCE))
			return;
		if (entity.tickCount % 10 == 0)
		{
			entity.hurt(waterDamage(entity), 1F);
			entity.level().playSound(null, entity.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1F);
		}
		spawnParticle(entity, 5F);
	}

	@SubscribeEvent
	public void drinkDamage(LivingEntityUseItemEvent.Finish event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || !EffectsConfig.IGNATIUS_DRINK_DAMAGE.get() || !canBeApplied(entity))
			return;
		if (event.getItem().getUseAnimation() == UseAnim.DRINK)
		{
			entity.hurt(waterDamage(entity), 2F);
			entity.level().playSound(null, entity.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1F);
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

	/** 1.12.2 WATER_DAMAGE: bypasses armor, own death message (data/metallurgy/damage_type/water_damage.json, audit PAR-007) */
	public static final ResourceKey<DamageType> WATER_DAMAGE =
			ResourceKey.create(Registries.DAMAGE_TYPE,
					new ResourceLocation("metallurgy", "water_damage"));

	private static DamageSource waterDamage(LivingEntity entity)
	{
		return new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
				.getHolderOrThrow(WATER_DAMAGE));
	}
}
