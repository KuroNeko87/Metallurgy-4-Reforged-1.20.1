/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.gadget;

import it.hurts.metallurgy_reforged.config.MetallurgyConfig;
import it.hurts.metallurgy_reforged.util.EntityData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Rubracium gauntlet: wear one in each hand. Every punch costs a little food, stuns the target for a moment and
 * then hurls it where the player is looking, smashing through the blocks it hits. Punching again while the target
 * is stunned charges a stronger throw.
 */
public class GauntletItem extends PunchItem {

	private static final String DELAY = "metallurgy_punch_delay", HITS = "metallurgy_punch_hits", KNOCKBACK = "metallurgy_punch_kb",
			YAW = "metallurgy_punch_yaw", PITCH = "metallurgy_punch_pitch", NO_AI = "metallurgy_punch_noai";

	public GauntletItem(Properties properties)
	{
		super(properties, MetallurgyConfig.supplier(MetallurgyConfig.GAUNTLET_DAMAGE), MetallurgyConfig.supplier(MetallurgyConfig.GAUNTLET_SPEED));
	}

	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return MetallurgyConfig.get(MetallurgyConfig.GAUNTLET_DURABILITY);
	}

	public static boolean isWearingPair(LivingEntity entity)
	{
		return entity.getMainHandItem().getItem() instanceof GauntletItem && entity.getOffhandItem().getItem() instanceof GauntletItem;
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
	{
		InteractionHand hand = attacker.getRandom().nextBoolean() || !(attacker.getOffhandItem().getItem() instanceof GauntletItem)
				? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		attacker.getItemInHand(hand).hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return true;
	}

	/** Server side, when the player attacks with both gauntlets */
	public static void punch(Player player, LivingEntity target)
	{
		if (target.deathTime > 0)
			return;
		FoodData food = player.getFoodData();
		int HUNGER_COST = MetallurgyConfig.get(MetallurgyConfig.GAUNTLET_HUNGER) * 2;
		if (!player.getAbilities().instabuild && food.getFoodLevel() < HUNGER_COST)
		{
			player.displayClientMessage(Component.translatable("effect.metallurgy.punch_effect_tired").withStyle(ChatFormatting.DARK_RED), true);
			return;
		}
		CompoundTag data = target.getPersistentData();
		if (data.getInt(HITS) > 0 && data.getInt(DELAY) <= 0)
			return; // already flying
		data.putInt(DELAY, 5);
		data.putFloat(YAW, player.getYHeadRot());
		data.putFloat(PITCH, player.getXRot());
		if (target instanceof Mob mob && !data.contains(NO_AI))
		{
			data.putBoolean(NO_AI, mob.isNoAi());
			mob.setNoAi(true);
		}
		if (!player.getAbilities().instabuild)
		{
			float saturation = food.getSaturationLevel();
			if (saturation >= HUNGER_COST)
				food.setSaturation(saturation - HUNGER_COST);
			else
			{
				food.setSaturation(0F);
				food.setFoodLevel(Math.max(0, food.getFoodLevel() - (HUNGER_COST - (int) saturation)));
			}
		}
		if (player.level() instanceof ServerLevel level)
			level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 20, target.getBbWidth() * 0.75, target.getBbHeight() * 0.75, target.getBbWidth() * 0.75, 0);
	}

	/** Server side, every tick of every living entity that was punched */
	public static void tickPunched(LivingEntity entity)
	{
		CompoundTag data = EntityData.peek(entity);
		if (data == null || !data.contains(DELAY))
			return;
		int delay = data.getInt(DELAY);
		int hits = data.getInt(HITS);
		if (delay > 0)
		{
			// stunned: frozen in place while the punches charge up
			data.putInt(HITS, hits + 1);
			data.putInt(DELAY, delay - 1);
			entity.setDeltaMovement(Vec3.ZERO);
			entity.hurtMarked = true;
			entity.invulnerableTime = 11;
			return;
		}
		if (hits <= 0 || entity.deathTime > 0)
		{
			end(entity);
			return;
		}
		if (data.contains(NO_AI) && entity instanceof Mob mob)
		{
			mob.setNoAi(data.getBoolean(NO_AI));
			data.remove(NO_AI);
		}
		int knockback = data.getInt(KNOCKBACK) + 1;
		data.putInt(KNOCKBACK, knockback);

		float yaw = data.getFloat(YAW) * Mth.DEG_TO_RAD, pitch = data.getFloat(PITCH) * Mth.DEG_TO_RAD;
		double velocity = hits > 10 ? 2 : 1;
		Vec3 motion = new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch)).normalize().scale(velocity);
		entity.setDeltaMovement(motion);
		entity.hurtMarked = true;

		ServerLevel level = (ServerLevel) entity.level();
		if (hits > 10)
			level.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY(0.5), entity.getZ(), 20, entity.getBbWidth() * 0.75, entity.getBbHeight() * 0.75, entity.getBbWidth() * 0.75, 0);

		boolean smashed = false;
		boolean griefing = MetallurgyConfig.get(MetallurgyConfig.GAUNTLET_GRIEFING);
		AABB box = entity.getBoundingBox().inflate(0.4);
		for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ)))
		{
			BlockState state = level.getBlockState(pos);
			if (!griefing || state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(level, pos) < 0 || state.is(BlockTags.WITHER_IMMUNE))
				continue;
			level.destroyBlock(pos, true, entity);
			smashed = true;
		}
		if (smashed)
		{
			entity.invulnerableTime = 4;
			entity.hurt(level.damageSources().flyIntoWall(), MetallurgyConfig.get(MetallurgyConfig.GAUNTLET_WALL_DAMAGE).floatValue());
		}
		if (knockback > hits / 4)
			end(entity);
	}

	private static void end(LivingEntity entity)
	{
		CompoundTag data = entity.getPersistentData();
		if (data.contains(NO_AI) && entity instanceof Mob mob)
			mob.setNoAi(data.getBoolean(NO_AI));
		for (String key : new String[]{DELAY, HITS, KNOCKBACK, YAW, PITCH, NO_AI})
			data.remove(key);
	}
}
