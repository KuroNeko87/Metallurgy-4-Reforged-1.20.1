# Executed by generate_assets.py (shares its globals: write, tag, DATA, NS, ore_variants, ore_name).
#
# Ore generation settings ported from the 1.12.2 WorldGenerationConfig / ModWorldGen.
# count = attempts per chunk (1.12.2 rarity: common 10, uncommon 7, rare 5, very rare 3, ultra rare 1)
# size  = vein size (same algorithm as 1.12.2 WorldGenMinable, min 3)
#
# Overworld heights: 1.12.2 had y 0..255, 1.20.1 has -64..320. Old y < 64 is stretched into -64..64 with
# new_y = 2*y - 64 (so deep ores reach the deepslate layer), old y >= 64 stays as-is. Counts are scaled by
# how much the height range grew, so the ore density at any given layer stays roughly the same as 1.12.2.

COMMON, UNCOMMON, RARE, VERY_RARE, ULTRA_RARE = 10, 7, 5, 3, 1

OVERWORLD = "#minecraft:is_overworld"
NETHER = "#minecraft:is_nether"
END = "#minecraft:is_end"
OUTER_END = ["minecraft:end_highlands", "minecraft:end_midlands", "minecraft:small_end_islands", "minecraft:end_barrens"]

# metal: (dimension, size, count, minY, maxY, biomes or None)
ORES = {
    # Overworld
    # copper: removed, vanilla 1.20.1 copper ore is used instead
    "deep_iron": ("overworld", 5, COMMON, 10, 30, "#metallurgy:has_ore/deep_iron"),
    "tin": ("overworld", 8, COMMON, 28, 50, None),
    "prometheum": ("overworld", 6, COMMON, 0, 64, "#minecraft:is_jungle"),
    "manganese": ("overworld", 8, COMMON, 16, 128, None),
    "oureclase": ("overworld", 6, UNCOMMON, 0, 96, None),
    "infuscolium": ("overworld", 5, UNCOMMON, 18, 72, None),
    "adamantine": ("overworld", 3, VERY_RARE, 0, 30, None),
    # 1.12.2: 50% chance unless next to lava; approximated as ~half the attempts
    "rubracium": ("overworld", 6, 4, 0, 30, None),
    "atlarus": ("overworld", 5, VERY_RARE, 22, 48, None),
    "carmot": ("overworld", 4, RARE, 24, 52, None),
    "mithril": ("overworld", 5, ULTRA_RARE, 32, 128, None),
    "zinc": ("overworld", 8, COMMON, 0, 128, None),
    "orichalcum": ("overworld", 6, RARE, 0, 128, None),
    "silver": ("overworld", 8, UNCOMMON, 0, 128, None),
    "osmium": ("overworld", 6, UNCOMMON, 3, 10, None),
    # Nether (same height range as 1.12.2)
    "ignatius": ("nether", 8, COMMON, 32, 96, None),
    "lemurite": ("nether", 6, COMMON, 0, 50, None),
    "lutetium": ("nether", 4, VERY_RARE, 20, 50, None),
    "midasium": ("nether", 6, UNCOMMON, 32, 127, None),
    "vyroxeres": ("nether", 5, UNCOMMON, 0, 120, None),
    "ceruclase": ("nether", 5, VERY_RARE, 0, 127, None),
    "alduorite": ("nether", 4, UNCOMMON, 70, 127, None),
    "kalendrite": ("nether", 5, RARE, 27, 120, None),
    "vulcanite": ("nether", 5, UNCOMMON, 27, 39, None),
    # 1.12.2: very rare, but common within 90 blocks of a fortress (NearFortressSpawn): the extra
    # COMMON - VERY_RARE attempts near fortresses are the ore_sanguinite_fortress placement below
    "sanguinite": ("nether", 4, VERY_RARE, 0, 128, None),
    # End
    "meutoite": ("end", 7, RARE, 0, 128, None),
    # 1.12.2: only 700+ blocks from the origin, i.e. the outer islands
    "eximite": ("end", 7, COMMON, 0, 128, OUTER_END),
}

