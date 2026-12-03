/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import it.hurts.metallurgy_reforged.recipe.ModRecipes;
import it.hurts.metallurgy_reforged.recipe.SublimationRecipe;
import it.hurts.metallurgy_reforged.registry.ModBlockEntities;
import it.hurts.metallurgy_reforged.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Port of the 1.12.2 TileEntityChamber: while fuelled, gives the recipe's potion effect to every player
 * within 6 blocks; when the effect's full duration has run, the metal blocks are consumed.
 * If the fuel runs out early, the effect is removed from the affected players.
 */
public class SublimationChamberBlockEntity extends BlockEntity implements WorldlyContainer {

	public static final int METAL_SLOT = 0, FUEL_SLOT = 1;
	private static final int RANGE = 6;

	private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private int fuelTime;
	private int activeTime;
	@Nullable
	private MobEffectInstance effect;
	private final List<UUID> affectedPlayers = new ArrayList<>();

	/** Client only: looping ambience sound instance */
	public Object ambienceSound;
	public int clientLitTicks;

	private LazyOptional<? extends IItemHandler>[] handlers = createHandlers();

	public SublimationChamberBlockEntity(BlockPos pos, BlockState state)
	{
		super(ModBlockEntities.SUBLIMATION_CHAMBER.get(), pos, state);
	}

	@Nullable
	public MobEffectInstance getEffect()
	{
		return effect;
	}

	public ItemStack getMetal()
	{
		return items.get(METAL_SLOT);
	}

	// ------------------------------------------------------------------ interaction

	/** Right click on top: add metal blocks up to the amount the recipe needs */
	public boolean insertMetal(ItemStack held, boolean simulate)
	{
		if (level == null)
			return false;
		SublimationRecipe recipe = ModRecipes.findSublimation(level, held);
		ItemStack metal = items.get(METAL_SLOT);
		if (recipe == null || metal.getCount() >= recipe.getCount() || (!metal.isEmpty() && !ItemStack.isSameItemSameTags(metal, held)))
			return false;
		if (simulate)
			return true;
		int moved = Math.min(recipe.getCount() - metal.getCount(), held.getCount());
		if (metal.isEmpty())
			items.set(METAL_SLOT, held.split(moved));
		else
		{
			metal.grow(moved);
			held.shrink(moved);
		}
		level.playSound(null, worldPosition, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1F, 1F);
		markUpdated();
		return true;
	}

	/** Right click on a side: add fuel */
	public boolean insertFuel(ItemStack held, boolean simulate)
	{
		ItemStack fuel = items.get(FUEL_SLOT);
		if (!FueledMachineBlockEntity.isFuel(held) || (!fuel.isEmpty() && !ItemStack.isSameItemSameTags(fuel, held))
				|| fuel.getCount() >= fuel.getMaxStackSize() && !fuel.isEmpty())
			return false;
		if (simulate)
			return true;
		int moved = Math.min(held.getMaxStackSize() - fuel.getCount(), held.getCount());
		if (fuel.isEmpty())
			items.set(FUEL_SLOT, held.split(moved));
		else
		{
			fuel.grow(moved);
			held.shrink(moved);
		}
		markUpdated();
		return true;
	}

	// ------------------------------------------------------------------ ticking

	public static void serverTick(Level level, BlockPos pos, BlockState state, SublimationChamberBlockEntity be)
	{
		be.tick(level, pos, state);
	}

