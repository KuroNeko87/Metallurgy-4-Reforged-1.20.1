/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffects;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Runs the block-drop part of the tool effects (Ignatius auto-smelt, Midasium greed, Desichalkos magnet...).
 * 1.20.1 has no HarvestDropsEvent, so this global loot modifier takes its place.
 */
public class ToolEffectsLootModifier extends LootModifier {

	public static final Supplier<Codec<ToolEffectsLootModifier>> CODEC = Suppliers.memoize(() ->
			RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, ToolEffectsLootModifier::new)));

	public ToolEffectsLootModifier(LootItemCondition[] conditions)
	{
		super(conditions);
	}

	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context)
	{
		BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
		Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
		ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
		if (state == null || !(entity instanceof Player player) || tool == null)
			return loot;
		Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
		BlockPos pos = origin != null ? BlockPos.containing(origin) : player.blockPosition();
		int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);

		List<MetallurgyEffect> last = new ArrayList<>();
		for (MetallurgyEffect effect : MetallurgyEffects.all())
		{
			if (!effect.canBeApplied(player))
				continue;
			if (effect.modifiesDropsLast())
				last.add(effect);
			else
				effect.modifyBlockDrops(loot, context.getLevel(), pos, state, player, tool, fortune);
		}
		for (MetallurgyEffect effect : last)
			effect.modifyBlockDrops(loot, context.getLevel(), pos, state, player, tool, fortune);
		return loot;
	}

	@Override
	public Codec<? extends IGlobalLootModifier> codec()
	{
		return CODEC.get();
	}
}
