/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.machine;

import it.hurts.metallurgy_reforged.item.FuelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared logic of the alloyer and the crusher (port of the 1.12.2 tile entities): burns furnace fuel,
 * 140 ticks per operation, thermite dust x2 / infused ignatius x3 speed, progress decays when out of fuel.
 */
public abstract class FueledMachineBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

	public static final int TOTAL_PROCESS_TIME = 140;
	private static final int FURNACE_COOK_TIME = 200;

	protected final NonNullList<ItemStack> items;
	protected int burnTime;
	protected int totalBurnTime;
	protected int progress;
	protected int speedBoost = 1;
	private int workTicks;
	/** Experience earned by finished operations, given to the player taking items out of the output */
	private float storedExperience;

	/** Client only: the looping ambience sound instance (typed Object so servers never load client classes) */
	public Object ambienceSound;
	public int clientLitTicks;

	protected final ContainerData data = new ContainerData() {
		@Override
		public int get(int index)
		{
			// menus sync these as 16 bit values: burn times longer than Short.MAX_VALUE are scaled down together,
			// so the flame gauge stays right with very long fuels from other mods (audit API-002)
			return switch (index)
			{
				case 0 -> totalBurnTime > Short.MAX_VALUE ? (int) ((long) burnTime * Short.MAX_VALUE / totalBurnTime) : burnTime;
				case 1 -> Math.min(totalBurnTime, Short.MAX_VALUE);
				case 2 -> progress;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value)
		{
			switch (index)
			{
				case 0 -> burnTime = value;
				case 1 -> totalBurnTime = value;
				case 2 -> progress = value;
				default -> { }
			}
		}

		@Override
		public int getCount()
		{
			return 3;
		}
	};

	private LazyOptional<? extends IItemHandler>[] handlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

	protected FueledMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int size)
	{
		super(type, pos, state);
		this.items = NonNullList.withSize(size, ItemStack.EMPTY);
	}

	// ------------------------------------------------------------------ machine definition

	protected abstract int[] inputSlots();

	protected abstract int fuelSlot();

	protected abstract int[] outputSlots();

	protected abstract boolean canProcess();

	protected abstract void process();

	protected abstract SoundEvent windupSound();

	protected void addExperience(float experience)
	{
		storedExperience += experience;
	}

	public void awardStoredExperience(ServerLevel level, Player player)
	{
		int whole = Mth.floor(storedExperience);
		if (level.random.nextFloat() < storedExperience - whole)
			whole++;
		storedExperience = 0;
		if (whole > 0)
			ExperienceOrb.award(level, player.position(), whole);
		setChanged();
	}

	// ------------------------------------------------------------------ ticking

	public boolean isBurning()
	{
		return burnTime > 0;
	}

	public static int getFuelBurnTime(ItemStack stack)
	{
		return stack.isEmpty() ? 0 : ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
	}

	public static boolean isFuel(ItemStack stack)
	{
		return getFuelBurnTime(stack) > 0;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FueledMachineBlockEntity be)
	{
		be.tick(level, pos, state);
	}

	protected void tick(Level level, BlockPos pos, BlockState state)
	{
		boolean wasBurning = isBurning();
		boolean changed = false;

		if (isBurning())
		{
			burnTime--;
			if (canProcess())
			{
				if (workTicks == 0)
					level.playSound(null, pos, windupSound(), SoundSource.BLOCKS, 1F, 1F);
				workTicks++;
				progress = Math.min(progress + Math.max(1, speedBoost), TOTAL_PROCESS_TIME);
				if (progress >= TOTAL_PROCESS_TIME)
				{
					process();
					progress = 0;
					changed = true;
				}
			}
			else if (progress == 0)
				workTicks = 0;
		}
		else
		{
			workTicks = 0;
			ItemStack fuel = items.get(fuelSlot());
			if (!fuel.isEmpty() && canProcess())
			{
				int burn = getFuelBurnTime(fuel) * TOTAL_PROCESS_TIME / FURNACE_COOK_TIME;
				if (burn > 0)
				{
					speedBoost = fuel.getItem() instanceof FuelItem fuelItem ? fuelItem.getMachineSpeedBoost() : 1;
					totalBurnTime = burnTime = burn;
					if (fuel.hasCraftingRemainingItem() && fuel.getCount() == 1)
						items.set(fuelSlot(), fuel.getCraftingRemainingItem());
					else
						fuel.shrink(1);
					changed = true;
				}
			}
			if (progress > 0)
				progress = Math.max(progress - 3, 0);
		}

		if (wasBurning != isBurning())
		{
			state = state.setValue(MachineBlock.LIT, isBurning());
			level.setBlock(pos, state, 3);
			changed = true;
		}
		if (changed)
			setChanged(level, pos, state);
	}

	// ------------------------------------------------------------------ container

	protected static boolean contains(int[] slots, int index)
	{
		for (int slot : slots)
			if (slot == index)
				return true;
		return false;
	}

	@Override
	public int getContainerSize()
	{
		return items.size();
	}

	@Override
	public boolean isEmpty()
	{
		for (ItemStack stack : items)
			if (!stack.isEmpty())
				return false;
		return true;
	}

	@Override
	public ItemStack getItem(int index)
	{
		return items.get(index);
	}

	@Override
	public ItemStack removeItem(int index, int count)
	{
		return ContainerHelper.removeItem(items, index, count);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index)
	{
		return ContainerHelper.takeItem(items, index);
	}

	@Override
	public void setItem(int index, ItemStack stack)
	{
		ItemStack old = items.get(index);
		boolean same = !stack.isEmpty() && ItemStack.isSameItemSameTags(stack, old);
		items.set(index, stack);
		if (stack.getCount() > getMaxStackSize())
			stack.setCount(getMaxStackSize());
		// 1.12.2: changing the input resets the progress
		if (contains(inputSlots(), index) && !same)
		{
			progress = 0;
			setChanged();
		}
	}

	@Override
	public boolean stillValid(Player player)
	{
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent()
	{
		items.clear();
	}

	protected boolean canPlaceFuel(ItemStack stack)
	{
		ItemStack current = items.get(fuelSlot());
		return isFuel(stack) || (stack.is(Items.BUCKET) && !current.is(Items.BUCKET));
	}

	@Override
	public int[] getSlotsForFace(Direction side)
	{
		if (side == Direction.DOWN)  // like the vanilla furnace: outputs, plus the fuel slot so empty buckets can be pulled
		{
			int[] out = outputSlots();
			int[] withFuel = java.util.Arrays.copyOf(out, out.length + 1);
			withFuel[out.length] = fuelSlot();
			return withFuel;
		}
		return side == Direction.UP ? inputSlots() : new int[]{fuelSlot()};
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction)
	{
		return canPlaceItem(index, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
	{
		if (index == fuelSlot())  // empty buckets left by lava (audit PER-002)
			return direction == Direction.DOWN && stack.is(Items.BUCKET);
		return contains(outputSlots(), index);
	}

	// ------------------------------------------------------------------ save / sync

	@Override
	public void load(CompoundTag tag)
	{
		super.load(tag);
		items.clear();
		ContainerHelper.loadAllItems(tag, items);
		burnTime = tag.getInt("BurnTime");
		totalBurnTime = tag.getInt("TotalBurnTime");
		progress = tag.getInt("Progress");
		speedBoost = Math.max(1, tag.getInt("SpeedBoost"));
		storedExperience = tag.getFloat("StoredExperience");
	}

	@Override
	protected void saveAdditional(CompoundTag tag)
	{
		super.saveAdditional(tag);
		ContainerHelper.saveAllItems(tag, items);
		tag.putInt("BurnTime", burnTime);
		tag.putInt("TotalBurnTime", totalBurnTime);
		tag.putInt("Progress", progress);
		tag.putInt("SpeedBoost", speedBoost);
		tag.putFloat("StoredExperience", storedExperience);
	}

	// ------------------------------------------------------------------ capabilities (sided, like the vanilla furnace)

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
		handlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
	}
}
