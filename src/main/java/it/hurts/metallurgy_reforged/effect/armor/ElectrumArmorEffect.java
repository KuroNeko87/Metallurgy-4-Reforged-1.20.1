/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect.armor;

import it.hurts.metallurgy_reforged.effect.EffectCategory;
import it.hurts.metallurgy_reforged.effect.MetallurgyEffect;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.ArrayList;
import java.util.List;

public class ElectrumArmorEffect extends MetallurgyEffect {

	public ElectrumArmorEffect()
	{
		super(ModMetals.ELECTRUM);
	}

	@Override
	public EffectCategory getCategory()
	{
		return EffectCategory.ARMOR;
	}

	/** Static charge: getting hurt charges the Forge Energy items in your inventory (more when low on health) */
	@SubscribeEvent
	public void chargeItemsOnHurt(LivingHurtEvent event)
	{
		if (!(event.getEntity() instanceof Player player) || player.level().isClientSide)
			return;
		int level = getLevel(player);
		if (level == 0)
			return;
		List<IEnergyStorage> storages = new ArrayList<>();
		for (ItemStack stack : player.getInventory().items)
			stack.getCapability(ForgeCapabilities.ENERGY).ifPresent(storage -> {
				if (storage.canReceive())
					storages.add(storage);
			});
		if (storages.isEmpty())
			return;
		int maxEnergy = 7000 + (level - 1) * 3000;
		float energy = (1 - (player.getHealth() - event.getAmount()) / player.getMaxHealth()) * maxEnergy;
		int share = Mth.ceil(energy / storages.size());
		for (IEnergyStorage storage : storages)
			storage.receiveEnergy(share, false);
	}
}
