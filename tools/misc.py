# Executed by generate_assets.py (shares its globals).
# Non-metal ores (sulfur, phosphorite, potash, tar), their materials, storage blocks, roads, tar fluid,
# V.T.N.T., phosphorus lamp, lighters, potash fertilizer.

def loot(block, pools):
    write(DATA / f"{NS}/loot_tables/blocks/{block}.json", {
        "type": "minecraft:block", "pools": pools, "random_sequence": f"{NS}:blocks/{block}"})


def silk_or(block, entry):
    return {"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": f"{NS}:{block}",
         "conditions": [{"condition": "minecraft:match_tool", "predicate": {"enchantments": [
             {"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
        entry]}


def counted(item, count, fortune=True):
    fns = [{"function": "minecraft:set_count", "count": count}]
    if fortune:
        fns.append({"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"})
    fns.append({"function": "minecraft:explosion_decay"})
    return {"type": "minecraft:item", "name": item, "functions": fns}


NO_SILK = {"condition": "minecraft:inverted", "term": {"condition": "minecraft:match_tool", "predicate": {
    "enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}}

# material -> (ore texture, drop item, drop count) - 1.12.2 ModBlocks drops
MISC_ORES = {"sulfur": ("sulfur_ore", "sulfur_dust", 4), "phosphorite": ("phosphorite_ore", "phosphorus", 3),
             "potash": ("potash_ore", "potash", 3)}
for mat, (texture, drop, count) in MISC_ORES.items():
    for variant, filler in (("stone", "minecraft:block/stone"), ("deepslate", "minecraft:block/deepslate")):
        name = f"{mat}_ore" if variant == "stone" else f"{mat}_deepslate_ore"
        write(ASSETS / f"models/block/{name}.json", {"parent": f"{NS}:block/ore", "textures": {
            "particle": filler, "filler": filler, "vein": f"{NS}:block/{texture}"}})
        write(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})
        write(ASSETS / f"models/item/{name}.json", {"parent": f"{NS}:block/{name}"})
        loot(name, [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [silk_or(name, counted(f"{NS}:{drop}", count))]}])
        tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{name}")
        tag("blocks", "minecraft:needs_stone_tool", f"{NS}:{name}")
        tag("blocks", f"forge:ores/{mat}", f"{NS}:{name}")
        tag("items", f"forge:ores/{mat}", f"{NS}:{name}")
        tag("blocks", f"forge:ores_in_ground/{variant}", f"{NS}:{name}")
        tag("items", f"forge:ores_in_ground/{variant}", f"{NS}:{name}")
    tag("blocks", "forge:ores", f"#forge:ores/{mat}")
    tag("items", "forge:ores", f"#forge:ores/{mat}")

# tar ore: forms when liquid tar cools down; drops 2 tar + 50% chance of 2 bitumen
cube_block("tar_ore", f"{NS}:block/tar_ore")
loot("tar_ore", [
    {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [silk_or("tar_ore", counted(f"{NS}:tar", 2))]},
    {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [NO_SILK, {"condition": "minecraft:random_chance", "chance": 0.5}],
     "entries": [counted(f"{NS}:bitumen", 2, fortune=False)]}])
for t in ("minecraft:mineable/pickaxe", "minecraft:needs_stone_tool", "forge:ores/tar"):
    tag("blocks", t, f"{NS}:tar_ore")
tag("items", "forge:ores/tar", f"{NS}:tar_ore")
tag("blocks", "forge:ores", "#forge:ores/tar")
tag("items", "forge:ores", "#forge:ores/tar")

# materials
MISC_ITEMS = {"sulfur_dust": "dust_sulfur", "phosphorus": "phosphorus", "potash": "potash", "tar": "tar",
              "bitumen": "bitumen", "potash_fertilizer": "potash_fertilizer"}
for name, texture in MISC_ITEMS.items():
    item_model(name, f"{NS}:item/{texture}")
for name in ("flint_and_ignatius", "flint_and_vulcanite"):
    item_model(name, f"{NS}:item/gadgets/{name}")
for t, item in (("forge:dusts/sulfur", "sulfur_dust"), ("forge:dusts/phosphorus", "phosphorus"),
                ("forge:dusts/potash", "potash"), ("forge:dusts/bitumen", "bitumen"), ("forge:tar", "tar")):
    tag("items", t, f"{NS}:{item}")
for d in ("sulfur", "phosphorus", "potash", "bitumen"):
    tag("items", "forge:dusts", f"#forge:dusts/{d}")

# storage blocks
for name, mat in (("sulfur_block", "sulfur"), ("bitumen_block", "bitumen"), ("charcoal_block", "charcoal")):
    cube_block(name, f"{NS}:block/{name}")
    self_drop(name)
    tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{name}")
    tag("blocks", "minecraft:needs_stone_tool", f"{NS}:{name}")
    tag("blocks", f"forge:storage_blocks/{mat}", f"{NS}:{name}")
    tag("items", f"forge:storage_blocks/{mat}", f"{NS}:{name}")
    tag("blocks", "forge:storage_blocks", f"#forge:storage_blocks/{mat}")
    tag("items", "forge:storage_blocks", f"#forge:storage_blocks/{mat}")

# roads (horizontal facing; the stripes run along the facing)
for name, top in (("road_block", "road"), ("striped_road_block", "road_striped")):
    write(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/cube_top", "textures": {
        "particle": f"{NS}:block/road", "top": f"{NS}:block/{top}", "side": f"{NS}:block/road"}})
    write(ASSETS / f"blockstates/{name}.json", {"variants": {
        f"facing={f}": ({"model": f"{NS}:block/{name}", "y": 90} if f in ("east", "west") else {"model": f"{NS}:block/{name}"})
        for f in ("north", "south", "east", "west")}})
    write(ASSETS / f"models/item/{name}.json", {"parent": f"{NS}:block/{name}"})
    self_drop(name)
    tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{name}")

# V.T.N.T.
write(ASSETS / "models/block/vulcanite_tnt.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "bottom": f"{NS}:block/vtnt_bottom", "top": f"{NS}:block/vtnt_top", "side": f"{NS}:block/vtnt_front"}})
write(ASSETS / "blockstates/vulcanite_tnt.json", {"variants": {
    f"unstable={u}": {"model": f"{NS}:block/vulcanite_tnt"} for u in ("false", "true")}})
write(ASSETS / "models/item/vulcanite_tnt.json", {"parent": f"{NS}:block/vulcanite_tnt"})
loot("vulcanite_tnt", [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": f"{NS}:vulcanite_tnt"}],
                        "conditions": [{"condition": "minecraft:block_state_property", "block": f"{NS}:vulcanite_tnt",
                                        "properties": {"unstable": "false"}},
                                       {"condition": "minecraft:survives_explosion"}]}])

# phosphorus lamp (Cubik Studio models by Matpac)
for part in ("ground", "wall", "hanging"):
    m = json.load(open(OLD / f"models/block/lamp_{part}.json", encoding="utf-8"))
    m.pop("__comment", None)
    m["textures"] = {k: v.replace("metallurgy:blocks/", f"{NS}:block/") for k, v in m["textures"].items()}
    m["render_type"] = "minecraft:cutout"
    for el in m.get("elements", []):
        el.pop("__comment", None)
    write(ASSETS / f"models/block/lamp_{part}.json", m)
write(ASSETS / "blockstates/phosphorus_lamp.json", {"variants": {
    "facing=up": {"model": f"{NS}:block/lamp_ground"}, "facing=down": {"model": f"{NS}:block/lamp_hanging"},
    "facing=east": {"model": f"{NS}:block/lamp_wall"}, "facing=south": {"model": f"{NS}:block/lamp_wall", "y": 90},
    "facing=west": {"model": f"{NS}:block/lamp_wall", "y": 180}, "facing=north": {"model": f"{NS}:block/lamp_wall", "y": 270}}})
write(ASSETS / "models/item/phosphorus_lamp.json", {"parent": f"{NS}:block/lamp_ground"})
self_drop("phosphorus_lamp")
tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:phosphorus_lamp")
tag("blocks", "minecraft:needs_stone_tool", f"{NS}:phosphorus_lamp")

# liquid tar
write(ASSETS / "models/block/tar.json", {"textures": {"particle": f"{NS}:block/molten_metal_still"}})
write(ASSETS / "blockstates/tar.json", {"variants": {"": {"model": f"{NS}:block/tar"}}})
write(ASSETS / "models/item/tar_bucket.json", {"parent": "forge:item/bucket_drip", "loader": "forge:fluid_container",
                                                "fluid": f"{NS}:tar", "apply_tint": True})
tag("fluids", f"{NS}:tar", f"{NS}:tar", f"{NS}:flowing_tar")

# ---- recipes
def shapeless(name, ingredients, result, count=1, cat="misc"):
    r = {"item": result}
    if count != 1:
        r["count"] = count
    write(DATA / f"{NS}/recipes/{name}.json", {"type": "minecraft:crafting_shapeless", "category": cat,
                                                 "ingredients": ingredients, "result": r})


def shaped(name, pattern, key, result, count=1, cat="misc"):
    r = {"item": result}
    if count != 1:
        r["count"] = count
    write(DATA / f"{NS}/recipes/{name}.json", {"type": "minecraft:crafting_shaped", "category": cat,
                                                 "pattern": pattern, "key": key, "result": r})


T = lambda t: {"tag": t}
I = lambda i: {"item": i}
shapeless("gadget/thermite_dust", [T("forge:dusts/potash"), T("forge:dusts/iron"), T("forge:dusts/sulfur")], f"{NS}:thermite_dust")
shapeless("gadget/ignatius_fuel", [I(f"{NS}:thermite_dust"), T("forge:dusts/ignatius"), T("forge:dusts/phosphorus")], f"{NS}:ignatius_fuel")
shapeless("gadget/flint_and_ignatius", [T("forge:ingots/ignatius"), I("minecraft:flint")], f"{NS}:flint_and_ignatius", cat="equipment")
shapeless("gadget/flint_and_vulcanite", [T("forge:ingots/vulcanite"), I("minecraft:flint")], f"{NS}:flint_and_vulcanite", cat="equipment")
shaped("gadget/phosphorus_lamp", ["SSS", "BPB", "SSS"], {"P": I(f"{NS}:phosphorus"), "S": T("forge:nuggets/steel"),
                                                        "B": I("minecraft:iron_bars")}, f"{NS}:phosphorus_lamp")
shaped("gadget/vulcanite_tnt", ["SGS", "GVG", "SGS"], {"V": T("forge:dusts/vulcanite"), "G": T("forge:gunpowder"),
                                                      "S": T("minecraft:sand")}, f"{NS}:vulcanite_tnt", cat="redstone")
shaped("block/road_block", ["BBB", "BBB", "BBB"], {"B": T("forge:dusts/bitumen")}, f"{NS}:road_block", 32, "building")
shaped("block/striped_road_block", ["BWB", "BWB", "BWB"], {"B": T("forge:dusts/bitumen"), "W": T("forge:dyes/white")},
       f"{NS}:striped_road_block", 16, "building")
shaped("block/bitumen_block", ["II", "II"], {"I": T("forge:dusts/bitumen")}, f"{NS}:bitumen_block", cat="building")
shaped("block/sulfur_block", ["III", "III", "III"], {"I": T("forge:dusts/sulfur")}, f"{NS}:sulfur_block", cat="building")
shaped("block/charcoal_block", ["III", "III", "III"], {"I": I("minecraft:charcoal")}, f"{NS}:charcoal_block", cat="building")
shapeless("bitumen", [I(f"{NS}:bitumen_block")], f"{NS}:bitumen", 4)
shapeless("sulfur_dust", [I(f"{NS}:sulfur_block")], f"{NS}:sulfur_dust", 9)
shapeless("charcoal", [I(f"{NS}:charcoal_block")], "minecraft:charcoal", 9)

for mat, drop in (("tar", "tar"), ("phosphorite", "phosphorus"), ("potash", "potash"), ("sulfur", "sulfur_dust")):
    for rtype, time in (("smelting", 200), ("blasting", 100)):
        write(DATA / f"{NS}/recipes/{rtype}/{drop}_from_ore.json", {
            "type": f"minecraft:{rtype}", "category": "misc", "ingredient": T(f"forge:ores/{mat}"),
            "result": f"{NS}:{drop}", "experience": 0.5, "cookingtime": time})
    crushing(f"{drop}_from_ore", T(f"forge:ores/{mat}"), f"{NS}:{drop}", 4, 0.75)
crushing("potash_fertilizer", I(f"{NS}:potash"), f"{NS}:potash_fertilizer", 1, 1.0)

# ---- worldgen: misc ores (1.12.2 config, same overworld height remap as metal ores) + tar lakes
for mat, (size, count, lo, hi) in {"sulfur": (6, UNCOMMON, 0, 15), "phosphorite": (5, UNCOMMON, 0, 100),
                                   "potash": (7, COMMON, 32, 72)}.items():
    write(DATA / f"{NS}/worldgen/configured_feature/ore_{mat}.json", {"type": "minecraft:ore", "config": {
        "size": size, "discard_chance_on_air_exposure": 0.0, "targets": [
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
             "state": {"Name": f"{NS}:{mat}_ore"}},
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
             "state": {"Name": f"{NS}:{mat}_deepslate_ore"}}]}})
    placed(mat, "", "overworld", count, lo, hi, None)

# 1.12.2: 20 in 500 chunks get a tar lake at a random height
write(DATA / f"{NS}/worldgen/configured_feature/tar_lake.json", {"type": "minecraft:lake", "config": {
    "fluid": {"type": "minecraft:simple_state_provider", "state": {"Name": f"{NS}:tar", "Properties": {"level": "0"}}},
    "barrier": {"type": "minecraft:simple_state_provider", "state": {"Name": "minecraft:stone"}}}})
write(DATA / f"{NS}/worldgen/placed_feature/tar_lake.json", {"feature": f"{NS}:tar_lake", "placement": [
    {"type": "minecraft:rarity_filter", "chance": 25},
    {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": -48},
                                                  "max_inclusive": {"below_top": 0}}},
    {"type": "minecraft:environment_scan", "direction_of_search": "down", "max_steps": 32,
     "target_condition": {"type": "minecraft:all_of", "predicates": [
         {"type": "minecraft:not", "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}},
         {"type": "minecraft:inside_world_bounds", "offset": [0, -5, 0]}]},
     "allowed_search_condition": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}},
    {"type": "minecraft:biome"}]})
write(DATA / f"{NS}/forge/biome_modifier/tar_lake.json", {"type": "forge:add_features", "biomes": OVERWORLD,
                                                         "features": f"{NS}:tar_lake", "step": "lakes"})
print("misc worldgen:", *(f"{f}: {c}/chunk y{lo}..{hi}" for f, c, lo, hi in worldgen_summary[-3:]), sep="\n  ")

MISC_EN = ({
    "itemGroup.metallurgy.special": "Metallurgy: Gadgets",
    "block.metallurgy.sulfur_deepslate_ore": "Deepslate Sulfur Ore",
    "block.metallurgy.phosphorite_deepslate_ore": "Deepslate Phosphorite Ore",
    "block.metallurgy.potash_deepslate_ore": "Deepslate Potash Ore",
    "block.metallurgy.charcoal_block": "Block of Charcoal",
    "block.metallurgy.tar": "Liquid Tar",
    "item.metallurgy.tar_bucket": "Bucket of Liquid Tar",
    "entity.metallurgy.vulcanite_tnt": "Primed V.T.N.T.",
})
