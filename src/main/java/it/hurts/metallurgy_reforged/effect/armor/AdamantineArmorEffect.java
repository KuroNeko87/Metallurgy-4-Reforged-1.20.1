/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.advancement.ModTriggers;
import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.effect.Paragon;
import it.hurts.metallurgy_reforged.material.ModMetals;
import it.hurts.metallurgy_reforged.network.MetallurgyNetwork;
import it.hurts.metallurgy_reforged.network.TotemAnimationPacket;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AdamantineArmorEffect extends MetallurgyEffect {

	public AdamantineArmorEffect()
	{
		super(ModMetals.ADAMANTINE);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Like a totem: a random adamantine armor piece breaks to save you from death (5 s cooldown) */
	@SubscribeEvent
	public void onDeath(LivingDeathEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || !canBeApplied(entity))
			return;
		EquipmentSlot slot = EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, entity.getRandom().nextInt(4));
		ItemStack piece = entity.getItemBySlot(slot);
		if (!Paragon.isMadeOf(piece, metal))
			return;
		if (entity instanceof Player player && player.getCooldowns().isOnCooldown(piece.getItem()))
			return;
		ItemStack shown = piece.copy();
		entity.setItemSlot(slot, ItemStack.EMPTY);
		entity.setHealth(1F);
		event.setCanceled(true);
		entity.removeAllEffects();
		entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 25, 2));
		entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 60, 1));
		if (entity instanceof ServerPlayer player)
		{
			for (ArmorItem.Type type : ArmorItem.Type.values())
				if (metal.getArmor(type) != null)
					player.getCooldowns().addCooldown(metal.getArmor(type), 100);
			CriteriaTriggers.USED_TOTEM.trigger(player, shown);
			ModTriggers.fire(ModTriggers.LOYAL_FRIENDS, player);
		}
		MetallurgyNetwork.toTrackingAndSelf(entity, new TotemAnimationPacket(entity.getId(), shown));
	}
}
