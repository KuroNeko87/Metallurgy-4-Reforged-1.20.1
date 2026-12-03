#!/usr/bin/env python3
"""
Converts the 1.12.2 Metallurgy 4: Reforged assets into 1.20.1 resources.

Usage: python tools/generate_assets.py <path to the 1.12.2 repo checkout>

The committed output was generated from https://github.com/Davoleo/Metallurgy-4-Reforged, branch master,
commit ef94cb94cfc08ccebe8a0df307ce6b390dcd4704 (21 Apr 2024). Check out that commit to reproduce it (audit CQ-005).
The script ends by running tools/validate_data.py and fails if the output has problems (audit CQ-001).

Writes into src/main/resources (assets/metallurgy + data/...). Safe to re-run: generated files are overwritten.
"""
import json, os, re, shutil, sys
from pathlib import Path

OLD = Path(sys.argv[1]) / "src/main/resources/assets/metallurgy"
ROOT = Path(__file__).resolve().parent.parent / "src/main/resources"
ASSETS = ROOT / "assets/metallurgy"
DATA = ROOT / "data"
NS = "metallurgy"

BLOCK_TYPES = ["block", "engraved_block", "large_bricks", "bricks", "crystals", "hazard_block", "reinforced_glass"]
TOOLS = ["axe", "hoe", "pickaxe", "shovel", "sword"]
ARMOR = ["helmet", "chestplate", "leggings", "boots"]
ITEM_TYPES = ["ingot", "dust", "nugget"]

missing_textures = []
counts = {}


def write(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    key = str(path.relative_to(ROOT)).split(os.sep)[:3]
    counts["/".join(key)] = counts.get("/".join(key), 0) + 1


def tex_exists(ref):
    ns, p = ref.split(":")
    if ns != NS:
        return True
    ok = (ASSETS / "textures" / (p + ".png")).exists()
    if not ok:
        missing_textures.append(ref)
    return ok


# ---------------------------------------------------------------- materials
raw = json.load(open(OLD / "materials.json", encoding="utf-8"))
metals = [m for m in raw if isinstance(m, dict)]
shutil.copy(OLD / "materials.json", ASSETS / "materials.json") if ASSETS.exists() else None
ASSETS.mkdir(parents=True, exist_ok=True)
shutil.copy(OLD / "materials.json", ASSETS / "materials.json")

# ---------------------------------------------------------------- textures (blocks -> block, items -> item)
tex_out = ASSETS / "textures"
if tex_out.exists():
    shutil.rmtree(tex_out)
for src in (OLD / "textures").rglob("*"):
    if src.is_dir():
        continue
    rel = src.relative_to(OLD / "textures")
    parts = list(rel.parts)
    parts[0] = {"blocks": "block", "items": "item"}.get(parts[0], parts[0])
    dst = tex_out.joinpath(*parts)
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy(src, dst)

# ---------------------------------------------------------------- block helpers
blocks = []  # (name, kind, metal-or-None, extra)


def cube_block(name, texture, render_type=None):
    model = {"parent": "minecraft:block/cube_all", "textures": {"all": texture}}
    if render_type:
        model["render_type"] = render_type
    tex_exists(texture)
    write(ASSETS / f"models/block/{name}.json", model)
    write(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})
    write(ASSETS / f"models/item/{name}.json", {"parent": f"{NS}:block/{name}"})


def self_drop(name):
    write(DATA / f"{NS}/loot_tables/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }],
        "random_sequence": f"{NS}:blocks/{name}"
    })


