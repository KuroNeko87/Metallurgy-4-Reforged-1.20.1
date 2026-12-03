/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.data;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.network.KrikSyncPacket;
import it.hurts.metallurgy_reforged.network.MetallurgyNetwork;
import it.hurts.metallurgy_reforged.network.ServerSettingsPacket;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Per-player effect state (port of the 1.12.2 PlayerEffectData capability).
 */
public class PlayerEffectData {

	public static final Capability<PlayerEffectData> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
	private static final ResourceLocation ID = MetallurgyReforged.id("effect_data");

	public final Map<String, EffectBundle> bundles = new HashMap<>();

	public int amordrineJumps;
	public int desichalkosAbsorbLevel;
	public int desichalkosTimeWithoutTakingDamage = 200;
	public int krikHeight;
	public int quicksilverTick;
	/** Inolashite armor: recent positions to warp back to */
	public final Deque<WarpData> inolashiteWarpData = new ArrayDeque<>();

	public PlayerEffectData()
	{
		add(new EffectBundle("carmot_tool", 3, 11, b -> b.getCurrentStep() > 0 && !b.isPaused() && b.getPos() != null));
		add(new EffectBundle("carmot_weapon", 3, 10, b -> b.getCurrentStep() > 0));
		// NOTE: in 1.12.2 the celenegil/vulcanite armor bundles tested an "active" flag that was never set, so the
		// hit counter never reset; here they run while hits are counted, as intended
		add(new EffectBundle("celenegil_armor", 3, 10, b -> b.getInt("hits") > 0));
		add(new EffectBundle("celenegil_tool", 3, 10, b -> b.getInt("broken_blocks") != 0));
		add(new EffectBundle("etherium_armor", 30, 10, null));
		add(new EffectBundle("ignatius_armor", 40, 10, null));
		add(new EffectBundle("inolashite_weapon", 1, 10, null));
		add(new EffectBundle("inolashite_armor", 1, 10, b -> b.getCurrentStep() > 0));
		add(new EffectBundle("mithril_weapon", 1, 20, null));
		add(new EffectBundle("prometheum_armor", 4, 10, b -> b.getCurrentStep() > 0));
		add(new EffectBundle("quicksilver_weapon", 11, 1, b -> b.getCurrentStep() > 0));
		add(new EffectBundle("shadow_steel_armor", 5, 20, b -> b.getCurrentStep() > 0));
		add(new EffectBundle("shadow_steel_weapon", 2, 20, null));
		add(new EffectBundle("vulcanite_weapon", 6, 20, null));
		add(new EffectBundle("vulcanite_armor", 3, 10, b -> b.getInt("hits") > 0));
	}

	private void add(EffectBundle bundle)
	{
		bundles.put(bundle.getKey(), bundle);
	}

	public EffectBundle bundle(String key)
	{
		return bundles.get(key);
	}

	/** @return the player's data (a detached empty instance if the capability is missing) */
	public static PlayerEffectData get(Player player)
	{
		return player.getCapability(CAPABILITY).orElseGet(PlayerEffectData::new);
	}

	public CompoundTag save()
	{
		CompoundTag tag = new CompoundTag();
		bundles.forEach((key, bundle) -> tag.put(key, bundle.save()));
		tag.putInt("krik_height", krikHeight);
		tag.putInt("desichalkos_absorb", desichalkosAbsorbLevel);
		return tag;
	}

	public void load(CompoundTag tag)
	{
		bundles.forEach((key, bundle) -> {
			if (tag.contains(key))
				bundle.load(tag.getCompound(key));
		});
		krikHeight = tag.getInt("krik_height");
		desichalkosAbsorbLevel = tag.getInt("desichalkos_absorb");
	}

	public record WarpData(BlockPos pos, float health, int foodLevel, float saturation) {}

	// ------------------------------------------------------------------ registration

	@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static final class Registration {

		@SubscribeEvent
		public static void register(RegisterCapabilitiesEvent event)
		{
			event.register(PlayerEffectData.class);
		}
	}

	@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID)
	public static final class Attacher {

		@SubscribeEvent
		public static void attach(AttachCapabilitiesEvent<Entity> event)
		{
			if (!(event.getObject() instanceof Player))
				return;
			PlayerEffectData data = new PlayerEffectData();
			LazyOptional<PlayerEffectData> optional = LazyOptional.of(() -> data);
			event.addListener(optional::invalidate);  // audit API-001
			event.addCapability(ID, new ICapabilitySerializable<CompoundTag>() {
				@Override
				public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
				{
					return CAPABILITY.orEmpty(cap, optional);
				}

				@Override
				public CompoundTag serializeNBT()
				{
					return data.save();
				}

				@Override
				public void deserializeNBT(CompoundTag nbt)
				{
					data.load(nbt);
				}
			});
		}

		/**
		 * Keeps the Krik altitude level across death and End-portal returns (audit PER-003; 1.12.2 reset it on
		 * death). Timed effect state is not copied, it starts fresh like in 1.12.2.
		 */
		@SubscribeEvent
		public static void clone(PlayerEvent.Clone event)
		{
			Player original = event.getOriginal();
			original.reviveCaps();
			int height = get(original).krikHeight;
			original.invalidateCaps();
			get(event.getEntity()).krikHeight = height;
		}

		@SubscribeEvent
		public static void login(PlayerEvent.PlayerLoggedInEvent event)
		{
			sync(event.getEntity());
			if (event.getEntity() instanceof ServerPlayer serverPlayer)
				MetallurgyNetwork.toPlayer(serverPlayer,
						ServerSettingsPacket.create());
		}

		@SubscribeEvent
		public static void respawn(PlayerEvent.PlayerRespawnEvent event)
		{
			sync(event.getEntity());
		}

		@SubscribeEvent
		public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event)
		{
			sync(event.getEntity());
		}

		/** The client predicts the Krik level; this tells it the saved value (audit CS-004) */
		private static void sync(Player player)
		{
			if (player instanceof ServerPlayer serverPlayer)
				MetallurgyNetwork.toPlayer(serverPlayer,
						new KrikSyncPacket(get(player).krikHeight));
		}
	}
}
