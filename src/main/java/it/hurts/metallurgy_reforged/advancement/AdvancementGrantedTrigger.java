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

/** metallurgy:advancement_granted {"advancement": id}: another advancement was just completed (used by Metal Rainbow) */
public class AdvancementGrantedTrigger extends SimpleCriterionTrigger<AdvancementGrantedTrigger.Instance> {

	private static final ResourceLocation ID = new ResourceLocation("metallurgy", "advancement_granted");

	@Override
	public ResourceLocation getId()
	{
		return ID;
	}

	@Override
	protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context)
	{
		return new Instance(player, new ResourceLocation(GsonHelper.getAsString(json, "advancement")));
	}

	public void trigger(ServerPlayer player, ResourceLocation advancement)
	{
		trigger(player, instance -> instance.advancement.equals(advancement));
	}

	public static class Instance extends AbstractCriterionTriggerInstance {

		private final ResourceLocation advancement;

		public Instance(ContextAwarePredicate player, ResourceLocation advancement)
		{
			super(ID, player);
			this.advancement = advancement;
		}

		@Override
		public JsonObject serializeToJson(SerializationContext context)
		{
			JsonObject json = super.serializeToJson(context);
			json.addProperty("advancement", advancement.toString());
			return json;
		}
	}
}
