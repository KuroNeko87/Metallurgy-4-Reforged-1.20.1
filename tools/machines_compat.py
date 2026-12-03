# Executed by generate_assets.py (shares its globals; runs after machines.py, which defines ALLOYS).
# Recipes for other mods' machines (Mekanism, Thermal Expansion, Create, Immersive Engineering). Data only: every
# recipe has a forge:mod_loaded condition, so nothing happens without the mod. Formats taken from each mod's
# 1.20.1 generated recipes. Metals and alloys a mod already processes itself (through forge tags) are skipped.

def loaded(modid):
    return {"type": "forge:mod_loaded", "modid": modid}


def compat(mod, path, recipe):
    recipe = dict(recipe)
    recipe["conditions"] = [loaded(mod)] + recipe.get("conditions", [])
    write(DATA / f"{NS}/recipes/compat/{mod}/{path}.json", recipe)


def item_exists(item):
    return (ASSETS / f"models/item/{item}.json").exists()


ore_metals = [m["name"] for m in metals if m.get("ore_harvest_level", -1) >= 0 and m["name"] not in VANILLA_BASED
              and item_exists(f"{m['name']}_dust")]
dust_metals = [m["name"] for m in metals if item_exists(f"{m['name']}_dust") and item_exists(f"{m['name']}_ingot")]
alloys = [(a, na, b, nb, out, nout) for a, na, b, nb, out, nout, _xp in ALLOYS]
compat_counts = {}


def count(mod):
    compat_counts[mod] = compat_counts.get(mod, 0) + 1


# ---------------------------------------------------------------- Mekanism (10.4, 1.20.1)
MEK = "mekanism"
MEK_SKIP = {"copper", "tin", "osmium"}
for name in dust_metals:
    if name in MEK_SKIP:
        continue
    dust = {"item": f"{NS}:{name}_dust"}
    compat(MEK, f"{name}/dust_from_ingot", {"type": "mekanism:crushing", "input": {"ingredient": {"tag": f"forge:ingots/{name}"}},
                                             "output": dust}); count(MEK)
    if name in ore_metals:
        compat(MEK, f"{name}/dust_from_ore", {"type": "mekanism:enriching", "input": {"ingredient": {"tag": f"forge:ores/{name}"}},
                                               "output": dict(dust, count=2)}); count(MEK)
        compat(MEK, f"{name}/dust_from_raw", {"type": "mekanism:enriching",
                                               "input": {"amount": 3, "ingredient": {"tag": f"forge:raw_materials/{name}"}},
                                               "output": dict(dust, count=4)}); count(MEK)
        compat(MEK, f"{name}/dust_from_raw_block", {"type": "mekanism:enriching",
                                                     "input": {"ingredient": {"tag": f"forge:storage_blocks/raw_{name}"}},
                                                     "output": dict(dust, count=12)}); count(MEK)

# ---------------------------------------------------------------- Thermal Expansion (11, 1.20.1)
TH = "thermal"
TH_SKIP = {"copper", "tin", "silver", "bronze", "electrum"}
for name in dust_metals:
    if name in TH_SKIP:
        continue
    dust, ingot = f"{NS}:{name}_dust", f"{NS}:{name}_ingot"
    compat(TH, f"{name}/pulverizer_ingot", {"type": "thermal:pulverizer", "ingredient": {"tag": f"forge:ingots/{name}"},
                                            "result": [{"item": dust, "count": 1}], "energy_mod": 0.5}); count(TH)
    compat(TH, f"{name}/smelter_dust", {"type": "thermal:smelter", "ingredient": {"tag": f"forge:dusts/{name}"},
                                        "result": [{"item": ingot, "count": 1}], "energy_mod": 0.5}); count(TH)
    if name in ore_metals:
        compat(TH, f"{name}/pulverizer_ore", {"type": "thermal:pulverizer", "ingredient": {"tag": f"forge:ores/{name}"},
                                              "result": [{"item": dust, "chance": 2.0}, {"item": "minecraft:gravel", "chance": 0.2}],
                                              "experience": 0.2}); count(TH)
        compat(TH, f"{name}/pulverizer_raw", {"type": "thermal:pulverizer", "ingredient": {"tag": f"forge:raw_materials/{name}"},
                                              "result": [{"item": dust, "chance": 1.25}], "experience": 0.1}); count(TH)
        compat(TH, f"{name}/smelter_ore", {"type": "thermal:smelter", "ingredient": {"tag": f"forge:ores/{name}"},
                                           "result": [{"item": ingot, "chance": 1.0}, {"item": "thermal:rich_slag", "chance": 0.2}],
                                           "experience": 0.5}); count(TH)
        compat(TH, f"{name}/smelter_raw", {"type": "thermal:smelter", "ingredient": {"tag": f"forge:raw_materials/{name}"},
                                           "result": [{"item": ingot, "chance": 1.5, "locked": True}], "experience": 0.5}); count(TH)
for a, na, b, nb, out, nout in alloys:
    if out in TH_SKIP:
        continue
    compat(TH, f"alloy/{out}", {"type": "thermal:smelter", "ingredients": [
        {"value": [{"tag": f"forge:ingots/{a}"}, {"tag": f"forge:dusts/{a}"}], "count": na},
        {"value": [{"tag": f"forge:ingots/{b}"}, {"tag": f"forge:dusts/{b}"}], "count": nb}],
        "result": [{"item": f"{NS}:{out}_ingot", "count": nout}], "energy": 4000 * nout}); count(TH)

