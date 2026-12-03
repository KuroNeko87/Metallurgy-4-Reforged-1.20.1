/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.hoe;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class AtlarusHoeEffect extends MetallurgyEffect {

	public AtlarusHoeEffect()
	{
		super(ModMetals.ATLARUS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.HOE;
	}

	private static final int MAX_RANGE = 5;

	/** Wind Scythe: right click sends out a ring of wind that cuts grass, flowers and crops around you */
	@SubscribeEvent
	public void onRightClick(PlayerInteractEvent.RightClickItem event)
	{
		Player player = event.getEntity();
		if (!canBeApplied(player))
			return;
		CompoundTag tag = event.getItemStack().getOrCreateTag();
		if (tag.contains("range"))
			return;
		tag.putInt("range", 0);
		tag.put("startPos", NbtUtils.writeBlockPos(player.blockPosition()));
		player.swing(event.getHand());
		player.getCooldowns().addCooldown(event.getItemStack().getItem(), 30);
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event)
	{
		Player player = event.player;
		Level level = player.level();
		if (event.phase != TickEvent.Phase.END || level.getGameTime() % 4 != 0 || !canBeApplied(player))
			return;
		ItemStack stack = player.getMainHandItem();
		CompoundTag tag = stack.getTag();
		if (tag == null || !tag.contains("range"))
			return;
		BlockPos start = NbtUtils.readBlockPos(tag.getCompound("startPos"));
		int range = tag.getInt("range");
		int destroyed = 0;
		for (int x = -range; x <= range; x++)
			for (int y = -MAX_RANGE; y <= MAX_RANGE; y++)
				for (int z = -range; z <= range; z++)
				{
					if (Math.abs(x) != range && Math.abs(z) != range)
						continue;
					BlockPos pos = start.offset(x, y, z);
					if (!level.isClientSide)
					{
						if (level.getBlockState(pos).getBlock() instanceof BushBlock)
						{
							level.destroyBlock(pos, true, player);
							destroyed++;
						}
					}
					else if (y == particleY(level, pos.getX(), start.getY(), pos.getZ()))
					{
						for (int i = 0; i < 5; i++)
							level.addParticle(ParticleTypes.CLOUD, pos.getX() + Math.random(), pos.getY(), pos.getZ() + Math.random(),
									Mth.clamp(pos.getX() - start.getX(), -1, 1) * 0.1, 0.7, Mth.clamp(pos.getZ() - start.getZ(), -1, 1) * 0.1);
					}
				}
		if (destroyed > 0)
			stack.hurtAndBreak(Math.round(destroyed * 0.5F), player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		level.playSound(null, start.getX(), start.getY(), start.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.AMBIENT, 1.4F, 1F - ((float) range / MAX_RANGE) * 0.3F);
		if (range < MAX_RANGE)
			tag.putInt("range", range + 1);
		else
		{
			tag.remove("range");
			tag.remove("startPos");
		}
	}

	private static int particleY(Level level, int x, int y, int z)
	{
		for (int searchY = 0; searchY < MAX_RANGE; searchY++)
			if (!level.getBlockState(new BlockPos(x, y + searchY, z)).canOcclude())
				return searchY;
		return 0;
	}

	@SubscribeEvent
	public void onEquip(LivingEquipmentChangeEvent event)
	{
		ItemStack to = event.getTo();
		if (to.getItem() == metal.getTool(ToolType.HOE) && event.getFrom().getItem() != to.getItem() && to.getTag() != null)
			to.getTag().remove("range");
	}
}
