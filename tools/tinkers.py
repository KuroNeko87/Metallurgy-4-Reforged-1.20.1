# Executed by generate_assets.py (shares its globals; runs after spartan.py, which defines ingot_palette).
# Tinkers' Construct integration data: molten metal fluids assets, smeltery melting/casting/alloying recipes,
# tool materials (stats, traits, render info and part textures) and the data driven ported traits.
# Part textures are Tinkers' Construct's greyscale part textures (MIT, tools/tinkers/base) recoloured exactly like
# Tinkers' own "grey_to_color" generator, with a palette taken from the metal's ingot.

TINKERS = Path(__file__).resolve().parent / "tinkers"
TC = "tconstruct"
TC_LOADED = {"type": "forge:mod_loaded", "modid": TC}
TC_FLUIDS = {"copper", "tin", "zinc", "silver", "platinum", "osmium", "bronze", "brass", "electrum", "steel", "hepatizon"}
TC_MATERIALS = {"copper", "bronze", "electrum", "hepatizon", "platinum", "silver", "steel"}
EXTRA_MATERIALS = {  # 1.12.2 gave these Tinkers materials even though they have no Metallurgy tools
    "alduorite": {"durability": 600, "speed": 14.0, "attack": 5.0, "level": 4, "handle": 0.55, "handle_dur": 215, "extra": 40},
    "infuscolium": {"durability": 180, "speed": 25.0, "attack": 6.0, "level": 3, "handle": 0.45, "handle_dur": 190, "extra": 15},
    "rubracium": {"durability": 300, "speed": 6.0, "attack": 3.0, "level": 3, "handle": 0.75, "handle_dur": 300, "extra": 47},
}
# 1.12.2 SetTinkerTraits, mapped onto Tinkers 3 modifiers ("default" = every part)
TRAITS = {
    "midasium": {"default": ["tconstruct:writable", "metallurgy:duplication"]},
    "ignatius": {"tconstruct:head": [("metallurgy:vulcan", 1), "tconstruct:autosmelt"]},
    "vulcanite": {"tconstruct:head": [("metallurgy:vulcan", 2), "tconstruct:autosmelt"], "tconstruct:handle": ["tconstruct:scorching"]},
    "eximite": {"tconstruct:head": ["tconstruct:enderference"]},
    "vyroxeres": {"default": ["tconstruct:venom"]},
    "damascus_steel": {"tconstruct:head": ["tconstruct:dense"], "default": ["tconstruct:ductile"]},
    "shadow_iron": {"default": ["metallurgy:obscure"]},
    "sanguinite": {"tconstruct:head": ["metallurgy:life_steal"], "tconstruct:handle": ["metallurgy:life_steal"]},
    "tartarite": {"tconstruct:head": ["metallurgy:withering"]},
    "desichalkos": {"tconstruct:binding": ["metallurgy:king_dice"]},
    "deep_iron": {"default": ["metallurgy:opistognathus"]},
}
MODIFIER_EN = {
    "life_steal": ("Life Steal", "Thirsty for blood", "Hits have a 20% chance (more with luck) to heal you for 40% of the damage dealt"),
    "king_dice": ("King's Dice", "Roll the dice!", "Every hit gives the target a random effect for 4 seconds, good or bad"),
    "duplication": ("Duplication", "Twice the gold", "Mobs killed with this tool have a 50% chance to drop their loot twice"),
    "withering": ("Withering", "From the depths of Tartarus", "Hits have a 20% chance to wither the target"),
    "obscure": ("Obscure", "Shadows follow", "Hits blind the target for a moment"),
    "vulcan": ("Vulcan", "Forged in the Nether", "Sets the target on fire, longer with each level"),
    "opistognathus": ("Opistognathus", "Born in the deep", "Mines three times faster underwater"),
}


def tc_temperature(m):
    lvl = m.get("ore_harvest_level", -1)
    if lvl is None or lvl <= 0:
        lvl = m.get("tool_stats", {}).get("harvest_level", 2)
    return 500 + 100 * max(1, lvl)


def tag_filled(tagname):
    return {"type": "mantle:tag_filled", "tag": tagname}


def tc_recipe(path, recipe, *conditions):
    recipe = dict(recipe)
    recipe["conditions"] = [TC_LOADED] + list(conditions)
    write(DATA / f"{NS}/recipes/tinkers/{path}.json", recipe)