	private void tick(Level level, BlockPos pos, BlockState state)
	{
		ItemStack metal = items.get(METAL_SLOT);
		ItemStack fuel = items.get(FUEL_SLOT);

		MobEffectInstance pending = effect;
		if (pending == null)
		{
			SublimationRecipe recipe = ModRecipes.findSublimation(level, metal);
			if (recipe != null && recipe.matches(metal))
				pending = recipe.createEffect();
		}

		if (fuelTime > 0)
			fuelTime--;

		if (fuelTime > 0)
		{
			if (pending == null)
				return;
			if (activeTime == 0)
			{
				activeTime = 1;
				effect = pending;
				setLit(level, pos, state, true);
				level.playSound(null, pos, ModSounds.SUBLIMATION_CHAMBER_WINDUP.get(), SoundSource.BLOCKS, 1F, 1F);
				markUpdated();
			}
			else
			{
				if (!state.getValue(MachineBlock.LIT))
				{
					setLit(level, pos, state, true);
					level.playSound(null, pos, ModSounds.SUBLIMATION_CHAMBER_WINDUP.get(), SoundSource.BLOCKS, 1F, 1F);
				}
				if (activeTime < pending.getDuration())
				{
					activeTime++;
					for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(RANGE)))
					{
						if (!player.hasEffect(pending.getEffect()))
						{
							// NOTE: 1.12.2 dropped the amplifier here; it is kept now (e.g. adamantine = Health Boost IV)
							player.addEffect(new MobEffectInstance(pending.getEffect(), pending.getDuration() - activeTime, pending.getAmplifier()));
							if (!affectedPlayers.contains(player.getUUID()))
								affectedPlayers.add(player.getUUID());
						}
					}
				}
				else
				{
					// effect fully used: one batch of metal is consumed (only that much, audit PER-001)
					SublimationRecipe used = ModRecipes.findSublimation(level, items.get(METAL_SLOT));
					if (used == null || items.get(METAL_SLOT).getCount() <= used.getCount())
						items.set(METAL_SLOT, ItemStack.EMPTY);
					else
						items.get(METAL_SLOT).shrink(used.getCount());
					effect = null;
					activeTime = 0;
					affectedPlayers.clear();
					setLit(level, pos, state, false);
					markUpdated();
				}
			}
			setChanged();
		}
		else if (FueledMachineBlockEntity.isFuel(fuel) && pending != null)
		{
			fuelTime = FueledMachineBlockEntity.getFuelBurnTime(fuel);
			if (fuel.hasCraftingRemainingItem() && fuel.getCount() == 1)
				items.set(FUEL_SLOT, fuel.getCraftingRemainingItem());
			else
				fuel.shrink(1);
			markUpdated();
		}
		else
		{
			if (!affectedPlayers.isEmpty())
				clearEffect();
			if (state.getValue(MachineBlock.LIT))
				setLit(level, pos, state, false);
		}
	}

	private static void setLit(Level level, BlockPos pos, BlockState state, boolean lit)
	{
		if (state.getValue(MachineBlock.LIT) != lit)
			level.setBlock(pos, state.setValue(MachineBlock.LIT, lit), 3);
	}

	/** Removes the chamber's effect from the players it gave it to */
	public void clearEffect()
	{
		if (level == null || level.isClientSide || effect == null || level.getServer() == null)
			return;
		for (UUID uuid : affectedPlayers)
		{
			ServerPlayer player = level.getServer().getPlayerList().getPlayer(uuid);
			if (player != null && player.hasEffect(effect.getEffect()))
				player.removeEffect(effect.getEffect());
		}
		affectedPlayers.clear();
		setChanged();
	}

	private void markUpdated()
	{
		setChanged();
		if (level != null)
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
	}

	// ------------------------------------------------------------------ container (hoppers: metal from the top, fuel elsewhere)

	@Override
	public int[] getSlotsForFace(Direction side)
	{
		return side == Direction.UP ? new int[]{METAL_SLOT} : new int[]{FUEL_SLOT};
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack)
	{
		if (index == FUEL_SLOT)
			return FueledMachineBlockEntity.isFuel(stack);
		if (level == null)
			return false;
		SublimationRecipe recipe = ModRecipes.findSublimation(level, stack);
		ItemStack metal = items.get(METAL_SLOT);
		return recipe != null && metal.getCount() < recipe.getCount() && (metal.isEmpty() || ItemStack.isSameItemSameTags(metal, stack));
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction)
	{
		return canPlaceItem(index, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
	{
		return index == FUEL_SLOT;
	}

	@Override
	public int getContainerSize()
	{
		return items.size();
	}

	@Override
	public boolean isEmpty()
	{
		return items.stream().allMatch(ItemStack::isEmpty);
	}

	@Override
	public ItemStack getItem(int index)
	{
		return items.get(index);
	}

	@Override
	public ItemStack removeItem(int index, int count)
	{
		ItemStack result = ContainerHelper.removeItem(items, index, count);
		markUpdated();
		return result;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index)
	{
		return ContainerHelper.takeItem(items, index);
	}

	@Override
	public void setItem(int index, ItemStack stack)
	{
		items.set(index, stack);
		if (stack.getCount() > getMaxStackSize())
			stack.setCount(getMaxStackSize());
		markUpdated();
	}

	@Override
	public boolean stillValid(Player player)
	{
		return false;
	}

	@Override
	public void clearContent()
	{
		items.clear();
	}

	// ------------------------------------------------------------------ save / sync

	@Override
	public void load(CompoundTag tag)
	{
		super.load(tag);
		items.clear();
		ContainerHelper.loadAllItems(tag, items);
		fuelTime = tag.getInt("FuelTime");
		activeTime = tag.getInt("ActiveTime");
		effect = tag.contains("Effect", Tag.TAG_COMPOUND) ? MobEffectInstance.load(tag.getCompound("Effect")) : null;
		affectedPlayers.clear();
		for (Tag entry : tag.getList("AffectedPlayers", Tag.TAG_INT_ARRAY))
			affectedPlayers.add(NbtUtils.loadUUID(entry));
	}

	@Override
	protected void saveAdditional(CompoundTag tag)
	{
		super.saveAdditional(tag);
		ContainerHelper.saveAllItems(tag, items);
		tag.putInt("FuelTime", fuelTime);
		tag.putInt("ActiveTime", activeTime);
		if (effect != null)
			tag.put("Effect", effect.save(new CompoundTag()));
		ListTag players = new ListTag();
		for (UUID uuid : affectedPlayers)
			players.add(NbtUtils.createUUID(uuid));
		tag.put("AffectedPlayers", players);
	}

	@Override
	public CompoundTag getUpdateTag()
	{
		CompoundTag tag = new CompoundTag();
		ContainerHelper.saveAllItems(tag, items);
		if (effect != null)
			tag.put("Effect", effect.save(new CompoundTag()));
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket()
	{
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side)
	{
		if (!remove && side != null && cap == ForgeCapabilities.ITEM_HANDLER)
		{
			if (side == Direction.UP)
				return handlers[0].cast();
			if (side == Direction.DOWN)
				return handlers[1].cast();
			return handlers[2].cast();
		}
		return super.getCapability(cap, side);
	}

	@Override
	public void invalidateCaps()
	{
		super.invalidateCaps();
		for (LazyOptional<? extends IItemHandler> handler : handlers)
			handler.invalidate();
	}

	@Override
	public void reviveCaps()
	{
		super.reviveCaps();
		handlers = createHandlers();
	}

	@SuppressWarnings("unchecked")
	private LazyOptional<? extends IItemHandler>[] createHandlers()
	{
		Direction[] sides = {Direction.UP, Direction.DOWN, Direction.NORTH};
		LazyOptional<? extends IItemHandler>[] result = new LazyOptional[sides.length];
		for (int i = 0; i < sides.length; i++)
		{
			Direction side = sides[i];
			result[i] = LazyOptional.of(() -> new ChamberItemHandler(this, side));
		}
		return result;
	}

	/** The metal slot accepts at most what the recipe consumes (audit PER-001: pipes used to insert whole stacks) */
	private int metalRoom(ItemStack stack)
	{
		if (level == null)
			return 0;
		SublimationRecipe recipe = ModRecipes.findSublimation(level, stack);
		return recipe == null ? 0 : Math.max(0, recipe.getCount() - items.get(METAL_SLOT).getCount());
	}

	/** Item handler for pipes and hoppers: like SidedInvWrapper, but never puts more metal in than one batch */
	private static class ChamberItemHandler extends SidedInvWrapper {

		private final SublimationChamberBlockEntity chamber;
		private final Direction side;

		ChamberItemHandler(SublimationChamberBlockEntity chamber, Direction side)
		{
			super(chamber, side);
			this.chamber = chamber;
			this.side = side;
		}

		@Override
		public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate)
		{
			int[] slots = chamber.getSlotsForFace(side);
			if (stack.isEmpty() || slot < 0 || slot >= slots.length || slots[slot] != METAL_SLOT)
				return super.insertItem(slot, stack, simulate);
			int room = chamber.metalRoom(stack);
			if (room <= 0)
				return stack;
			if (stack.getCount() <= room)
				return super.insertItem(slot, stack, simulate);
			ItemStack rest = super.insertItem(slot, stack.copyWithCount(room), simulate);
			return stack.copyWithCount(stack.getCount() - room + rest.getCount());
		}
	}
}
