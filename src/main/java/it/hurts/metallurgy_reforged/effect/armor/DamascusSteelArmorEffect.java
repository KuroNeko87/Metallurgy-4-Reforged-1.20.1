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
import it.hurts.metallurgy_reforged.entity.PierKnight;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DamascusSteelArmorEffect extends MetallurgyEffect {

	public DamascusSteelArmorEffect()
	{
		super(ModMetals.DAMASCUS_STEEL);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/**
	 * Royal Blood: when something hurts the wearer, a Pier Knight (health and damage scale with the armor count)
	 * appears to fight it. After the knight dies the armor needs 10 s to summon another one.
	 */
	@SubscribeEvent
	public void spawnPier(LivingDamageEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide || entity instanceof PierKnight)
			return;
		int level = getLevel(entity);
		if (level == 0 || !(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == entity)
			return;
		if (attacker instanceof PierKnight)
			return;
		ItemStack piece = entity.getItemBySlot(ARMOR_SLOTS[entity.getRandom().nextInt(4)]);
		if (entity instanceof Player player && !piece.isEmpty() && player.getCooldowns().isOnCooldown(piece.getItem()))
			return;
		ServerLevel server = (ServerLevel) entity.level();
		CompoundTag data = entity.getPersistentData();
		if (data.hasUUID(PierKnight.OWNER_PIER_KEY) && server.getEntity(data.getUUID(PierKnight.OWNER_PIER_KEY)) instanceof PierKnight pier && pier.isAlive())
			return;
		PierKnight pier = new PierKnight(server, entity, attacker, level);
		pier.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), 0F);
		server.addFreshEntity(pier);
		data.putUUID(PierKnight.OWNER_PIER_KEY, pier.getUUID());
		ModTriggers.fire(ModTriggers.LOYAL_FRIENDS, entity);
	}

	private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
}
