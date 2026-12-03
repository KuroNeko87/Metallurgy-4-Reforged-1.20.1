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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Deque;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class InolashiteArmorEffect extends MetallurgyEffect {

	public InolashiteArmorEffect()
	{
		super(ModMetals.INOLASHITE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Recall: sneak + jump warps you back in time (position, health and food from a few seconds ago) */
	@SubscribeEvent
	public void recordAndShow(TickEvent.PlayerTickEvent event)
	{
		Player player = event.player;
		int backtrack = getLevel(player) * 2;
		if (event.phase != TickEvent.Phase.START || backtrack == 0 || player.level().isClientSide)
			return;
		if (player.tickCount % 5 == 0)
		{
			Deque<PlayerEffectData.WarpData> queue = PlayerEffectData.get(player).inolashiteWarpData;
			while (!queue.isEmpty() && backtrack * 4 <= queue.size())
				queue.poll();
			queue.add(new PlayerEffectData.WarpData(player.blockPosition(), player.getHealth(),
					player.getFoodData().getFoodLevel(), player.getFoodData().getSaturationLevel()));
		}
		if (!onCooldown(player) && player.isShiftKeyDown() && player.tickCount % 2 == 0)
			for (double i = 0; i < Math.PI * 2; i += Math.PI / 10D)
				spawnParticle(player.level(), player.getX() + Math.sin(i), player.getY() + 2, player.getZ() + Math.cos(i), 1F);
	}

	@SubscribeEvent
	public void triggerWarp(LivingEvent.LivingJumpEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || player.level().isClientSide || !player.isShiftKeyDown() || !canBeApplied(player) || onCooldown(player))
			return;
		PlayerEffectData data = PlayerEffectData.get(player);
		PlayerEffectData.WarpData warp = data.inolashiteWarpData.peek();
		if (warp == null)
			return;
		player.teleportTo(warp.pos().getX() + 0.5, warp.pos().getY() + 0.1, warp.pos().getZ() + 0.5);
		player.setHealth(warp.health());
		player.getFoodData().setFoodLevel(warp.foodLevel());
		player.getFoodData().setSaturation(warp.saturation());
		player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 0.7F);
		for (int i = 0; i < 25; i++)
			spawnParticle(player, 1F);
		data.inolashiteWarpData.clear();
		setArmorCooldown(player, (int) (Math.pow(2, 7 - getLevel(player)) * 20));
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
