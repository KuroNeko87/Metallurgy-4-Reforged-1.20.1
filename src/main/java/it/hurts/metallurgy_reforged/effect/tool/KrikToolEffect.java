/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.tool;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class KrikToolEffect extends MetallurgyEffect {

	public KrikToolEffect()
	{
		super(ModMetals.KRIK);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.TOOL;
	}

	/** Right click: launch yourself where you are looking */
	@Override
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
		ItemStack tool = player.getItemInHand(hand);
		if (!canBeApplied(player) || player.getCooldowns().isOnCooldown(tool.getItem()))
			return;
		Vec3 vec = player.getLookAngle().scale(1.2);
		player.push(vec.x * 1.5, vec.y, vec.z * 1.5);
		player.hurtMarked = true;
		tool.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
		level.playSound(null, player.blockPosition(), SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.25F, 0.65F);
		player.getCooldowns().addCooldown(tool.getItem(), 48 + (player.onGround() ? 72 : 0));
	}
}
