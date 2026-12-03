/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.entity;

import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

/**
 * Pier Knight: a ghostly knight summoned by Damascus Steel armor to fight whoever hurt its owner.
 * Health 10 and damage 2 per armor piece; vanishes after 30 s without a target, or when the owner takes the armor off.
 */
public class PierKnight extends PathfinderMob {

	private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(PierKnight.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final EntityDataAccessor<Byte> THICKNESS = SynchedEntityData.defineId(PierKnight.class, EntityDataSerializers.BYTE);
	public static final EntityDataAccessor<Boolean> WIDE = SynchedEntityData.defineId(PierKnight.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> VANISH = SynchedEntityData.defineId(PierKnight.class, EntityDataSerializers.INT);

	private static final int LIFESPAN = 20 * 30;
	public static final String OWNER_PIER_KEY = "metallurgy_pier";

	private int timeUntilDeath = 20;

	public PierKnight(EntityType<? extends PierKnight> type, Level level)
	{
		super(type, level);
		xpReward = 0;
		setDropChance(EquipmentSlot.MAINHAND, 0F);
	}

	public PierKnight(Level level, LivingEntity owner, LivingEntity attacker, int thickness)
	{
		this(ModEntities.PIER_KNIGHT.get(), level);
		entityData.set(OWNER, Optional.of(owner.getUUID()));
		setThickness(thickness);
		setHealth(getMaxHealth());
		equipSword();
		setTarget(attacker);
		timeUntilDeath = LIFESPAN;
		boolean wide = false;
		for (ItemStack armor : owner.getArmorSlots())
			wide |= armor.getHoverName().getString().toLowerCase().contains("putin");
		entityData.set(WIDE, wide);
	}

	public static AttributeSupplier.Builder createAttributes()
	{
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.FOLLOW_RANGE, 32);
	}

	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		entityData.define(OWNER, Optional.empty());
		entityData.define(THICKNESS, (byte) 1);
		entityData.define(WIDE, false);
		entityData.define(VANISH, 40);
	}

