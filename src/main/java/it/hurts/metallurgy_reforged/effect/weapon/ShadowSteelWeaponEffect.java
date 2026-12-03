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
import it.hurts.metallurgy_reforged.effect.all.ShadowSteelEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.UUID;

import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ShadowSteelWeaponEffect extends MetallurgyEffect implements ProgressiveEffect {

	public ShadowSteelWeaponEffect()
	{
		super(ModMetals.SHADOW_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	private static final UUID ATTACK_SPEED_UUID = UUID.fromString("91AEAB56-376B-1298-935B-2F7F68070666");

	/** Night stalker: in the dark, hits briefly boost your attack speed; in the light, hits deal extra damage */
	@SubscribeEvent
	public void onAttack(LivingHurtEvent event)
	{
		if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker) || attacker.level().isClientSide || !canBeApplied(attacker))
			return;
		float darkness = ShadowSteelEffect.darkness(attacker, 15);
		if (darkness >= 8)
		{
			if (attacker instanceof Player player)
			{
				getBundle(player).incrementStep(player);
				AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
				speed.removeModifier(ATTACK_SPEED_UUID);
				speed.addTransientModifier(new AttributeModifier(ATTACK_SPEED_UUID, "Shadow steel attack speed", Math.round(darkness) - 8, AttributeModifier.Operation.ADDITION));
				player.resetAttackStrengthTicker();
			}
		}
		else if (darkness <= 6)
			event.setAmount(event.getAmount() + (6 - darkness));
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (step == maxSteps)
			player.getAttribute(Attributes.ATTACK_SPEED).removeModifier(ATTACK_SPEED_UUID);
	}
}
