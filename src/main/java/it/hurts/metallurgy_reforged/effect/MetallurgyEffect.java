/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.integration.ExternalWeapons;
import it.hurts.metallurgy_reforged.item.armor.MetalArmorItem;
import it.hurts.metallurgy_reforged.item.tool.IMetalTool;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.Metal;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * Port of the 1.12.2 BaseMetallurgyEffect. Each effect is registered on the Forge event bus and reacts to events
 * when {@link #getLevel(LivingEntity)} is above 0:
 * <ul>
 * <li>ARMOR: 1 per armor piece of the metal worn (max 4)</li>
 * <li>tool categories: 10 when holding a tool of the metal whose type is in the category</li>
 * <li>ALL: armor pieces + 10 when holding any tool of the metal</li>
 * </ul>
 */
public abstract class MetallurgyEffect {

	protected final Metal metal;
	private final Vector3f color;

	protected MetallurgyEffect(Metal metal)
	{
		this.metal = metal;
		int rgb = metal.getStats().color();
		this.color = new Vector3f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
	}

	public abstract EffectCategory getCategory();

	public Metal getMetal()
	{
		return metal;
	}

	/** Config / lang key, e.g. "black_steel_armor" */
	public String getKey()
	{
		return metal.getName() + "_" + getCategory().key();
	}

	/** @return whether this effect is shown on / applies to the given tool type (null = armor) */
	public boolean appliesTo(@Nullable ToolType toolType)
	{
		return toolType == null ? getCategory().appliesToArmor() : getCategory().getTools().contains(toolType);
	}

	public boolean isEnabled()
	{
		return EffectsConfig.isEnabled(this);
	}

	// ------------------------------------------------------------------ levels

	public static int armorLevel(LivingEntity entity, Metal metal)
	{
		int count = 0;
		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			if (slot.getType() != EquipmentSlot.Type.ARMOR)
				continue;
			ItemStack armor = entity.getItemBySlot(slot);
			if (armor.getItem() instanceof MetalArmorItem metalArmor && metalArmor.getMetal() == metal)
				count++;
			else if (Paragon.isTartarite(armor) && Paragon.get(armor) == metal)
				count += 2; // a tartarite piece counts as 2 pieces of its paragon metal
		}
		return Math.min(count, 4);
	}

	public static boolean isHoldingToolOf(LivingEntity entity, Metal metal, EffectCategory category)
	{
		ItemStack held = entity.getMainHandItem();
		Metal external = ExternalWeapons.metalOf(held.getItem());
		if (external != null)
			return external == metal && category.getTools().contains(ToolType.SWORD);
		if (!(held.getItem() instanceof IMetalTool tool) || !category.getTools().contains(tool.getToolType()))
			return false;
		return tool.getMetal() == metal || Paragon.get(held) == metal;
	}

	public int getLevel(LivingEntity entity)
	{
		if (entity == null || !isEnabled())
			return 0;
		EffectCategory category = getCategory();
		if (category == EffectCategory.ARMOR)
			return armorLevel(entity, metal);
		if (category == EffectCategory.ALL)
			return armorLevel(entity, metal) + (isHoldingToolOf(entity, metal, category) ? 10 : 0);
		return isHoldingToolOf(entity, metal, category) ? 10 : 0;
	}

	public boolean canBeApplied(LivingEntity entity)
	{
		return getLevel(entity) > 0;
	}

	/** @return the first worn armor piece of this metal, or empty */
	protected ItemStack getArmorRepr(LivingEntity entity)
	{
		for (ItemStack stack : entity.getArmorSlots())
			if (stack.getItem() instanceof MetalArmorItem armor && armor.getMetal() == metal)
				return stack;
		return ItemStack.EMPTY;
	}

	// ------------------------------------------------------------------ item hooks (called by the metal tools)

	/** Right click with a tool that has this effect */
	public void rightClickHandler(Level level, Player player, InteractionHand hand)
	{
	}

	/** Every tick while an item with this effect is in a player's inventory */
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected)
	{
	}

	/**
	 * Block drop hook (replaces the 1.12.2 HarvestDropsEvent), called by the metallurgy:tool_effects global loot
	 * modifier when {@link #canBeApplied} is true for the player breaking the block.
	 */
	public void modifyBlockDrops(List<ItemStack> drops, ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack tool, int fortune)
	{
	}

	/** Port of 1.12.2 EventUtils#canHarvest: the tool is effective on the block and can harvest it */
	public static boolean canToolHarvest(ItemStack tool, BlockState state, Level level, BlockPos pos)
	{
		if (state.isAir() || state.getDestroySpeed(level, pos) < 0)
			return false;
		return tool.getDestroySpeed(state) > 1F && (!state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state));
	}

	/** Effects that move the drops somewhere else (e.g. into the inventory) run after all the others */
	public boolean modifiesDropsLast()
	{
		return false;
	}

	// ------------------------------------------------------------------ tooltip

	public MutableComponent getDisplayName()
	{
		return Component.translatable("tooltip.metallurgy.effect." + getKey())
				.withStyle(style -> style.withColor(TextColor.fromRgb(metal.getStats().color())));
	}

	public MutableComponent getDescription()
	{
		return Component.translatable("tooltip.metallurgy.effect." + getKey() + ".tooltip");
	}

	// ------------------------------------------------------------------ particles (metal coloured dust, replaces the 1.12.2 ore particles)

	private DustParticleOptions dust(float scale)
	{
		return new DustParticleOptions(color, Math.max(0.01F, Math.min(scale, 4F)));
	}

	/** Particles at a random spot on the entity */
	protected void spawnParticle(Entity entity, float scale)
	{
		if (!(entity.level() instanceof ServerLevel level))
			return;
		double x = entity.getX() + (level.random.nextDouble() - 0.5) * entity.getBbWidth();
		double y = entity.getY() + level.random.nextDouble() * entity.getBbHeight();
		double z = entity.getZ() + (level.random.nextDouble() - 0.5) * entity.getBbWidth();
		level.sendParticles(dust(scale), x, y, z, 1, 0, 0, 0, 0);
	}

	/** Particles around a block */
	protected void spawnParticle(Level level, BlockPos pos, float scale)
	{
		double x = pos.getX() - 0.15 + level.random.nextDouble() * 1.3;
		double y = pos.getY() - 0.15 + level.random.nextDouble() * 1.3;
		double z = pos.getZ() - 0.15 + level.random.nextDouble() * 1.3;
		spawnParticle(level, x, y, z, scale);
	}

	/** Particles at a point */
	protected void spawnParticle(Level level, double x, double y, double z, float scale)
	{
		if (level instanceof ServerLevel serverLevel)
			serverLevel.sendParticles(dust(scale), x, y, z, 1, 0, 0, 0, 0);
		else
			level.addParticle(dust(scale), x, y, z, 0, 0, 0);
	}
}