def item_model(name, texture, parent="minecraft:item/generated", old_model=None):
    """old_model: path of the 1.12.2 item model; if it used the "extended" parent (2x scale for 32x32 art), keep it"""
    if old_model is not None and old_model.exists():
        old_parent = json.load(open(old_model)).get("parent", "")
        if old_parent.endswith("extended_handheld"):
            parent = f"{NS}:item/extended_handheld"
        elif old_parent.endswith("extended"):
            parent = f"{NS}:item/extended"
    tex_exists(texture)
    model = {"parent": parent, "textures": {"layer0": texture}}
    # "active" variant (celenegil/electrum toggles, tartarite paragon)
    if old_model is not None and old_model.exists() and "overrides" in json.load(open(old_model)):
        active_name = f"{name}_active"
        active_old = old_model.with_name(f"{old_model.stem}_active.json")
        active_parent = parent
        if active_old.exists():
            p_ = json.load(open(active_old)).get("parent", "")
            active_parent = f"{NS}:item/extended_handheld" if p_.endswith("extended_handheld") else (
                f"{NS}:item/extended" if p_.endswith("extended") else parent)
        active_tex = texture + "_active"
        if tex_exists(active_tex):
            write(ASSETS / f"models/item/{active_name}.json", {"parent": active_parent, "textures": {"layer0": active_tex}})
            model["overrides"] = [{"predicate": {f"{NS}:active": 1}, "model": f"{NS}:item/{active_name}"}]
    write(ASSETS / f"models/item/{name}.json", model)


# "extended" item models: 32x32 item art drawn at 2x (used by tartarite tools and some armor)
for ext in ("extended", "extended_handheld"):
    model = json.load(open(OLD / f"models/item/{ext}.json"))
    model["parent"] = "minecraft:builtin/generated"
    model["gui_light"] = "front"
    write(ASSETS / f"models/item/{ext}.json", model)

# ore base model: stone filler + vein overlay (port of 1.12 metallurgy:ore)
old_ore = json.load(open(OLD / "models/block/ore.json"))
old_ore["parent"] = "minecraft:block/block"
old_ore["render_type"] = "minecraft:cutout_mipped"
write(ASSETS / "models/block/ore.json", old_ore)

# bimetal structure (custom Blockbench model)
bim = json.load(open(OLD / "models/block/bimetal_block.json"))
bim.setdefault("parent", "minecraft:block/block")
bim["render_type"] = "minecraft:cutout"
bim["textures"] = {k: v.replace(f"{NS}:blocks/", f"{NS}:block/") for k, v in bim["textures"].items()}
write(ASSETS / "models/block/bimetal_structure_block.json", bim)
write(ASSETS / "blockstates/bimetal_structure_block.json", {"variants": {"": {"model": f"{NS}:block/bimetal_structure_block"}}})
write(ASSETS / "models/item/bimetal_structure_block.json", {"parent": f"{NS}:block/bimetal_structure_block"})
self_drop("bimetal_structure_block")

tags = {}  # "data/<ns>/tags/<type>/<path>" -> set


def tag(kind, tagid, *values):
    ns, path = tagid.split(":")
    tags.setdefault((ns, kind, path), set()).update(values)


def needs_tag(level):
    return {0: None, 1: "minecraft:needs_stone_tool", 2: "minecraft:needs_iron_tool", 3: "minecraft:needs_diamond_tool",
            4: "forge:needs_netherite_tool"}.get(level, f"{NS}:needs_tier_{min(level, 7)}")


tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:bimetal_structure_block")
tag("blocks", "minecraft:needs_stone_tool", f"{NS}:bimetal_structure_block")

# vanilla iron/gold decorative variants
for vm in ["iron", "gold"]:
    for bt in BLOCK_TYPES[1:]:
        n = f"{vm}_{bt}"
        cube_block(n, f"{NS}:block/{n}", "minecraft:cutout" if bt == "reinforced_glass" else None)
        self_drop(n)
        tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{n}")
        tag("blocks", "minecraft:needs_stone_tool", f"{NS}:{n}")


NETHER_METALS = {"alduorite", "ceruclase", "ignatius", "kalendrite", "lemurite", "lutetium", "midasium", "sanguinite",
                 "shadow_iron", "vulcanite", "vyroxeres"}
END_METALS = {"eximite", "meutoite"}
FILLER = {"stone": "minecraft:block/stone", "deepslate": "minecraft:block/deepslate",
          "netherrack": "minecraft:block/netherrack", "end_stone": "minecraft:block/end_stone"}
ORE_IN_GROUND = {"stone": "forge:ores_in_ground/stone", "deepslate": "forge:ores_in_ground/deepslate",
                 "netherrack": "forge:ores_in_ground/netherrack", "end_stone": "forge:ores_in_ground/end_stone"}
deepslate_names = []
lang_en_extra = {}


