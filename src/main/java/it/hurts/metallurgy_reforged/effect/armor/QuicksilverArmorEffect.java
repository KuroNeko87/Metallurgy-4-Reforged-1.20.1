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
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import java.util.UUID;

public class QuicksilverArmorEffect extends MetallurgyEffect {

	public QuicksilverArmorEffect()
	{
		super(ModMetals.QUICKSILVER);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	private static final UUID SPEED_UUID = UUID.fromString("91AEAB56-376B-1298-935B-2F7F68070636");
	private static final UUID STEP_UUID = UUID.fromString("91AEAB56-376B-1298-935B-2F7F68070637");

	private static int maxTicks(int level)
	{
		return Math.round(Math.max(8 * (1F - level / 4F), 0.5F) * 20);
	}

	/** Momentum: sprinting builds up speed; at full speed you step up blocks and run on water (and lava with 3+ pieces) */
	@SubscribeEvent
	public void sprint(TickEvent.PlayerTickEvent event)
	{
		Player player = event.player;
		if (event.phase == TickEvent.Phase.END)
			return;
		AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		AttributeInstance step = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
		PlayerEffectData data = PlayerEffectData.get(player);
		int level = getLevel(player);
		if (level > 0 && player.isSprinting())
		{
			int max = maxTicks(level);
			if (data.quicksilverTick < max)
			{
				data.quicksilverTick++;
				float multiplier = (2.5F * level * level + 2.5F * level) * 0.01F * Math.min((float) data.quicksilverTick / max, 1F);
				speed.removeModifier(SPEED_UUID);
				speed.addTransientModifier(new AttributeModifier(SPEED_UUID, "Quicksilver momentum", multiplier, AttributeModifier.Operation.MULTIPLY_TOTAL));
			}
			else if (step != null && step.getModifier(STEP_UUID) == null)
				step.addTransientModifier(new AttributeModifier(STEP_UUID, "Quicksilver step", 0.4, AttributeModifier.Operation.ADDITION));
		}
		else if (data.quicksilverTick > 0)
		{
			data.quicksilverTick = 0;
			speed.removeModifier(SPEED_UUID);
			if (step != null)
				step.removeModifier(STEP_UUID);
		}
		// run on water / lava at full momentum
		if (level > 0 && data.quicksilverTick >= maxTicks(level) && !player.isShiftKeyDown())
		{
			FluidState below = player.level().getFluidState(BlockPos.containing(player.getX(), player.getY() - 0.1, player.getZ()));
			boolean walkable = below.is(FluidTags.WATER) || (below.is(FluidTags.LAVA) && level > 2);
			if (walkable && player.getDeltaMovement().y < 0)
			{
				player.setDeltaMovement(player.getDeltaMovement().multiply(1, 0, 1));
				player.setOnGround(true);
				player.fallDistance = 0;
			}
		}
	}

	@SubscribeEvent
	public void cancelFireDamage(LivingAttackEvent event)
	{
		int level = getLevel(event.getEntity());
		if (level < 3 || !(event.getEntity() instanceof Player player) || !event.getSource().is(DamageTypeTags.IS_FIRE))
			return;
		if (PlayerEffectData.get(player).quicksilverTick >= maxTicks(level))
			event.setCanceled(true);
	}
}
