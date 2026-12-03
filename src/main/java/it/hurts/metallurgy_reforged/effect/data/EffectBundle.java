/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.data;

import it.hurts.metallurgy_reforged.network.MetallurgyNetwork;
import it.hurts.metallurgy_reforged.network.SyncBundlePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.function.Predicate;

/**
 * Port of the 1.12.2 ProgressiveDataBundle / ExtraFilledDataBundle / BlockInfoDataBundle (merged):
 * the state of a "progressive" effect, which advances one step every {@link #stepTickDelay} ticks while in progress.
 * Changes made on the server with a player are synced to that player's client.
 */
public class EffectBundle {

	public final int stepTickDelay;
	private final String key;
	private final int maxSteps;
	@Nullable
	private final Predicate<EffectBundle> inProgress;

	private int currentStep;
	private boolean paused;
	private long timestamp = -1;
	private ItemStack effectStack = ItemStack.EMPTY;
	private CompoundTag extra = new CompoundTag();
	@Nullable
	private BlockPos pos;
	@Nullable
	private BlockState state;

	/**
	 * @param inProgress custom "in progress" test, or null for the default (a step was started and not paused)
	 */
	public EffectBundle(String key, int maxSteps, int stepTickDelay, @Nullable Predicate<EffectBundle> inProgress)
	{
		this.key = key;
		this.maxSteps = maxSteps;
		this.stepTickDelay = stepTickDelay;
		this.inProgress = inProgress;
	}

	public String getKey() { return key; }

	public int getMaxSteps() { return maxSteps; }

	public int getCurrentStep() { return currentStep; }

	public long getPrevStepTime() { return timestamp; }

	public boolean isPaused() { return paused; }

	public ItemStack getEffectStack() { return effectStack; }

	public CompoundTag getExtras() { return extra; }

	@Nullable
	public BlockPos getPos() { return pos; }

	@Nullable
	public BlockState getState() { return state; }

	public boolean isEffectInProgress()
	{
		return inProgress != null ? inProgress.test(this) : currentStep > 0 && !paused;
	}

	private void sync(@Nullable Player player)
	{
		if (player instanceof ServerPlayer serverPlayer)
			MetallurgyNetwork.toPlayer(serverPlayer, new SyncBundlePacket(key, save()));
	}

	public void updateTimeStamp(Player player)
	{
		timestamp = player.level().getGameTime();
	}

	public void setCurrentStep(int step, @Nullable Player player)
	{
		currentStep = step;
		sync(player);
	}

	public void setEffectStack(ItemStack stack, @Nullable Player player)
	{
		effectStack = stack;
		sync(player);
	}

	public void setPaused(boolean paused, @Nullable Player player)
	{
		this.paused = paused;
		sync(player);
	}

	public void setBlockInfo(BlockPos pos, BlockState state)
	{
		this.pos = pos;
		this.state = state;
	}

	public void setExtras(CompoundTag extra)
	{
		this.extra = extra.copy();
	}

	public void incrementStep(@Nullable Player player)
	{
		if (player != null && currentStep == 0)
			updateTimeStamp(player);
		if (currentStep < maxSteps)
		{
			currentStep++;
			sync(player);
		}
		else
			resetProgress(player);
	}

	public void resetProgress(@Nullable Player player)
	{
		timestamp = -1;
		currentStep = 0;
		pos = null;
		sync(player);
	}

	/** Sends the current state to the client (after changing extras) */
	public void markDirty(@Nullable Player player)
	{
		sync(player);
	}

	// ------------------------------------------------------------------ extras

	public int getInt(String k) { return extra.getInt(k); }

	public float getFloat(String k) { return extra.getFloat(k); }

	public boolean getBool(String k) { return extra.getBoolean(k); }

	public void put(String k, int value) { extra.putInt(k, value); }

	public void put(String k, float value) { extra.putFloat(k, value); }

	public void put(String k, boolean value) { extra.putBoolean(k, value); }

	// ------------------------------------------------------------------ nbt

	public CompoundTag save()
	{
		CompoundTag tag = new CompoundTag();
		tag.putInt("step", currentStep);
		tag.putLong("timestamp", timestamp);
		tag.putBoolean("paused", paused);
		tag.put("extra", extra.copy());
		if (pos != null)
			tag.putLong("pos", pos.asLong());
		return tag;
	}

	public void load(CompoundTag tag)
	{
		currentStep = tag.getInt("step");
		timestamp = tag.getLong("timestamp");
		paused = tag.getBoolean("paused");
		extra = tag.getCompound("extra").copy();
		pos = tag.contains("pos") ? BlockPos.of(tag.getLong("pos")) : null;
	}
}
