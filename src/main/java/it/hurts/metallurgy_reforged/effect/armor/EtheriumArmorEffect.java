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
import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class EtheriumArmorEffect extends MetallurgyEffect implements ProgressiveEffect {

	public EtheriumArmorEffect()
	{
		super(ModMetals.ETHERIUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Ethereal: sneak against a wall to walk through blocks for a while (15 s max, 20 s cooldown) */
	@SubscribeEvent
	public void phase(LivingEvent.LivingTickEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || !player.isShiftKeyDown() || !canBeApplied(player) || onCooldown(player))
			return;
		EffectBundle bundle = getBundle(player);
		AABB box = player.getBoundingBox().inflate(0.1, 0, 0.1);
		if (player.level().getBlockCollisions(player, box).iterator().hasNext())
		{
			if (!bundle.isEffectInProgress())
				bundle.setPaused(false, player.level().isClientSide ? null : player);
			if (!bundle.isEffectInProgress())
				bundle.incrementStep(player.level().isClientSide ? null : player);
			player.noPhysics = true;
			Vec3 motion = player.getDeltaMovement();
			player.setDeltaMovement(motion.x, 0, motion.z);
		}
		else if (!bundle.isPaused())
			bundle.setPaused(true, player.level().isClientSide ? null : player);

		// blacklisted blocks push you out
		List<? extends String> blacklist = EffectsConfig.ETHERIUM_BLACKLIST.get();
		BlockPos.betweenClosedStream(BlockPos.containing(box.minX, player.getY(), box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))
				.forEach(pos -> {
					String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(player.level().getBlockState(pos).getBlock()));
					if (blacklist.contains(id) && box.intersects(new AABB(pos)))
					{
						Vec3 away = player.position().subtract(Vec3.atCenterOf(pos)).normalize().scale(0.1);
						player.setDeltaMovement(player.getDeltaMovement().add(away.x, 0, away.z));
						player.hurtMarked = true;
					}
				});
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (step == maxSteps)
		{
			player.noPhysics = false;
			setArmorCooldown(player, 400);
		}
	}

	/** Client: thick fog while inside blocks */
	public boolean isPhasing(Player player)
	{
		return player.isShiftKeyDown() && canBeApplied(player) && player.level().getBlockCollisions(player, player.getBoundingBox()).iterator().hasNext();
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