def ore_variants(metal):
    if metal in NETHER_METALS:
        return "netherrack", ["netherrack"]
    if metal in END_METALS:
        return "end_stone", ["end_stone"]
    return "stone", ["stone", "deepslate"]


def ore_name(metal, variant):
    return f"{metal}_deepslate_ore" if variant == "deepslate" else f"{metal}_ore"


DYNAORES = Path(__file__).resolve().parent / "dynaores"
# Dynamic Raw Ores file names that differ from Metallurgy's metal names
DYNAORES_NAMES = {"manganese": "mangnanese", "prometheum": "promethium", "vyroxeres": "viroxores"}
raw_names = []

# Metals whose ingot/storage block/ore/raw ore come from vanilla 1.20.1
VANILLA_BASED = {"copper": {"ingot": "minecraft:copper_ingot", "block": "minecraft:copper_block"}}


def ore_drop(block, raw_item):
    """Vanilla iron-ore style loot: silk touch drops the ore, otherwise 1 raw ore affected by Fortune."""
    write(DATA / f"{NS}/loot_tables/blocks/{block}.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"{NS}:{block}",
                 "conditions": [{"condition": "minecraft:match_tool", "predicate": {"enchantments": [
                     {"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
                {"type": "minecraft:item", "name": raw_item, "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                    {"function": "minecraft:explosion_decay"}]}
            ]}]
        }],
        "random_sequence": f"{NS}:blocks/{block}"
    })


def recolor_block(item_png, out_png):
    """Map Dynamic Raw Ores' greyscale fallback block onto the colours of the metal's raw item texture."""
    from PIL import Image
    lum = lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
    import colorsys
    from collections import Counter
    item = Image.open(item_png).convert("RGBA")
    counts = Counter(p[:3] for p in item.getdata() if p[3] > 0)
    hue = lambda c: colorsys.rgb_to_hsv(*(x / 255 for x in c))[0]
    sat = lambda c: colorsys.rgb_to_hsv(*(x / 255 for x in c))[1]
    # keep only the colours of the dominant hue, so multi-coloured items (e.g. orichalcum) give a clean block
    dominant = max((c for c in counts if sat(c) > 0.15), key=lambda c: counts[c], default=None)
    if dominant is not None:
        dh = hue(dominant)
        close = [c for c in counts if sat(c) <= 0.15 or min(abs(hue(c) - dh), 1 - abs(hue(c) - dh)) < 0.2]
    else:
        close = list(counts)
    palette = sorted(set(close), key=lum)
    base = Image.open(DYNAORES / "block/fallback.png").convert("RGBA")
    greys = sorted({p[0] for p in base.getdata() if p[3] > 0})
    # spread the item palette (dark -> light) over the grey levels (dark -> light), skipping the darkest outline shade
    usable = palette[1:] if len(palette) > len(greys) else palette
    mapping = {g: usable[round(i * (len(usable) - 1) / max(1, len(greys) - 1))] for i, g in enumerate(greys)}
    out = Image.new("RGBA", base.size)
    out.putdata([(*mapping[p[0]], p[3]) if p[3] > 0 else p for p in base.getdata()])
    out_png.parent.mkdir(parents=True, exist_ok=True)
    out.save(out_png)


