/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.TierSortingRegistry;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Harvest levels: 0 wood, 1 stone, 2 iron, 3 diamond, 4 netherite (same numbers as 1.12.2),
 * plus Metallurgy's extra levels 5, 6 and 7, each gated by a block tag metallurgy:needs_tier_N.
 * Every metal's tool tier is slotted between the anchor of its level and the next one.
 */
public final class MetalTiers {

	public static final int MAX_LEVEL = 7;

	private static final Tier[] ANCHORS = new Tier[MAX_LEVEL + 1];

	private MetalTiers() {}

	static
	{
		ANCHORS[0] = Tiers.WOOD;
		ANCHORS[1] = Tiers.STONE;
		ANCHORS[2] = Tiers.IRON;
		ANCHORS[3] = Tiers.DIAMOND;
		ANCHORS[4] = Tiers.NETHERITE;
		for (int level = 5; level <= MAX_LEVEL; level++)
		{
			Tier anchor = new SimpleTier(level, 0, 1, 0, 0, needsTag(level), () -> Ingredient.EMPTY);
			ANCHORS[level] = anchor;
			TierSortingRegistry.registerTier(anchor, MetallurgyReforged.id("level_" + level),
					List.of(ANCHORS[level - 1]), List.of());
		}
	}

	/**
	 * @return the block tag that requires at least the given level to harvest, or null for level 0
	 */
	@Nullable
	public static TagKey<Block> needsTag(int level)
	{
		return switch (Math.max(level, 0))
		{
			case 0 -> null;
			case 1 -> BlockTags.NEEDS_STONE_TOOL;
			case 2 -> BlockTags.NEEDS_IRON_TOOL;
			case 3 -> BlockTags.NEEDS_DIAMOND_TOOL;
			case 4 -> Tags.Blocks.NEEDS_NETHERITE_TOOL;
			default -> BlockTags.create(MetallurgyReforged.id("needs_tier_" + Math.min(level, MAX_LEVEL)));
		};
	}

	public static Tier createAndRegister(MetalStats stats, Supplier<Ingredient> repair)
	{
		ToolStats t = stats.tool();
		int level = Math.max(0, Math.min(t.harvestLevel(), MAX_LEVEL));
		Tier tier = new SimpleTier(level, t.durability(), t.efficiency(), t.damage(), t.enchantability(), null, repair);

		List<Object> after = new ArrayList<>();
		after.add(ANCHORS[level]);
		List<Object> before = new ArrayList<>();
		if (level < MAX_LEVEL)
			before.add(ANCHORS[level + 1]);

		TierSortingRegistry.registerTier(tier, MetallurgyReforged.id(stats.name()), after, before);
		return tier;
	}

	public record SimpleTier(int level, int uses, float speed, float attackDamageBonus, int enchantmentValue,
	                         @Nullable TagKey<Block> tag, Supplier<Ingredient> repair) implements Tier {

		@Override public int getUses() { return uses; }

		@Override public float getSpeed() { return speed; }

		@Override public float getAttackDamageBonus() { return attackDamageBonus; }

		@Override public int getLevel() { return level; }

		@Override public int getEnchantmentValue() { return enchantmentValue; }

		@Override public Ingredient getRepairIngredient() { return repair.get(); }

		@Nullable
		@Override public TagKey<Block> getTag() { return tag; }
	}
}