metal_by_name = {m["name"]: m for m in metals}
fluid_metals = [m["name"] for m in metals if m["name"] not in TC_FLUIDS]
tc_en = {}

# ---- molten fluids (assets + tags)
for name in fluid_metals:
    fid = f"molten_{name}"
    title = tc_en.setdefault(f"material.{NS}.{name}", name.replace("_", " ").title())
    write(ASSETS / f"models/block/{fid}.json", {"textures": {"particle": f"{TC}:fluid/molten/still"}})
    write(ASSETS / f"blockstates/{fid}.json", {"variants": {"": {"model": f"{NS}:block/{fid}"}}})
    write(ASSETS / f"models/item/{fid}_bucket.json", {"parent": "forge:item/bucket_drip", "loader": "forge:fluid_container",
                                                      "fluid": f"{NS}:{fid}", "apply_tint": True})
    tc_en[f"fluid.{NS}.{fid}"] = f"Molten {title}"
    tc_en[f"fluid_type.{NS}.{fid}"] = f"Molten {title}"
    tc_en[f"block.{NS}.{fid}"] = f"Molten {title}"
    tc_en[f"item.{NS}.{fid}_bucket"] = f"Molten {title} Bucket"
    entries = [{"id": f"{NS}:{fid}", "required": False}, {"id": f"{NS}:flowing_{fid}", "required": False}]
    write(DATA / f"forge/tags/fluids/{fid}.json", {"replace": False, "values": entries})
tc_metal_tooltip = [{"id": f"#forge:molten_{n}", "required": False} for n in fluid_metals]
write(DATA / f"{TC}/tags/fluids/tooltips/metal.json", {"replace": False, "values": tc_metal_tooltip})

# ---- smeltery recipes for every Metallurgy metal (Tinkers already covers the TC_FLUIDS metals itself)
TOOL_COST = {"pickaxe": 3, "axe": 3, "shovel": 1, "sword": 2, "hoe": 2}
ARMOR_COST = {"helmet": 5, "chestplate": 8, "leggings": 7, "boots": 4}
for name in fluid_metals:
    m = metal_by_name[name]
    t = tc_temperature(m)
    fluid = f"forge:molten_{name}"
    for kind, tagname, amount, time in (("ingot", f"forge:ingots/{name}", 90, 60), ("nugget", f"forge:nuggets/{name}", 10, 20),
                                        ("block", f"forge:storage_blocks/{name}", 810, 179), ("dust", f"forge:dusts/{name}", 90, 45)):
        tc_recipe(f"melting/{name}/{kind}", {"type": f"{TC}:melting", "ingredient": {"tag": tagname},
                                             "result": {"amount": amount, "tag": fluid}, "temperature": t, "time": time}, tag_filled(tagname))
    for kind, tagname, amount, time in (("ore", f"forge:ores/{name}", 180, 150), ("raw", f"forge:raw_materials/{name}", 90, 90),
                                        ("raw_block", f"forge:storage_blocks/raw_{name}", 810, 359)):
        tc_recipe(f"melting/{name}/{kind}", {"type": f"{TC}:ore_melting", "ingredient": {"tag": tagname}, "rate": "metal",
                                             "result": {"amount": amount, "tag": fluid}, "temperature": t, "time": time}, tag_filled(tagname))
    # tools and armor melt back (less when damaged)
    for piece, cost in list(TOOL_COST.items()) + list(ARMOR_COST.items()):
        item = f"{NS}:{name}_{piece}"
        if (ASSETS / f"models/item/{name}_{piece}.json").exists():
            tc_recipe(f"melting/{name}/{piece}", {"type": f"{TC}:damagable_melting", "ingredient": {"item": item},
                                                  "result": {"amount": 90 * cost, "tag": fluid, "unit_size": 10},
                                                  "temperature": t, "time": 40 + 15 * cost})
    # casting
    ingot_tag = f"forge:ingots/{name}"
    for cast, consumed in (("multi_use", False), ("single_use", True)):
        r = {"type": f"{TC}:casting_table", "cast": {"tag": f"{TC}:casts/{cast}/ingot"}, "cooling_time": 60,
             "fluid": {"amount": 90, "tag": fluid}, "result": {"tag": ingot_tag}}
        if consumed:
            r["cast_consumed"] = True
        tc_recipe(f"casting/{name}/ingot_{cast}", r, tag_filled(ingot_tag))
        r = {"type": f"{TC}:casting_table", "cast": {"tag": f"{TC}:casts/{cast}/nugget"}, "cooling_time": 20,
             "fluid": {"amount": 10, "tag": fluid}, "result": {"tag": f"forge:nuggets/{name}"}}
        if consumed:
            r["cast_consumed"] = True
        tc_recipe(f"casting/{name}/nugget_{cast}", r, tag_filled(f"forge:nuggets/{name}"))
    tc_recipe(f"casting/{name}/block", {"type": f"{TC}:casting_basin", "cooling_time": 179, "fluid": {"amount": 810, "tag": fluid},
                                        "result": {"tag": f"forge:storage_blocks/{name}"}}, tag_filled(f"forge:storage_blocks/{name}"))