	@Override
	protected void registerGoals()
	{
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
		goalSelector.addGoal(6, new FollowOwnerGoal());
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6F));
		goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
		targetSelector.addGoal(1, new DefendOwnerGoal(true));
		targetSelector.addGoal(2, new DefendOwnerGoal(false));
		targetSelector.addGoal(3, new HurtByTargetGoal(this));
	}

	private void equipSword()
	{
		Item sword = ModMetals.DAMASCUS_STEEL == null ? null : ModMetals.DAMASCUS_STEEL.getTool(ToolType.SWORD);
		if (sword != null)
			setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(sword));
	}

	public void setThickness(int thickness)
	{
		entityData.set(THICKNESS, (byte) thickness);
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(10 * thickness);
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2 * thickness);
	}

	public int getVanishTime()
	{
		return entityData.get(VANISH);
	}

	@Nullable
	public LivingEntity getOwner()
	{
		Optional<UUID> id = entityData.get(OWNER);
		if (id.isEmpty() || !(level() instanceof ServerLevel server))
			return null;
		return server.getEntity(id.get()) instanceof LivingEntity living ? living : null;
	}

	@Override
	protected boolean isImmobile()
	{
		return getVanishTime() > 0 || super.isImmobile();
	}

	@Override
	public void setTarget(@Nullable LivingEntity target)
	{
		timeUntilDeath = LIFESPAN;
		super.setTarget(target);
	}

	@Override
	public void aiStep()
	{
		super.aiStep();
		updateSwingTime();
		if (level().isClientSide)
			return;
		int vanish = getVanishTime();
		if (vanish > 0)
		{
			entityData.set(VANISH, vanish - 1);
			smoke(this, true);
			smoke(getOwner(), false);
			return;
		}
		if (getTarget() == null)
			timeUntilDeath--;
		LivingEntity owner = getOwner();
		boolean ownerWearsArmor = owner != null && MetallurgyEffect.armorLevel(owner, ModMetals.DAMASCUS_STEEL) > 0;
		if (timeUntilDeath <= 0 || !ownerWearsArmor)
			kill();
	}

	@Override
	protected void tickDeath()
	{
		deathTime++;
		if (!level().isClientSide)
		{
			smoke(this, false);
			smoke(getOwner(), true);
		}
		if (deathTime >= 40 && !level().isClientSide)
			remove(RemovalReason.KILLED);
	}

	private void smoke(@Nullable Entity entity, boolean in)
	{
		if (entity == null || !(level() instanceof ServerLevel server))
			return;
		Vec3 centre = entity.getBoundingBox().getCenter();
		for (int i = 0; i < 8; i++)
		{
			double x = entity.getX() + (random.nextDouble() - 0.5) * entity.getBbWidth();
			double y = entity.getY() + random.nextDouble() * entity.getBbHeight();
			double z = entity.getZ() + (random.nextDouble() - 0.5) * entity.getBbWidth();
			Vec3 motion = in ? centre.subtract(x, y, z).scale(0.1) : new Vec3(x, y, z).subtract(centre).scale(0.2);
			// count 0 = use the offsets as the particle velocity
			server.sendParticles(ParticleTypes.SMOKE, x, y, z, 0, motion.x, motion.y, motion.z, 1);
		}
	}

	@Override
	public void die(DamageSource source)
	{
		super.die(source);
		LivingEntity owner = getOwner();
		if (owner == null)
			return;
		owner.getPersistentData().remove(OWNER_PIER_KEY);
		if (owner instanceof Player player)
			for (ArmorItem.Type type : ArmorItem.Type.values())
				if (ModMetals.DAMASCUS_STEEL.getArmor(type) != null)
					player.getCooldowns().addCooldown(ModMetals.DAMASCUS_STEEL.getArmor(type), 200);
	}

	@Override
	public boolean removeWhenFarAway(double distance)
	{
		return false;
	}

	@Override
	protected boolean canRide(Entity vehicle)
	{
		return false;
	}

	@Override
	public boolean canBeLeashed(Player player)
	{
		return false;
	}

	@Override
	public ItemEntity spawnAtLocation(ItemStack stack, float offsetY)
	{
		return null;
	}

	@Override
	public boolean isAlliedTo(Entity other)
	{
		LivingEntity owner = getOwner();
		return other == owner || other instanceof PierKnight pier && pier.entityData.get(OWNER).equals(entityData.get(OWNER)) || super.isAlliedTo(other);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag)
	{
		super.addAdditionalSaveData(tag);
		entityData.get(OWNER).ifPresent(id -> tag.putUUID("Owner", id));
		tag.putByte("PierThickness", entityData.get(THICKNESS));
		tag.putInt("PierLifespan", timeUntilDeath);
		tag.putBoolean("WidePutin", entityData.get(WIDE));
		tag.putInt("VanishTime", getVanishTime());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag)
	{
		super.readAdditionalSaveData(tag);
		if (tag.hasUUID("Owner"))
			entityData.set(OWNER, Optional.of(tag.getUUID("Owner")));
		setThickness(Math.max(1, tag.getByte("PierThickness")));
		timeUntilDeath = tag.getInt("PierLifespan");
		entityData.set(WIDE, tag.getBoolean("WidePutin"));
		entityData.set(VANISH, tag.getInt("VanishTime"));
	}

	/** Walks back to the owner when more than 10 blocks away, teleports when more than 12 */
	private class FollowOwnerGoal extends Goal {

		private LivingEntity owner;
		private int recalc;

		FollowOwnerGoal()
		{
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse()
		{
			LivingEntity o = getOwner();
			if (o == null || getTarget() != null || o.isSpectator() || distanceToSqr(o) < 100)
				return false;
			owner = o;
			return true;
		}

		@Override
		public boolean canContinueToUse()
		{
			return !getNavigation().isDone() && distanceToSqr(owner) > 4;
		}

		@Override
		public void start()
		{
			recalc = 0;
		}

		@Override
		public void stop()
		{
			owner = null;
			getNavigation().stop();
		}

		@Override
		public void tick()
		{
			getLookControl().setLookAt(owner, 10F, getMaxHeadXRot());
			if (--recalc > 0)
				return;
			recalc = 10;
			if (distanceToSqr(owner) >= 144)
				teleportTo(owner.getX(), owner.getY(), owner.getZ());
			else
				getNavigation().moveTo(owner, 1.1);
		}
	}

	/** Attacks what hurt the owner (revenge) or what the owner attacked */
	private class DefendOwnerGoal extends TargetGoal {

		private final boolean revenge;
		private int timestamp;
		private LivingEntity candidate;

		DefendOwnerGoal(boolean revenge)
		{
			super(PierKnight.this, false);
			this.revenge = revenge;
			setFlags(EnumSet.of(Flag.TARGET));
		}

		@Override
		public boolean canUse()
		{
			LivingEntity owner = getOwner();
			if (owner == null)
				return false;
			candidate = revenge ? owner.getLastHurtByMob() : owner.getLastHurtMob();
			int time = revenge ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
			return time != timestamp && candidate != null && candidate != PierKnight.this && !isAlliedTo(candidate)
					&& canAttack(candidate, TargetingConditions.DEFAULT);
		}

		@Override
		public void start()
		{
			mob.setTarget(candidate);
			LivingEntity owner = getOwner();
			if (owner != null)
				timestamp = revenge ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
			super.start();
		}
	}
}
