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
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class AtlarusWeaponEffect extends MetallurgyEffect {

	public AtlarusWeaponEffect()
	{
		super(ModMetals.ATLARUS);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.WEAPON;
	}

	private static final int RANGE = 5;

	/** Gust of Wind: right click pushes away everything around you and clears leaves and vines */
	@SubscribeEvent
	public void onRightClick(PlayerInteractEvent.RightClickItem event)
	{
		Player player = event.getEntity();
		Level level = player.level();
		if (!canBeApplied(player) || player.getCooldowns().isOnCooldown(event.getItemStack().getItem()))
			return;
		player.swing(event.getHand());
		for (Entity entity : level.getEntities(player, player.getBoundingBox().inflate(RANGE)))
		{
			Vec3 push = new Vec3(entity.getX() - player.getX(), 0.6, entity.getZ() - player.getZ()).normalize();
			if (!level.isClientSide)
			{
				entity.push(push.x * 1.5, push.y, push.z * 1.5);
				entity.hurtMarked = true;
			}
			else
				for (int i = 0; i < 4; i++)
					level.addParticle(ParticleTypes.CLOUD, entity.getRandomX(0.5), entity.getRandomY(), entity.getRandomZ(0.5), push.x, 0, push.z);
		}
		if (!level.isClientSide)
		{
			BlockPos center = player.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RANGE, -RANGE, -RANGE), center.offset(RANGE, RANGE, RANGE)))
			{
				BlockState state = level.getBlockState(pos);
				if (state.is(BlockTags.LEAVES) || state.getBlock() instanceof VineBlock)
					level.destroyBlock(pos, true, player);
			}
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.AMBIENT, 1F, 0.75F);
		}
		else
			for (int i = 0; i < 60; i++)
				level.addParticle(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.4, player.getZ(), 0.7 - Math.random() * 1.4, 0.1, 0.7 - Math.random() * 1.4);
		player.getCooldowns().addCooldown(event.getItemStack().getItem(), 40);
	}
}