# ---------------------------------------------------------------- Create (6.0, 1.20.1)
CR = "create"
CR_SKIP = {"copper", "tin", "zinc", "osmium", "platinum", "silver"}
for name in dust_metals:
    if name in CR_SKIP:
        continue
    dust = f"{NS}:{name}_dust"
    compat(CR, f"{name}/milling_ingot", {"type": "create:milling", "ingredients": [{"tag": f"forge:ingots/{name}"}],
                                         "processingTime": 150, "results": [{"item": dust}]}); count(CR)
    if name in ore_metals:
        compat(CR, f"{name}/crushing_ore", {"type": "create:crushing", "ingredients": [{"tag": f"forge:ores/{name}"}],
                                            "processingTime": 300, "results": [{"item": dust}, {"chance": 0.75, "item": dust},
                                                                               {"chance": 0.75, "item": "create:experience_nugget"}]}); count(CR)
        compat(CR, f"{name}/crushing_raw", {"type": "create:crushing", "ingredients": [{"tag": f"forge:raw_materials/{name}"}],
                                            "processingTime": 400, "results": [{"item": dust}, {"chance": 0.75, "item": dust},
                                                                               {"chance": 0.75, "item": "create:experience_nugget"}]}); count(CR)
for a, na, b, nb, out, nout in alloys:
    if out == "brass":
        continue
    tier = metal_by_name.get(out, {}).get("tool_stats", {}).get("harvest_level", 2)
    compat(CR, f"mixing/{out}", {"type": "create:mixing", "heatRequirement": "superheated" if tier >= 6 else "heated",
                                 "ingredients": [{"tag": f"forge:ingots/{a}"}] * na + [{"tag": f"forge:ingots/{b}"}] * nb,
                                 "results": [{"count": nout, "item": f"{NS}:{out}_ingot"}]}); count(CR)

# ---------------------------------------------------------------- Immersive Engineering (10, 1.20.1)
IE = "immersiveengineering"
IE_SKIP = {"copper", "tin", "zinc", "osmium", "platinum", "silver", "brass", "bronze", "electrum", "steel"}
for name in dust_metals:
    if name in IE_SKIP:
        continue
    dust_tag, ingot_tag = f"forge:dusts/{name}", f"forge:ingots/{name}"
    compat(IE, f"{name}/crusher_ingot", {"type": "immersiveengineering:crusher", "energy": 3000, "input": {"tag": ingot_tag},
                                         "result": {"tag": dust_tag}, "secondaries": []}); count(IE)
    compat(IE, f"{name}/arc_dust", {"type": "immersiveengineering:arc_furnace", "additives": [], "energy": 51200,
                                    "input": {"tag": dust_tag}, "results": [{"tag": ingot_tag}], "time": 100}); count(IE)
    if name in ore_metals:
        compat(IE, f"{name}/crusher_ore", {"type": "immersiveengineering:crusher", "energy": 6000, "input": {"tag": f"forge:ores/{name}"},
                                           "result": {"base_ingredient": {"tag": dust_tag}, "count": 2}, "secondaries": []}); count(IE)
        compat(IE, f"{name}/crusher_raw", {"type": "immersiveengineering:crusher", "energy": 6000,
                                           "input": {"tag": f"forge:raw_materials/{name}"}, "result": {"tag": dust_tag},
                                           "secondaries": [{"chance": 0.33333334, "output": {"tag": dust_tag}}]}); count(IE)
        compat(IE, f"{name}/crusher_raw_block", {"type": "immersiveengineering:crusher", "energy": 54000,
                                                 "input": {"tag": f"forge:storage_blocks/raw_{name}"},
                                                 "result": {"base_ingredient": {"tag": dust_tag}, "count": 12}, "secondaries": []}); count(IE)
        compat(IE, f"{name}/arc_ore", {"type": "immersiveengineering:arc_furnace", "additives": [], "energy": 102400,
                                       "input": {"tag": f"forge:ores/{name}"}, "results": [{"base_ingredient": {"tag": ingot_tag}, "count": 2}],
                                       "slag": {"tag": "forge:slag"}, "time": 200}); count(IE)
        compat(IE, f"{name}/arc_raw", {"type": "immersiveengineering:arc_furnace", "additives": [], "energy": 25600,
                                       "input": {"tag": f"forge:raw_materials/{name}"}, "results": [{"tag": ingot_tag}],
                                       "secondaries": [{"chance": 0.5, "output": {"tag": ingot_tag}}], "time": 100}); count(IE)
for a, na, b, nb, out, nout in alloys:
    if out in IE_SKIP:
        continue
    def ing(metal, n):
        return {"base_ingredient": {"tag": f"forge:ingots/{metal}"}, "count": n} if n > 1 else {"tag": f"forge:ingots/{metal}"}
    result = {"base_ingredient": {"tag": f"forge:ingots/{out}"}, "count": nout}
    compat(IE, f"alloy_kiln/{out}", {"type": "immersiveengineering:alloy", "input0": ing(a, na), "input1": ing(b, nb),
                                     "result": result, "time": 200}); count(IE)
    compat(IE, f"arc_alloy/{out}", {"type": "immersiveengineering:arc_furnace", "additives": [ing(b, nb)], "energy": 51200,
                                    "input": ing(a, na), "results": [result], "time": 100}); count(IE)

print("machine compat recipes:", compat_counts)