# Ores whose 1.12.2 spawn rules need more than one placement:
# (metal, feature suffix, count, minY, maxY, biomes)
EXTRA_PLACEMENTS = [
    # shadow iron: min 96 / max 32 meant "outside 32..96", split evenly between the two bands
    ("shadow_iron", "low", 5, 0, 32, None),
    ("shadow_iron", "high", 5, 96, 127, None),
    # astral silver: always above y 80, only 50% of the time below it (range 40..140)
    ("astral_silver", "high", 4, 80, 140, None),
    ("astral_silver", "low", 2, 40, 79, None),
    # platinum: very rare everywhere, uncommon (7) in warm biomes -> extra 4 attempts in hot biomes
    ("platinum", "", VERY_RARE, 0, 80, None),
    ("platinum", "warm", 4, 0, 80, "#forge:is_hot/overworld"),
]
VEIN_SIZES = {"shadow_iron": 7, "astral_silver": 6, "platinum": 4}
DIMENSIONS = {"shadow_iron": "nether", "astral_silver": "overworld", "platinum": "overworld"}


def remap_overworld(y):
    return 2 * y - 64 if y < 64 else y


def configured(metal, size, dimension):
    base, variants = ore_variants(metal)
    if dimension == "overworld":
        targets = [
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
             "state": {"Name": f"{NS}:{ore_name(metal, 'stone')}"}},
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
             "state": {"Name": f"{NS}:{ore_name(metal, 'deepslate')}"}},
        ]
    elif dimension == "nether":
        targets = [{"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:netherrack"},
                    "state": {"Name": f"{NS}:{ore_name(metal, base)}"}}]
    else:
        targets = [{"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:end_stone"},
                    "state": {"Name": f"{NS}:{ore_name(metal, base)}"}}]
    write(DATA / f"{NS}/worldgen/configured_feature/ore_{metal}.json", {
        "type": "minecraft:ore",
        "config": {"size": max(size, 3), "discard_chance_on_air_exposure": 0.0, "targets": targets}})


def placed(metal, suffix, dimension, count, min_y, max_y, biomes, filters=()):
    if dimension == "overworld":
        new_min, new_max = remap_overworld(min_y), remap_overworld(max_y)
        count = max(1, round(count * (new_max - new_min + 1) / (max_y - min_y + 1)))
        min_y, max_y = new_min, new_max
    fid = f"ore_{metal}" + (f"_{suffix}" if suffix else "")
    write(DATA / f"{NS}/worldgen/placed_feature/{fid}.json", {
        "feature": f"{NS}:ore_{metal}",
        "placement": list(filters) + [
            {"type": "minecraft:count", "count": count},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
                                                          "min_inclusive": {"absolute": min_y},
                                                          "max_inclusive": {"absolute": max_y}}},
            {"type": "minecraft:biome"}]})
    default_biomes = {"overworld": OVERWORLD, "nether": NETHER, "end": END}[dimension]
    write(DATA / f"{NS}/forge/biome_modifier/{fid}.json", {
        "type": "forge:add_features",
        "biomes": biomes or default_biomes,
        "features": f"{NS}:{fid}",
        "step": "underground_ores"})
    worldgen_summary.append((fid, count, min_y, max_y))


worldgen_summary = []
for metal, (dim, size, count, lo, hi, biomes) in ORES.items():
    configured(metal, size, dim)
    placed(metal, "", dim, count, lo, hi, biomes)
for metal in VEIN_SIZES:
    configured(metal, VEIN_SIZES[metal], DIMENSIONS[metal])
for metal, suffix, count, lo, hi, biomes in EXTRA_PLACEMENTS:
    placed(metal, suffix, DIMENSIONS[metal], count, lo, hi, biomes)

# sanguinite near fortresses (1.12.2 NearFortressSpawn, audit WG-003): 3 attempts everywhere + 7 = 10 (COMMON)
placed("sanguinite", "fortress", "nether", COMMON - VERY_RARE, 0, 128, None,
       filters=[{"type": f"{NS}:near_structure", "structure": "minecraft:fortress", "max_distance": 90}])

tag("worldgen/biome", "metallurgy:has_ore/deep_iron", "#minecraft:is_ocean", "#minecraft:is_river", "#minecraft:is_beach")

all_ores = {m["name"] for m in metals if m.get("ore_harvest_level", -1) >= 0} - set(VANILLA_BASED)
missing = all_ores - set(ORES) - set(VEIN_SIZES)
if missing:
    raise SystemExit(f"ores without worldgen: {missing}")
print("worldgen:", *(f"{f}: {c}/chunk y{lo}..{hi}" for f, c, lo, hi in worldgen_summary), sep="\n  ")
