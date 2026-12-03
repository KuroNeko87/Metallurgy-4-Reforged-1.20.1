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
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.effect.ProgressiveEffect;
import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class PrometheumArmorEffect extends MetallurgyEffect implements ProgressiveEffect {

	public PrometheumArmorEffect()
	{
		super(ModMetals.PROMETHEUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Growth: sneaking up and down makes nearby plants grow (costs armor durability) */
	@SubscribeEvent
	public void startGrowth(TickEvent.PlayerTickEvent event)
	{
		Player player = event.player;
		if (event.phase != TickEvent.Phase.START || player.level().isClientSide || !canBeApplied(player))
			return;
		EffectBundle bundle = getBundle(player);
		if (!bundle.isEffectInProgress() && player.isShiftKeyDown() && !onCooldown(player))
		{
			bundle.put("sneaking", true);
			bundle.incrementStep(player);
		}
	}

	@Override
	public void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step)
	{
		if (level.isClientSide)
			return;
		EffectBundle bundle = getBundle(player);
		boolean sneaking = bundle.getBool("sneaking");
		if (step % 2 != 0)
			bundle.put("sneaking", player.isShiftKeyDown());
		else if (player.isShiftKeyDown() != sneaking)
		{
			List<BlockPos> growables = new ArrayList<>();
			BlockPos.betweenClosed(player.blockPosition().offset(-3, -1, -3), player.blockPosition().offset(3, 1, 3)).forEach(pos -> {
				if (level.getBlockState(pos).getBlock() instanceof BonemealableBlock)
					growables.add(pos.immutable());
			});
			Collections.shuffle(growables);
			boolean grassDone = false;
			for (BlockPos pos : growables)
			{
				boolean isGrass = level.getBlockState(pos).is(Blocks.GRASS_BLOCK);
				if (Math.random() < getLevel(player) * 0.25F * 0.75F && (!grassDone || !isGrass))
				{
					if (BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, pos, player))
					{
						level.levelEvent(1505, pos, 0);
						for (ItemStack armor : player.getArmorSlots())
							if (Paragon.isMadeOf(armor, metal))
								armor.hurtAndBreak(2, player, p -> { });
					}
					if (isGrass)
						grassDone = true;
				}
			}
		}
		if (step == maxSteps)
			setArmorCooldown(player, 180);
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