# ---- smeltery alloys (same ratios as the alloyer; Tinkers already alloys bronze, brass and electrum)
for a, na, b, nb, out, nout, _xp in ALLOYS:
    if out in ("bronze", "brass", "electrum", "hepatizon"):
        continue
    temps = [tc_temperature(metal_by_name[x]) if x in metal_by_name else 800 for x in (a, b, out)]
    tc_recipe(f"alloys/{out}", {"type": f"{TC}:alloy", "inputs": [{"amount": 90 * na, "tag": f"forge:molten_{a}"},
                                                                  {"amount": 90 * nb, "tag": f"forge:molten_{b}"}],
                                "result": {"amount": 90 * nout, "tag": f"forge:molten_{out}"}, "temperature": max(temps)})


# ---- tool materials
def mining_tier(name, level):
    if (m := metal_by_name.get(name)) and "tool_stats" in m:
        return f"{NS}:{name}"
    return {1: "minecraft:stone", 2: "minecraft:iron", 3: "minecraft:diamond", 4: "minecraft:netherite"}.get(level, f"{NS}:level_{level}")


def clamp(v, lo, hi):
    return max(lo, min(hi, v))


def material_stats(name):
    m = metal_by_name[name]
    if name in EXTRA_MATERIALS:
        e = EXTRA_MATERIALS[name]
        dur, speed, attack, level = e["durability"], e["speed"], e["attack"], e["level"]
        handle_dur, handle_dmg, attack_speed = round(e["handle"] - 1, 2), 0.0, 0.0
    else:
        ts = m["tool_stats"]
        dur, speed, attack, level = ts["durability"], ts["efficiency"], ts["damage"], ts["harvest_level"]
        handle_dur = round(clamp((dur - 500) / 4000, -0.15, 0.25), 2)
        handle_dmg = round(clamp(attack / 40, 0, 0.2), 2)
        attack_speed = round(clamp(ts.get("attack_speed", 0) * 0.25, -0.2, 0.3), 2)
    return level, {"stats": {
        f"{TC}:head": {"durability": dur, "melee_attack": attack, "mining_speed": speed, "mining_tier": mining_tier(name, level)},
        f"{TC}:handle": {"durability": handle_dur, "melee_damage": handle_dmg, "melee_speed": attack_speed,
                         "mining_speed": round(clamp((speed - 7) / 50, -0.1, 0.2), 2)},
        f"{TC}:binding": {},
        f"{TC}:limb": {"accuracy": round(clamp((speed - 8) / 40, -0.15, 0.15), 2), "draw_speed": round(clamp(-attack / 40, -0.3, 0), 2),
                       "durability": dur, "velocity": round(clamp(attack / 40, 0, 0.3), 2)},
        f"{TC}:grip": {"accuracy": 0.0, "durability": handle_dur, "melee_damage": attack},
    }}


