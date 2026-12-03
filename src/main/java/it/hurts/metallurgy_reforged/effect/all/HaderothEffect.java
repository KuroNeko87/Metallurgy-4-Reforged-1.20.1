/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.all;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import it.hurts.metallurgy_reforged.effect.Paragon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;

import java.util.UUID;

public class HaderothEffect extends MetallurgyEffect {

	public HaderothEffect()
	{
		super(ModMetals.HADEROTH);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ALL;
	}

	public static final String REBORN = "reborn";
	private static final UUID ARMOR_UUID = UUID.fromString("6B1D7C64-1E57-4C33-9C59-41A0D1A0B501");
	private static final UUID TOUGHNESS_UUID = UUID.fromString("6B1D7C64-1E57-4C33-9C59-41A0D1A0B502");

	public static boolean isReborn(ItemStack stack)
	{
		return stack.hasTag() && stack.getTag().getBoolean(REBORN);
	}

	private static void makeReborn(ItemStack stack)
	{
		CompoundTag tag = stack.getOrCreateTag();
		tag.putBoolean(REBORN, true);
		tag.putFloat(Paragon.DURABILITY_BOOST, 25F);
		tag.putFloat("attack_boost", 2F);
		stack.setDamageValue(0);
	}

	/** Metamorph: a haderoth tool about to break is reborn (25x durability, +2 damage, double mining speed) */
	private void metamorphosis(ItemStack stack, Player player)
	{
		if (!isEnabled() || !Paragon.isMadeOf(stack, metal) || isReborn(stack) || !stack.isDamageableItem())
			return;
		if (stack.getMaxDamage() - stack.getDamageValue() > 1)
			return;
		makeReborn(stack);
		player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.75F, 1.25F);
	}

	@SubscribeEvent
	public void onBreak(BlockEvent.BreakEvent event)
	{
		metamorphosis(event.getPlayer().getMainHandItem(), event.getPlayer());
	}

	@SubscribeEvent
	public void onAttack(AttackEntityEvent event)
	{
		metamorphosis(event.getEntity().getMainHandItem(), event.getEntity());
	}

	@SubscribeEvent
	public void onTill(BlockEvent.BlockToolModificationEvent event)
	{
		if (event.getToolAction() == ToolActions.HOE_TILL && event.getPlayer() != null)
			metamorphosis(event.getHeldItemStack(), event.getPlayer());
	}

	@SubscribeEvent
	public void attackBoost(LivingHurtEvent event)
	{
		if (event.getSource().getDirectEntity() instanceof LivingEntity attacker && getLevel(attacker) >= 10)
		{
			ItemStack weapon = attacker.getMainHandItem();
			if (isReborn(weapon))
				event.setAmount(event.getAmount() + weapon.getTag().getFloat("attack_boost"));
		}
	}

	@SubscribeEvent
	public void efficiencyBoost(PlayerEvent.BreakSpeed event)
	{
		if (getLevel(event.getEntity()) >= 10 && isReborn(event.getEntity().getMainHandItem()))
			event.setNewSpeed(event.getOriginalSpeed() * 2F);
	}

	/** Armor about to break is reborn too (25x durability, +2 armor, +0.5 toughness) */
	@SubscribeEvent
	public void armorMetamorphosis(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		if (getLevel(entity) == 0)
			return;
		float damage = Math.max(event.getAmount() / 4F, 1F);
		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			if (slot.getType() != EquipmentSlot.Type.ARMOR)
				continue;
			ItemStack stack = entity.getItemBySlot(slot);
			if (!(stack.getItem() instanceof ArmorItem) || !Paragon.isMadeOf(stack, metal) || isReborn(stack))
				continue;
			if (stack.getDamageValue() + damage * 3 >= stack.getMaxDamage())
			{
				makeReborn(stack);
				entity.level().playSound(null, entity.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.75F, 1F);
				entity.level().playSound(null, entity.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.5F, 1.25F);
			}
		}
	}

	@SubscribeEvent
	public void rebornArmorModifiers(ItemAttributeModifierEvent event)
	{
		ItemStack stack = event.getItemStack();
		if (stack.getItem() instanceof ArmorItem armor && event.getSlotType() == armor.getEquipmentSlot() && isReborn(stack) && Paragon.isMadeOf(stack, metal))
		{
			event.addModifier(Attributes.ARMOR, new AttributeModifier(ARMOR_UUID, "Haderoth reborn armor", 2, AttributeModifier.Operation.ADDITION));
			event.addModifier(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(TOUGHNESS_UUID, "Haderoth reborn toughness", 0.5, AttributeModifier.Operation.ADDITION));
		}
	}
}
