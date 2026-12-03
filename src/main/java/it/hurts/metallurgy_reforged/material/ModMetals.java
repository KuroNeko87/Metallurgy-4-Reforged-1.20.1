/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

import it.hurts.metallurgy_reforged.MetallurgyReforged;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModMetals {

	public static final Map<String, Metal> metalMap = new LinkedHashMap<>();

	// Filled reflectively from materials.json (same approach as the 1.12.2 version)
	public static Metal ADAMANTINE;
	public static Metal ALDUORITE;
	public static Metal AMORDRINE;
	public static Metal ANGMALLEN;
	public static Metal ASTRAL_SILVER;
	public static Metal ATLARUS;
	public static Metal BLACK_STEEL;
	public static Metal BRASS;
	public static Metal BRONZE;
	public static Metal CARMOT;
	public static Metal CELENEGIL;
	public static Metal CERUCLASE;
	public static Metal COPPER;
	public static Metal DAMASCUS_STEEL;
	public static Metal DEEP_IRON;
	public static Metal DESICHALKOS;
	public static Metal ELECTRUM;
	public static Metal ETHERIUM;
	public static Metal EXIMITE;
	public static Metal HADEROTH;
	public static Metal HEPATIZON;
	public static Metal IGNATIUS;
	public static Metal INFUSCOLIUM;
	public static Metal INOLASHITE;
	public static Metal KALENDRITE;
	public static Metal KRIK;
	public static Metal LEMURITE;
	public static Metal LUTETIUM;
	public static Metal MANGANESE;
	public static Metal MEUTOITE;
	public static Metal MIDASIUM;
	public static Metal MITHRIL;
	public static Metal ORICHALCUM;
	public static Metal OSMIUM;
	public static Metal OURECLASE;
	public static Metal PLATINUM;
	public static Metal PROMETHEUM;
	public static Metal QUICKSILVER;
	public static Metal RUBRACIUM;
	public static Metal SANGUINITE;
	public static Metal SHADOW_IRON;
	public static Metal SHADOW_STEEL;
	public static Metal SILVER;
	public static Metal STEEL;
	public static Metal TARTARITE;
	public static Metal TIN;
	public static Metal VULCANITE;
	public static Metal VYROXERES;
	public static Metal ZINC;

	private ModMetals() {}

	public static void init(List<MetalStats> stats)
	{
		for (MetalStats stat : stats)
		{
			Metal metal = new Metal(stat);
			metalMap.put(stat.name(), metal);
			try
			{
				Field field = ModMetals.class.getDeclaredField(stat.name().toUpperCase());
				field.set(null, metal);
			}
			catch (NoSuchFieldException | IllegalAccessException e)
			{
				MetallurgyReforged.LOGGER.warn("No ModMetals field for metal '{}'", stat.name());
			}
		}
		// every named metal field must be filled, or effects would hit a null much later (audit CQ-004)
		for (Field field : ModMetals.class.getDeclaredFields())
		{
			try
			{
				if (field.getType() == Metal.class && java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.get(null) == null)
					throw new IllegalStateException("materials.json has no metal '" + field.getName().toLowerCase() + "'");
			}
			catch (IllegalAccessException e)
			{
				throw new IllegalStateException(e);
			}
		}
		MetallurgyReforged.LOGGER.info("Loaded {} metals", metalMap.size());
	}

	/** Fingerprint of every metal's stats, to tell whether a server and a client use the same materials.json */
	public static int fingerprint()
	{
		int hash = 1;
		for (Metal metal : metalMap.values())
		{
			MetalStats stats = metal.getStats();
			// built from the values (not MetalStats.toString(): the armor reduction array would print its identity)
			hash = 31 * hash + stats.name().hashCode();
			hash = 31 * hash + java.util.Objects.hash(stats.hardness(), stats.blastResistance(), stats.oreHarvest(), stats.color());
			hash = 31 * hash + String.valueOf(stats.tool()).hashCode();
			ArmorStats armor = stats.armor();
			if (armor != null)
			{
				hash = 31 * hash + java.util.Arrays.hashCode(armor.damageReduction());
				hash = 31 * hash + java.util.Objects.hash(armor.enchantability(), armor.durability(), armor.toughness(), armor.maxHealth(),
						armor.knockbackResistance(), armor.movementSpeed(), armor.attackSpeed(), armor.reachDistance());
			}
		}
		return hash;
	}

	public static Collection<Metal> all()
	{
		return Collections.unmodifiableCollection(metalMap.values());
	}

	@Nullable
	public static Metal get(String name)
	{
		return metalMap.get(name);
	}
}