def grey_palette(name):
    pal = ingot_palette(name)
    lo = min(len(pal) - 1, len(pal) // 5)
    usable = pal[lo:]
    points = [(0, (0, 0, 0))]
    for i, grey in enumerate((63, 102, 140, 178, 216, 255)):
        points.append((grey, usable[round(i / 5 * (len(usable) - 1))]))
    return points


def grey_to_color(img, points):
    px = img.load()
    cache = {}
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            grey = max(r, g, b)
            if grey not in cache:
                for (g0, c0), (g1, c1) in zip(points, points[1:]):
                    if g0 <= grey <= g1:
                        f = (grey - g0) / (g1 - g0) if g1 != g0 else 0
                        cache[grey] = tuple(round(c0[i] + (c1[i] - c0[i]) * f) for i in range(3))
                        break
            nr, ng, nb = cache[grey]
            if grey > 0:  # Tinkers scales channels that were below the grey value
                nr = nr * r // grey if r < grey else nr
                ng = ng * g // grey if g < grey else ng
                nb = nb * b // grey if b < grey else nb
            px[x, y] = (nr, ng, nb, a)
    return img


tc_materials = [n for n in [m["name"] for m in metals if "tool_stats" in m] + list(EXTRA_MATERIALS) if n not in TC_MATERIALS]
base_textures = sorted((TINKERS / "base").rglob("*.png"))
for order, name in enumerate(tc_materials):
    level, stats = material_stats(name)
    mid = f"{NS}:{name}"
    write(DATA / f"{NS}/tinkering/materials/definition/{name}.json",
          {"craftable": False, "hidden": False, "sortOrder": 10 + order, "tier": clamp(level, 1, 4)})
    write(DATA / f"{NS}/tinkering/materials/stats/{name}.json", stats)
    traits = TRAITS.get(name)
    if traits:
        out = {}
        for part, mods in traits.items():
            entries = [{"level": mod[1], "name": mod[0]} if isinstance(mod, tuple) else {"level": 1, "name": mod} for mod in mods]
            if part == "default":
                out["default"] = entries
            else:
                out.setdefault("perStat", {})[part] = entries
        write(DATA / f"{NS}/tinkering/materials/traits/{name}.json", out)
    fluid = f"forge:molten_{name}"
    t = tc_temperature(metal_by_name[name])
    tc_recipe(f"materials/casting/{name}", {"type": f"{TC}:material_fluid", "fluid": {"amount": 90, "tag": fluid},
                                            "output": mid, "temperature": t})
    tc_recipe(f"materials/melting/{name}", {"type": f"{TC}:material_melting", "input": mid,
                                            "result": {"amount": 90, "tag": fluid}, "temperature": t})
    for kind, tagname, needed, value in (("ingot", f"forge:ingots/{name}", 1, 1), ("nugget", f"forge:nuggets/{name}", 9, 1)):
        tc_recipe(f"materials/{name}/{kind}", {"type": f"{TC}:material", "ingredient": {"tag": tagname}, "material": mid,
                                               "needed": needed, "value": value}, tag_filled(tagname))
    tc_recipe(f"materials/{name}/block", {"type": f"{TC}:material", "ingredient": {"tag": f"forge:storage_blocks/{name}"},
                                          "leftover": {"count": 1, "tag": f"forge:ingots/{name}"}, "material": mid,
                                          "needed": 1, "value": 9}, tag_filled(f"forge:storage_blocks/{name}"))
    # render info + part textures
    points = grey_palette(name)
    color = metal_by_name[name].get("color", "7F7F7F")
    color = color if isinstance(color, str) else f"{color & 0xFFFFFF:06X}"
    write(ASSETS / f"tinkering/materials/{name}.json", {
        "color": "FF" + color.lstrip("#").upper()[-6:], "fallbacks": ["metal"],
        "generator": {"supported_stats": [f"{TC}:head", f"{TC}:handle", f"{TC}:binding", f"{TC}:repair_kit", f"{TC}:limb", f"{TC}:grip"],
                      "transformer": {"type": f"{TC}:recolor_sprite", "color_mapping": {"type": f"{TC}:grey_to_color", "palette": [
                          {"grey": g, "color": "FF%02X%02X%02X" % c} for g, c in points]}}}})
    for base in base_textures:
        rel = base.relative_to(TINKERS / "base")
        dst = ROOT / f"assets/{TC}/textures" / rel.parent / f"{rel.stem}_{NS}_{name}.png"
        dst.parent.mkdir(parents=True, exist_ok=True)
        grey_to_color(Image.open(base).convert("RGBA"), points).save(dst)
        meta = base.with_name(base.name + ".mcmeta")
        if meta.exists():
            shutil.copy(meta, dst.with_name(dst.name + ".mcmeta"))
    title = name.replace("_", " ").title()
    tc_en[f"material.{NS}.{name}"] = title
    tc_en[f"material.{NS}.{name}.flavor"] = "Metallurgy metal"

# ---- data driven traits
write(DATA / f"{NS}/tinkering/modifiers/withering.json", {"level_display": f"{TC}:default", "tooltip_display": "always", "modules": [
    {"type": f"{TC}:mob_effect", "chance": {"flat": 0.2}, "effect": "minecraft:wither", "level": {"flat": 2.0}, "time": {"flat": 30.0}}]})
write(DATA / f"{NS}/tinkering/modifiers/obscure.json", {"level_display": f"{TC}:default", "tooltip_display": "always", "modules": [
    {"type": f"{TC}:mob_effect", "chance": {"flat": 1.0}, "effect": "minecraft:blindness", "level": {"flat": 3.0}, "time": {"flat": 30.0}}]})
write(DATA / f"{NS}/tinkering/modifiers/vulcan.json", {"level_display": f"{TC}:default", "tooltip_display": "always", "modules": [
    {"type": f"{TC}:fiery_attack", "seconds": {"flat": 1.0, "each_level": 2.0}}]})
write(DATA / f"{NS}/tinkering/modifiers/opistognathus.json", {"level_display": f"{TC}:default", "tooltip_display": "always", "modules": [
    {"type": f"{TC}:conditional_mining_speed", "formula": ["$speed", "$bonus", "*"], "percent": False, "require_effective": True,
     "variables": {"bonus": {"type": f"{TC}:entity", "entity_type": f"{TC}:conditional", "condition_type": "mantle:eyes_in_water",
                             "if_true": 3.0, "if_false": 1.0, "fallback": 1.0}}}]})
for mid, (nm, flavor, desc) in MODIFIER_EN.items():
    tc_en[f"modifier.{NS}.{mid}"] = nm
    tc_en[f"modifier.{NS}.{mid}.flavor"] = flavor
    tc_en[f"modifier.{NS}.{mid}.description"] = desc

# ---- molten thermite (1.12.2 ModFluids.THERMITE): fuel hotter than blazing blood, made by melting thermite dust
# 1.12.2: registerSmelteryFuel(50 mB, 100 ticks), fluid temperature 4000; 1 dust -> 1000 mB at 400 degrees.
# Tinkers 3 fuel "rate" follows its own lava (1000 -> 10) and blazing blood (1500 -> 15) entries.
fid = "molten_thermite"
write(ASSETS / f"models/block/{fid}.json", {"textures": {"particle": f"{TC}:fluid/molten/still"}})
write(ASSETS / f"blockstates/{fid}.json", {"variants": {"": {"model": f"{NS}:block/{fid}"}}})
write(ASSETS / f"models/item/{fid}_bucket.json", {"parent": "forge:item/bucket_drip", "loader": "forge:fluid_container",
                                                  "fluid": f"{NS}:{fid}", "apply_tint": True})
write(DATA / f"forge/tags/fluids/{fid}.json", {"replace": False, "values": [
    {"id": f"{NS}:{fid}", "required": False}, {"id": f"{NS}:flowing_{fid}", "required": False}]})
for k in (f"fluid.{NS}.{fid}", f"fluid_type.{NS}.{fid}", f"block.{NS}.{fid}"):
    tc_en[k] = "Molten Thermite"
tc_en[f"item.{NS}.{fid}_bucket"] = "Molten Thermite Bucket"
tc_recipe("fuel/thermite", {"type": f"{TC}:melting_fuel", "duration": 100, "fluid": {"amount": 50, "tag": f"forge:{fid}"},
                            "rate": 40, "temperature": 4000})
tc_recipe("melting/thermite/dust", {"type": f"{TC}:melting", "ingredient": {"item": f"{NS}:thermite_dust"},
                                    "result": {"amount": 1000, "tag": f"forge:{fid}"}, "temperature": 400, "time": 60})

MISC_EN.update(tc_en)
print("tinkers:", len(fluid_metals), "molten metals,", len(tc_materials), "materials,", len(tc_materials) * len(base_textures), "part textures")
