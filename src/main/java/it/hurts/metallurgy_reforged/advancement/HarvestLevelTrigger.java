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
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

/** metallurgy:harvest_level {"level": n}: mining a Metallurgy ore of exactly that harvest level */
public class HarvestLevelTrigger extends SimpleCriterionTrigger<HarvestLevelTrigger.Instance> {

	private static final ResourceLocation ID = new ResourceLocation("metallurgy", "harvest_level");

	@Override
	public ResourceLocation getId()
	{
		return ID;
	}

	@Override
	protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context)
	{
		return new Instance(player, GsonHelper.getAsInt(json, "level", 100));
	}

	public void trigger(ServerPlayer player, int level)
	{
		trigger(player, instance -> instance.level == level);
	}

	public static class Instance extends AbstractCriterionTriggerInstance {

		private final int level;

		public Instance(ContextAwarePredicate player, int level)
		{
			super(ID, player);
			this.level = level;
		}

		@Override
		public JsonObject serializeToJson(SerializationContext context)
		{
			JsonObject json = super.serializeToJson(context);
			json.addProperty("level", level);
			return json;
		}
	}
}