def make_raw_ore(metal):
    src_name = DYNAORES_NAMES.get(metal, metal)
    item_src = DYNAORES / f"item/{src_name}.png"
    if not item_src.exists():
        raise SystemExit(f"missing Dynamic Raw Ores texture for {metal}: {item_src}")
    item_tex = ASSETS / f"textures/item/raw_{metal}.png"
    item_tex.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy(item_src, item_tex)
    block_tex = ASSETS / f"textures/block/raw_{metal}_block.png"
    if (DYNAORES / f"block/{src_name}.png").exists():
        shutil.copy(DYNAORES / f"block/{src_name}.png", block_tex)
    else:
        recolor_block(item_src, block_tex)

    raw, block = f"raw_{metal}", f"raw_{metal}_block"
    item_model(raw, f"{NS}:item/{raw}")
    cube_block(block, f"{NS}:block/{block}")
    self_drop(block)
    tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{block}")
    tag("blocks", "minecraft:needs_stone_tool", f"{NS}:{block}")
    tag("items", f"forge:raw_materials/{metal}", f"{NS}:{raw}")
    tag("items", "forge:raw_materials", f"#forge:raw_materials/{metal}")
    for k in ("blocks", "items"):
        tag(k, f"forge:storage_blocks/raw_{metal}", f"{NS}:{block}")
        tag(k, "forge:storage_blocks", f"#forge:storage_blocks/raw_{metal}")

    write(DATA / f"{NS}/recipes/raw/{block}.json", {
        "type": "minecraft:crafting_shaped", "category": "building", "pattern": ["###", "###", "###"],
        "key": {"#": {"tag": f"forge:raw_materials/{metal}"}}, "result": {"item": f"{NS}:{block}"}})
    write(DATA / f"{NS}/recipes/raw/{raw}_from_block.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"tag": f"forge:storage_blocks/raw_{metal}"}], "result": {"item": f"{NS}:{raw}", "count": 9}})
    for rtype, time in (("smelting", 200), ("blasting", 100)):
        write(DATA / f"{NS}/recipes/{rtype}/{metal}_ingot_from_raw.json", {
            "type": f"minecraft:{rtype}", "category": "misc",
            "ingredient": {"tag": f"forge:raw_materials/{metal}"}, "result": f"{NS}:{metal}_ingot",
            "experience": 0.7, "cookingtime": time})
    raw_names.append(metal)

# ---------------------------------------------------------------- metals
for m in metals:
    name = m["name"]
    ore_level = m.get("ore_harvest_level", -1)
    is_alloy = ore_level < 0
    tier = ore_level if not is_alloy else m.get("tool_stats", {}).get("harvest_level", 1)

    vanilla = VANILLA_BASED.get(name)
    if vanilla:
        is_alloy = True  # no Metallurgy ore/raw ore: vanilla provides them
    ingot_id = vanilla["ingot"] if vanilla else f"{NS}:{name}_ingot"

    for it in ITEM_TYPES:
        n = f"{name}_{it}"
        if vanilla and it == "ingot":
            continue  # forge:ingots/copper already contains the vanilla ingot
        item_model(n, f"{NS}:item/{n}")
        plural = {"ingot": "ingots", "dust": "dusts", "nugget": "nuggets"}[it]
        tag("items", f"forge:{plural}/{name}", f"{NS}:{n}")
        tag("items", f"forge:{plural}", f"#forge:{plural}/{name}")

    for bt in BLOCK_TYPES:
        n = f"{name}_{bt}"
        if vanilla and bt == "block":
            continue
        cube_block(n, f"{NS}:block/{n}", "minecraft:cutout" if bt == "reinforced_glass" else None)
        self_drop(n)
        tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{n}")
        tag("blocks", "minecraft:needs_iron_tool", f"{NS}:{n}")  # 1.12.2: harvest level 2
    if not vanilla:
        tag("blocks", f"forge:storage_blocks/{name}", f"{NS}:{name}_block")
        tag("blocks", "forge:storage_blocks", f"#forge:storage_blocks/{name}")
        tag("items", f"forge:storage_blocks/{name}", f"{NS}:{name}_block")
        tag("items", "forge:storage_blocks", f"#forge:storage_blocks/{name}")
        if tier > 1:
            tag("blocks", "minecraft:beacon_base_blocks", f"{NS}:{name}_block")
    tag("blocks", "forge:glass", f"{NS}:{name}_reinforced_glass")

    if not is_alloy:
        base_variant, variants = ore_variants(name)
        for v in variants:
            n = ore_name(name, v)
            vein = f"{NS}:block/{name}_ore"
            tex_exists(vein)
            write(ASSETS / f"models/block/{n}.json", {"parent": f"{NS}:block/ore", "textures": {
                "particle": FILLER[v], "filler": FILLER[v], "vein": vein}})
            write(ASSETS / f"blockstates/{n}.json", {"variants": {"": {"model": f"{NS}:block/{n}"}}})
            write(ASSETS / f"models/item/{n}.json", {"parent": f"{NS}:block/{n}"})
            ore_drop(n, f"{NS}:raw_{name}")
            tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{n}")
            nt = needs_tag(ore_level)
            if nt:
                tag("blocks", nt, f"{NS}:{n}")
            for k in ("blocks", "items"):
                tag(k, f"forge:ores/{name}", f"{NS}:{n}")
                tag(k, "forge:ores", f"#forge:ores/{name}")
                tag(k, ORE_IN_GROUND[v], f"{NS}:{n}")
            if v == "deepslate":
                deepslate_names.append(name)

        # smelting/blasting ore -> ingot (1.12.2 xp 1.0)
        for rtype, time in (("smelting", 200), ("blasting", 100)):
            write(DATA / f"{NS}/recipes/{rtype}/{name}_ingot_from_ore.json", {
                "type": f"minecraft:{rtype}", "category": "misc",
                "ingredient": {"tag": f"forge:ores/{name}"}, "result": f"{NS}:{name}_ingot",
                "experience": 1.0, "cookingtime": time})

    if not is_alloy:
        make_raw_ore(name)

    # dust -> ingot (xp 0.6)
    for rtype, time in (("smelting", 200), ("blasting", 100)):
        write(DATA / f"{NS}/recipes/{rtype}/{name}_ingot_from_dust.json", {
            "type": f"minecraft:{rtype}", "category": "misc",
            "ingredient": {"tag": f"forge:dusts/{name}"}, "result": ingot_id,
            "experience": 0.6, "cookingtime": time})

    if "tool_stats" in m:
        for t in TOOLS:
            n = f"{name}_{t}"
            item_model(n, f"{NS}:item/tools/{n}", "minecraft:item/handheld", OLD / f"models/item/tool/{t}/{n}.json")
            tag("items", f"minecraft:{t}s", f"{NS}:{n}")
    if "armor_stats" in m:
        for a in ARMOR:
            n = f"{name}_{a}"
            item_model(n, f"{NS}:item/armors/{n}", old_model=OLD / f"models/item/armor/{n}.json")
            tag("items", "minecraft:trimmable_armor", f"{NS}:{n}")
        tex_exists(f"{NS}:models/armor/{name}_layer_1")
        tex_exists(f"{NS}:models/armor/{name}_layer_2")

# ---------------------------------------------------------------- vanilla metal dusts
for vm in ("iron", "gold"):
    n = f"{vm}_dust"
    item_model(n, f"{NS}:item/{n}")
    tag("items", f"forge:dusts/{vm}", f"{NS}:{n}")
    tag("items", "forge:dusts", f"#forge:dusts/{vm}")
    for rtype, time in (("smelting", 200), ("blasting", 100)):
        write(DATA / f"{NS}/recipes/{rtype}/{vm}_ingot_from_dust.json", {
            "type": f"minecraft:{rtype}", "category": "misc",
            "ingredient": {"tag": f"forge:dusts/{vm}"}, "result": f"minecraft:{vm}_ingot",
            "experience": 0.6, "cookingtime": time})

# ---------------------------------------------------------------- recipes (convert 1.12 ore-dict recipes)
ORE_MAP = {"stickWood": "forge:rods/wooden", "plankWood": "minecraft:planks", "logWood": "minecraft:logs",
           "string": "forge:string"}


def conv_ingredient(ing):
    if isinstance(ing, list):
        return [conv_ingredient(i) for i in ing]
    if ing.get("type") == "forge:ore_dict":
        ore = ing["ore"]
        if ore in ORE_MAP:
            return {"tag": ORE_MAP[ore]}
        mt = re.match(r"(ingot|nugget|dust|block)([A-Z].*)", ore)
        if mt:
            kind, metal = mt.groups()
            metal = re.sub(r"(?<!^)([A-Z])", r"_\1", metal).lower()
            plural = {"ingot": "ingots", "nugget": "nuggets", "dust": "dusts", "block": "storage_blocks"}[kind]
            return {"tag": f"forge:{plural}/{metal}"}
        raise ValueError("unmapped ore dict " + ore)
    item = ing["item"]
    data = ing.get("data", 0)
    if (item, data) in FLATTEN:
        return {"item": FLATTEN[(item, data)]}
    if "data" in ing and data != 0:
        # 1.12 metadata has no meaning after the flattening; refuse to guess (audit RES-001)
        raise ValueError(f"unmapped 1.12 metadata {item}:{data}")
    if item.startswith("minecraft:") and item in FLATTEN_NAMES:
        raise ValueError(f"1.12-only item id {item}")
    return {"item": item}


# 1.12 (id, metadata) -> flattened 1.13+ id, for every pair the converted recipes use
FLATTEN = {("minecraft:stonebrick", 0): "minecraft:stone_bricks",
           ("minecraft:stonebrick", 3): "minecraft:chiseled_stone_bricks"}
FLATTEN_NAMES = {k[0] for k in FLATTEN}


def category(result):
    r = result.split(":")[1]
    if any(r.endswith("_" + t) for t in TOOLS):
        return "equipment"
    if any(r.endswith("_" + a) for a in ARMOR):
        return "equipment"
    if any(r.endswith("_" + b) for b in BLOCK_TYPES) or r.endswith("structure_block"):
        return "building"
    return "misc"


SKIP_RECIPES = {"block_copper", "ingot_shapeless_copper"}  # vanilla already has copper ingot <-> block
RESULT_REMAP = {f"{NS}:copper_ingot": "minecraft:copper_ingot"}


def convert_recipe(src: Path, out_name: str):
    if src.stem in SKIP_RECIPES:
        return
    j = json.load(open(src, encoding="utf-8"))
    res = {"item": RESULT_REMAP.get(j["result"]["item"], j["result"]["item"])}
    if j["result"].get("count", 1) != 1:
        res["count"] = j["result"]["count"]
    if j["type"] == "forge:ore_shaped":
        r = {"type": "minecraft:crafting_shaped", "category": category(res["item"]), "pattern": j["pattern"],
             "key": {k: conv_ingredient(v) for k, v in j["key"].items()}, "result": res}
    elif j["type"] == "forge:ore_shapeless":
        r = {"type": "minecraft:crafting_shapeless", "category": category(res["item"]),
             "ingredients": [conv_ingredient(i) for i in j["ingredients"]], "result": res}
    else:
        raise ValueError(j["type"])
    write(DATA / f"{NS}/recipes/{out_name}.json", r)


rec = OLD / "recipes"
for sub in ["generated/block", "generated/item/armor", "generated/item/tool", "generated/item/shapeless",
            "generated/item/dust"]:
    for f in sorted((rec / sub).glob("*.json")):
        convert_recipe(f, sub.split("/")[-1] + "/" + f.stem)
for f in sorted((rec / "generated/item").glob("ingot_*.json")):
    convert_recipe(f, "ingot/" + f.stem)
# Midasium dust + any metal dust -> 2 gold dust (1.12 generated/item/compat, audit PAR-002).
# The bucket_* recipes in that folder had an invalid pattern in 1.12 and never loaded, so they stay out.
for f in sorted((rec / "generated/item/compat").glob("midasium_to_gold_*.json")):
    convert_recipe(f, "dust/" + f.stem)
for n in ["scaffolding"] + [f"{vm}_{bt}" for vm in ("iron", "gold") for bt in BLOCK_TYPES[1:]]:
    convert_recipe(rec / "block" / f"{n}.json", "block/" + n)

# ---------------------------------------------------------------- machines
exec(open(Path(__file__).with_name("machines.py"), encoding="utf-8").read())

# ---------------------------------------------------------------- effects data
write(DATA / f"{NS}/loot_modifiers/tool_effects.json", {"type": f"{NS}:tool_effects", "conditions": []})
write(DATA / "forge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": [f"{NS}:tool_effects"]})
# Ignatius armor water damage: own damage type so the 1.12 death message survives (audit PAR-007)
write(DATA / f"{NS}/damage_type/water_damage.json", {"message_id": f"{NS}.water_damage", "scaling": "never", "exhaustion": 0.0})
tag("damage_type", "minecraft:bypasses_armor", f"{NS}:water_damage")
write(DATA / f"{NS}/recipes/tartarite_paragon.json", {"type": f"{NS}:tartarite_paragon", "category": "equipment"})

