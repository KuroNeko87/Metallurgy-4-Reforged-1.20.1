/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.advancement;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Criterion with no conditions: met as soon as the game fires it for a player */
public class SimpleTrigger extends SimpleCriterionTrigger<SimpleTrigger.Instance> {

	private final ResourceLocation id;

	public SimpleTrigger(ResourceLocation id)
	{
		this.id = id;
	}

	@Override
	public ResourceLocation getId()
	{
		return id;
	}

	@Override
	protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context)
	{
		return new Instance(id, player);
	}

	/** Does nothing unless the entity is a server player */
	public void trigger(Entity entity)
	{
		if (entity instanceof ServerPlayer player)
			trigger(player, instance -> true);
	}

	public static class Instance extends AbstractCriterionTriggerInstance {

		public Instance(ResourceLocation id, ContextAwarePredicate player)
		{
			super(id, player);
		}
	}
}
