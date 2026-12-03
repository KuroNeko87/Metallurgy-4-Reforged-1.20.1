# Executed by generate_assets.py (shares its globals). Machines: models, blockstates, loot, tags,
# crafting recipes, sounds, and the machine recipes (ported from the 1.12.2 AlloyerRecipes /
# CrusherRecipes / SublimationRecipes classes).

MACHINES = {"alloyer": "alloyer", "crusher": "crusher", "sublimation_chamber": "sublimation_chamber"}

for machine in MACHINES:
    for prefix in ("", "lit_"):
        old = json.load(open(OLD / f"models/block/{prefix}{machine}.json", encoding="utf-8"))
        old["textures"] = {k: v.replace(f"{NS}:blocks/", f"{NS}:block/") for k, v in old["textures"].items()}
        for v in old["textures"].values():
            tex_exists(v)
        write(ASSETS / f"models/block/{prefix}{machine}.json", old)
    variants = {}
    for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for lit in ("false", "true"):
            v = {"model": f"{NS}:block/{'lit_' if lit == 'true' else ''}{machine}"}
            if rot:
                v["y"] = rot
            variants[f"facing={facing},lit={lit}"] = v
    write(ASSETS / f"blockstates/{machine}.json", {"variants": variants})
    write(ASSETS / f"models/item/{machine}.json", {"parent": f"{NS}:block/{machine}"})
    tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:{machine}")
    tag("blocks", "minecraft:needs_stone_tool", f"{NS}:{machine}")
    convert_recipe(OLD / f"recipes/block/{machine}.json", f"block/{machine}")

self_drop("alloyer")
self_drop("crusher")
# the chamber keeps its metal, fuel and running effect when broken (like 1.12.2)
write(DATA / f"{NS}/loot_tables/blocks/sublimation_chamber.json", {
    "type": "minecraft:block",
    "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0,
        "entries": [{"type": "minecraft:item", "name": f"{NS}:sublimation_chamber", "functions": [
            {"function": "minecraft:copy_nbt", "source": "block_entity", "ops": [
                {"source": k, "target": f"BlockEntityTag.{k}", "op": "replace"}
                for k in ("Items", "FuelTime", "ActiveTime", "Effect")]}]}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]
    }],
    "random_sequence": f"{NS}:blocks/sublimation_chamber"
})

# fuels (recipes come with the potash/sulfur/phosphorus milestone)
item_model("thermite_dust", f"{NS}:item/thermite_dust")
item_model("ignatius_fuel", f"{NS}:item/ignatius_fuel")
tag("items", "forge:dusts/thermite", f"{NS}:thermite_dust")

# sounds
shutil.copy(OLD / "sounds.json", ASSETS / "sounds.json")
if (ASSETS / "sounds").exists():
    shutil.rmtree(ASSETS / "sounds")
shutil.copytree(OLD / "sounds", ASSETS / "sounds")


def metal_input(metal):
    return [{"tag": f"forge:ingots/{metal}"}, {"tag": f"forge:dusts/{metal}"}]


# (first, count, second, count, result, count, xp) - ingot or dust of each input is accepted, like 1.12.2
ALLOYS = [
    ("copper", 3, "tin", 1, "bronze", 4, 1.75),
    ("shadow_iron", 2, "lemurite", 1, "shadow_steel", 3, 1.5),
    ("alduorite", 1, "ceruclase", 1, "inolashite", 2, 1.25),
    ("copper", 3, "zinc", 1, "brass", 4, 1.75),
    ("deep_iron", 3, "infuscolium", 1, "black_steel", 4, 1.75),
    ("iron", 1, "manganese", 2, "steel", 2, 1.5),
    ("iron", 1, "bronze", 2, "damascus_steel", 3, 1.5),
    ("silver", 1, "gold", 1, "electrum", 2, 1.25),
    ("orichalcum", 1, "platinum", 1, "celenegil", 2, 1.25),
    ("kalendrite", 1, "platinum", 1, "amordrine", 2, 1.25),
    ("mithril", 1, "rubracium", 2, "haderoth", 3, 1.5),
    ("adamantine", 1, "atlarus", 1, "tartarite", 1, 1.5),
    ("eximite", 1, "meutoite", 1, "desichalkos", 2, 1.25),
    ("gold", 1, "iron", 1, "angmallen", 2, 1.25),
    ("infuscolium", 1, "steel", 1, "hepatizon", 2, 1.25),
    ("silver", 1, "astral_silver", 1, "quicksilver", 2, 1.25),
    ("lutetium", 1, "osmium", 1, "krik", 2, 1.25),
    ("sanguinite", 1, "alduorite", 1, "etherium", 2, 1.25),
]
for a, ac, b, bc, out, oc, xp in ALLOYS:
    write(DATA / f"{NS}/recipes/alloying/{out}.json", {
        "type": f"{NS}:alloying",
        "inputs": [{"ingredient": metal_input(a), "count": ac}, {"ingredient": metal_input(b), "count": bc}],
        "result": {"item": f"{NS}:{out}_ingot", "count": oc},
        "experience": xp})


def crushing(name, ingredient, result, count, xp):
    out = {"item": result}
    if count != 1:
        out["count"] = count
    write(DATA / f"{NS}/recipes/crushing/{name}.json", {
        "type": f"{NS}:crushing", "ingredient": ingredient, "result": out, "experience": xp})


dust_of = {m["name"]: f"{NS}:{m['name']}_dust" for m in metals}
dust_of.update({"iron": f"{NS}:iron_dust", "gold": f"{NS}:gold_dust"})
has_ore = {m["name"] for m in metals if m.get("ore_harvest_level", -1) >= 0} | {"iron", "gold"}
for metal, dust in dust_of.items():
    crushing(f"{metal}_dust_from_ingot", {"tag": f"forge:ingots/{metal}"}, dust, 1, 0.0)
    if metal in has_ore:
        # 1.12.2: ore -> 2 dusts. Raw ores (new in this port) crush the same way.
        crushing(f"{metal}_dust_from_ore", {"tag": f"forge:ores/{metal}"}, dust, 2, 0.75)
        crushing(f"{metal}_dust_from_raw", {"tag": f"forge:raw_materials/{metal}"}, dust, 2, 0.75)

MIN = 20 * 60
SUBLIMATION = [
    ("adamantine", 3, "health_boost", 15, 3), ("amordrine", 3, "jump_boost", 15, 0),
    ("astral_silver", 3, "night_vision", 15, 0), ("black_steel", 3, "resistance", 15, 0),
    ("carmot", 4, "haste", 18, 0), ("deep_iron", 4, "water_breathing", 20, 0),
    ("ignatius", 4, "fire_resistance", 15, 0), ("kalendrite", 4, "regeneration", 20, 1),
    ("lemurite", 3, "invisibility", 16, 0), ("lutetium", 4, "levitation", 20, 0),
    ("midasium", 3, "luck", 18, 0), ("orichalcum", 3, "strength", 18, 1),
    ("quicksilver", 4, "speed", 20, 1), ("sanguinite", 3, "saturation", 16, 0),
]
for metal, count, effect, minutes, amp in SUBLIMATION:
    write(DATA / f"{NS}/recipes/sublimation/{metal}.json", {
        "type": f"{NS}:sublimation", "ingredient": {"tag": f"forge:storage_blocks/{metal}"}, "count": count,
        "effect": f"minecraft:{effect}", "duration": minutes * MIN, "amplifier": amp})