# ---------------------------------------------------------------- worldgen
exec(open(Path(__file__).with_name("worldgen.py"), encoding="utf-8").read())

# ---------------------------------------------------------------- misc ores, gadgets
exec(open(Path(__file__).with_name("misc.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("gadgets.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("advancements.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("spartan.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("tinkers.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("machines_compat.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("farmersdelight.py"), encoding="utf-8").read())
exec(open(Path(__file__).with_name("lso.py"), encoding="utf-8").read())

# ---------------------------------------------------------------- tags output
for (ns, kind, path), values in sorted(tags.items()):
    write(DATA / f"{ns}/tags/{kind}/{path}.json", {"replace": False, "values": sorted(values)})

# ---------------------------------------------------------------- lang (.lang -> .json)
KEY_RE = [(re.compile(r"^tile\.metallurgy\.(.+)\.name$"), r"block.metallurgy.\1"),
          (re.compile(r"^item\.metallurgy\.(.+)\.name$"), r"item.metallurgy.\1"),
          (re.compile(r"^itemGroup\.(.+)$"), r"itemGroup.\1")]
EXTRA_EN = {
    "itemGroup.metallurgy.materials": "Metallurgy: Materials",
    "itemGroup.metallurgy.ores": "Metallurgy: Ores",
    "itemGroup.metallurgy.blocks": "Metallurgy: Blocks",
    "itemGroup.metallurgy.tools": "Metallurgy: Tools",
    "itemGroup.metallurgy.armor": "Metallurgy: Armor",
    "itemGroup.metallurgy.machines": "Metallurgy: Machines",
    "tooltip.metallurgy.tier": "Tier: %s",
    "tooltip.metallurgy.paragon": "Paragon: %s",
    "key.categories.metallurgy": "Metallurgy",
    "key.metallurgy.krik_up": "Krik armor: go higher",
    "key.metallurgy.krik_down": "Krik armor: go lower",
    "message.metallurgy.materials_mismatch": "[Metallurgy] This server uses different metal stats (config/metallurgy/materials.json) than your game. Tooltips may show wrong numbers.",
}
def dead_lang_key(k):
    """Keys of 1.12 content that no longer exists (Metallurgy copper, wiki, TiC 2 fluids...): audit RES-004"""
    p = k.split(".")
    if len(p) == 3 and p[1] == NS and p[0] == "item":
        return not (ASSETS / f"models/item/{p[2]}.json").exists()
    if len(p) == 3 and p[1] == NS and p[0] == "block":
        return not (ASSETS / f"blockstates/{p[2]}.json").exists()
    return len(p) == 2 and p[0] == "fluid"  # 1.12 Forge fluid names ("fluid.molten_tin")


for lf in sorted((OLD / "lang").glob("*.lang")):
    out = {}
    for line in lf.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        k, v = line.split("=", 1)
        for rx, rep in KEY_RE:
            if rx.match(k):
                k = rx.sub(rep, k)
                break
        # %s style placeholders are the same; 1.12 used "\n" escapes which json handles as text
        out[k] = v.replace("\\n", "\n").replace("<NL>", "\n")
    if "message.metallurgy.water_damage_death" in out:  # Ignatius armor water damage (audit PAR-007)
        out["death.attack.metallurgy.water_damage"] = out.pop("message.metallurgy.water_damage_death").replace("%s", "%1$s")
    if lf.stem == "en_us":
        for k, v in EXTRA_EN.items():
            out.setdefault(k, v)
        for k, v in MISC_EN.items():
            out[k] = v
        for metal in raw_names:
            mat = out.get(f"material.metallurgy.{metal}.name", metal.replace("_", " ").title())
            out[f"item.metallurgy.raw_{metal}"] = f"Raw {mat}"
            out[f"block.metallurgy.raw_{metal}_block"] = f"Block of Raw {mat}"
        for metal in deepslate_names:
            base = out.get(f"block.metallurgy.{metal}_ore", metal.replace("_", " ").title() + " Ore")
            out[f"block.metallurgy.{metal}_deepslate_ore"] = "Deepslate " + base
    write(ASSETS / f"lang/{lf.stem}.json", dict(sorted((k, v) for k, v in out.items() if not dead_lang_key(k))))

print("written:", json.dumps(counts, indent=1))
print("missing textures:", len(missing_textures))
for t in missing_textures:
    print("  ", t)

# ---------------------------------------------------------------- check the output (audit CQ-001)
import subprocess  # noqa: E402
sys.exit(subprocess.run([sys.executable, str(Path(__file__).with_name("validate_data.py"))]).returncode)
