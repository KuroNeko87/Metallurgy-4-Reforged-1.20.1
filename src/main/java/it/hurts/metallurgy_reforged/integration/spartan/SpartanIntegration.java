/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.integration.spartan;

import com.oblivioussp.spartanweaponry.api.SpartanWeaponryAPI;
import com.oblivioussp.spartanweaponry.api.WeaponMaterial;
import com.oblivioussp.spartanweaponry.api.WeaponTraits;
import it.hurts.metallurgy_reforged.MetallurgyReforged;
import it.hurts.metallurgy_reforged.integration.ExternalWeapons;
import it.hurts.metallurgy_reforged.item.ModItems;
import it.hurts.metallurgy_reforged.material.Metal;
import it.hurts.metallurgy_reforged.material.ModMetals;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** Registers a full Spartan Weaponry arsenal for every Metallurgy metal that has tools (only loaded with Spartan Weaponry) */
final class SpartanIntegration {

	/** Spartan Weaponry already has these materials: they become craftable as soon as Metallurgy provides the ingots */
	static final Set<String> COVERED_BY_SPARTAN = Set.of("copper", "tin", "bronze", "steel", "silver", "electrum", "platinum");

	/** weapon type name (as in Spartan Weaponry item names) -> factory */
	static final Map<String, Function<WeaponMaterial, Item>> WEAPONS = new LinkedHashMap<>();

	static
	{
		WEAPONS.put("dagger", SpartanWeaponryAPI::createDagger);
		WEAPONS.put("parrying_dagger", SpartanWeaponryAPI::createParryingDagger);
		WEAPONS.put("longsword", SpartanWeaponryAPI::createLongsword);
		WEAPONS.put("katana", SpartanWeaponryAPI::createKatana);
		WEAPONS.put("saber", SpartanWeaponryAPI::createSaber);
		WEAPONS.put("rapier", SpartanWeaponryAPI::createRapier);
		WEAPONS.put("greatsword", SpartanWeaponryAPI::createGreatsword);
		WEAPONS.put("battle_hammer", SpartanWeaponryAPI::createBattleHammer);
		WEAPONS.put("warhammer", SpartanWeaponryAPI::createWarhammer);
		WEAPONS.put("spear", SpartanWeaponryAPI::createSpear);
		WEAPONS.put("halberd", SpartanWeaponryAPI::createHalberd);
		WEAPONS.put("pike", SpartanWeaponryAPI::createPike);
		WEAPONS.put("lance", SpartanWeaponryAPI::createLance);
		WEAPONS.put("longbow", SpartanWeaponryAPI::createLongbow);
		WEAPONS.put("heavy_crossbow", SpartanWeaponryAPI::createHeavyCrossbow);
		WEAPONS.put("throwing_knife", SpartanWeaponryAPI::createThrowingKnife);
		WEAPONS.put("tomahawk", SpartanWeaponryAPI::createTomahawk);
		WEAPONS.put("javelin", SpartanWeaponryAPI::createJavelin);
		WEAPONS.put("boomerang", SpartanWeaponryAPI::createBoomerang);
		WEAPONS.put("battleaxe", SpartanWeaponryAPI::createBattleaxe);
		WEAPONS.put("flanged_mace", SpartanWeaponryAPI::createFlangedMace);
		WEAPONS.put("glaive", SpartanWeaponryAPI::createGlaive);
		WEAPONS.put("quarterstaff", SpartanWeaponryAPI::createQuarterstaff);
		WEAPONS.put("scythe", SpartanWeaponryAPI::createScythe);
	}

	private SpartanIntegration() {}

	static void register()
	{
		for (Metal metal : ModMetals.all())
		{
			Tier tier = metal.getTier();
			if (tier == null || COVERED_BY_SPARTAN.contains(metal.getName()))
				continue;
			int color = metal.getStats().color() & 0xFFFFFF;
			WeaponMaterial material = new WeaponMaterial(metal.getName(), MetallurgyReforged.MODID, color, color,
					tier.getUses(), tier.getSpeed(), tier.getAttackDamageBonus(), tier.getEnchantmentValue(),
					TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ingots/" + metal.getName())),
					TagKey.create(WeaponTraits.REGISTRY_KEY, MetallurgyReforged.id("materials/" + metal.getName())));
			WEAPONS.forEach((type, factory) -> {
				RegistryObject<Item> item = ModItems.ITEMS.register(metal.getName() + "_" + type, () -> {
					Item weapon = factory.apply(material);
					ExternalWeapons.register(weapon, metal);
					return weapon;
				});
				SpartanWeapons.ITEMS.add(item);
			});
		}
	}
}
