/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the bundled materials.json. If config/metallurgy/materials.json exists, its entries override the
 * bundled stats field by field (matched by "name"). Only existing metals can be tweaked: the set of metals
 * is fixed because textures/models ship with the mod.
 * NOTE: client and server must use the same overrides (a mismatch is reported to the player at login).
 * Ore mining tiers come from block tags (data/minecraft/tags/blocks/needs_*_tool, data/metallurgy/tags/blocks/needs_tier_*),
 * so changing ore_harvest_level here changes the tooltip and the ore's glow, not which pickaxe mines it: use a
 * datapack to move an ore between those tags.
 */
public final class MaterialLoader {

	private static final Gson GSON = new Gson();
	private static final String DEFAULT = "/assets/metallurgy/materials.json";

	private MaterialLoader() {}

	public static List<MetalStats> load()
	{
		Map<String, JsonObject> entries = new LinkedHashMap<>();
		try (InputStream in = MaterialLoader.class.getResourceAsStream(DEFAULT))
		{
			if (in == null)
				throw new IllegalStateException("Missing " + DEFAULT);
			readInto(new InputStreamReader(in, StandardCharsets.UTF_8), entries, false);
		}
		catch (Exception e)
		{
			throw new RuntimeException("Metallurgy: failed to read default materials.json", e);
		}

		Map<String, JsonObject> defaults = new LinkedHashMap<>(entries);
		Path custom = FMLPaths.CONFIGDIR.get().resolve("metallurgy").resolve("materials.json");
		if (Files.exists(custom))
		{
			try (Reader reader = Files.newBufferedReader(custom))
			{
				readInto(reader, entries, true);
				MetallurgyReforged.LOGGER.info("Applied material overrides from {}", custom);
			}
			catch (Exception e)
			{
				MetallurgyReforged.LOGGER.error("Could not read {}, using defaults", custom, e);
			}
		}

		// a broken override of one metal falls back to that metal's bundled stats instead of crashing (audit API-003)
		return entries.entrySet().stream().map(e -> {
			try
			{
				return parse(e.getValue());
			}
			catch (RuntimeException ex)
			{
				if (e.getValue() == defaults.get(e.getKey()))
					throw ex;
				MetallurgyReforged.LOGGER.error("{}: invalid override for metal '{}', using the bundled stats ({})",
						custom, e.getKey(), ex.toString());
				return parse(defaults.get(e.getKey()));
			}
		}).toList();
	}

	private static void readInto(Reader reader, Map<String, JsonObject> entries, boolean override)
	{
		JsonArray array = GSON.fromJson(reader, JsonArray.class);
		for (JsonElement element : array)
		{
			// plain strings in the array are comments
			if (!element.isJsonObject() || !element.getAsJsonObject().has("name"))
				continue;
			JsonObject obj = element.getAsJsonObject();
			String name = obj.get("name").getAsString();
			if (!override)
				entries.put(name, obj);
			else if (entries.containsKey(name))
				entries.put(name, merge(entries.get(name), obj));
			else
				MetallurgyReforged.LOGGER.warn("materials.json override: unknown metal '{}' ignored", name);
		}
	}

	private static JsonObject merge(JsonObject base, JsonObject over)
	{
		JsonObject result = base.deepCopy();
		for (Map.Entry<String, JsonElement> e : over.entrySet())
		{
			if (e.getValue().isJsonNull())
			{
				MetallurgyReforged.LOGGER.warn("materials.json override: null value for '{}' ignored", e.getKey());
				continue;
			}
			if (e.getValue().isJsonObject() && result.has(e.getKey()) && result.get(e.getKey()).isJsonObject())
				result.add(e.getKey(), merge(result.getAsJsonObject(e.getKey()), e.getValue().getAsJsonObject()));
			else
				result.add(e.getKey(), e.getValue());
		}
		return result;
	}

	private static MetalStats parse(JsonObject o)
	{
		ArmorStats armor = null;
		if (o.has("armor_stats"))
		{
			JsonObject a = o.getAsJsonObject("armor_stats");
			JsonArray dr = a.getAsJsonArray("damage_reduction");
			int[] reduction = new int[4];
			for (int i = 0; i < 4; i++)
				reduction[i] = dr.get(i).getAsInt();
			armor = new ArmorStats(reduction, i(a, "enchantability", 10), i(a, "durability", 15), f(a, "toughness", 0),
					d(a, "max_health"), d(a, "knockback_resistance"), d(a, "movement_speed"),
					d(a, "attack_speed"), d(a, "reach_distance"));
		}

		ToolStats tool = null;
		if (o.has("tool_stats"))
		{
			JsonObject t = o.getAsJsonObject("tool_stats");
			tool = new ToolStats(f(t, "efficiency", 4), i(t, "harvest_level", 1), i(t, "enchantability", 10),
					i(t, "durability", 250), f(t, "damage", 1),
					d(t, "max_health"), d(t, "movement_speed"), d(t, "attack_damage"), d(t, "attack_speed"),
					d(t, "reach_distance"));
		}

		return new MetalStats(o.get("name").getAsString(), f(o, "hardness", 3), f(o, "blast_resistance", 6),
				i(o, "ore_harvest_level", -1), Integer.parseInt(o.get("color").getAsString(), 16), armor, tool);
	}

	private static int i(JsonObject o, String k, int def) { return o.has(k) ? o.get(k).getAsInt() : def; }

	private static float f(JsonObject o, String k, float def) { return o.has(k) ? o.get(k).getAsFloat() : def; }

	private static double d(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsDouble() : 0; }
}
