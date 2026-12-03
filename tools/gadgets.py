# Executed by generate_assets.py (shares its globals).
# Gadget item models (Blockbench models by matpac), ice shield, gadget recipes, redstone component tag (goggles).

def remap_model(m):
    m = json.loads(json.dumps(m).replace('"metallurgy:items/', f'"{NS}:item/').replace('"metallurgy:blocks/', f'"{NS}:block/'))
    m.pop("credit", None)
    m.pop("__comment", None)
    for el in m.get("elements", []):
        el.pop("__comment", None)
    if "parent" in m and ":" not in m["parent"]:
        m["parent"] = "minecraft:" + m["parent"]
    for o in m.get("overrides", []):
        o["predicate"] = {(f"{NS}:active" if k == "active" else k): v for k, v in o["predicate"].items()}
    return m


GADGET_MODELS = OLD / "models/item/gadget"
for name in ("zinc_buckler", "vulcanite_buckler", "orichalcum_buckler", "lemurite_shield", "ceruclase_shield",
             "rubracium_gauntlet", "electrum_magnet", "ore_detector", "etherium_goggles", "flint_and_ignatius", "flint_and_vulcanite"):
    m = remap_model(json.load(open(GADGET_MODELS / f"{name}.json", encoding="utf-8")))
    for o in m.get("overrides", []):
        variant = o["model"].split("/")[-1]
        write(ASSETS / f"models/item/gadget/{variant}.json", remap_model(json.load(open(GADGET_MODELS / f"{variant}.json", encoding="utf-8"))))
    write(ASSETS / f"models/item/{name}.json", m)
knuckles = remap_model(json.load(open(GADGET_MODELS / "brass_knuckles_item.json", encoding="utf-8")))
knuckles["display"]["thirdperson_righthand"] = {"rotation": [0, -90, 55], "translation": [0, 2, 0.5], "scale": [0.4, 0.4, 0.4]}
knuckles["display"]["thirdperson_lefthand"] = {"rotation": [0, 90, -55], "translation": [0, 2, 0.5], "scale": [0.4, 0.4, 0.4]}
write(ASSETS / "models/item/brass_knuckles.json", knuckles)

# ice shield: vanilla frosted ice textures, translucent
for age in range(4):
    write(ASSETS / f"models/block/ice_shield_{age}.json", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                                            "textures": {"all": f"minecraft:block/frosted_ice_{age}"}})
write(ASSETS / "blockstates/ice_shield.json", {"variants": {f"age={a}": {"model": f"{NS}:block/ice_shield_{a}"} for a in range(4)}})
tag("blocks", "minecraft:mineable/pickaxe", f"{NS}:ice_shield")

# recipes (1.12.2 recipes/gadget; rows padded to the same width as 1.20 requires)
def gadget_recipe(name, pattern, key, result, count=1):
    width = max(len(r) for r in pattern)
    shaped(f"gadget/{name}", [r.ljust(width) for r in pattern], key, f"{NS}:{result}", count, "equipment")

PLANKS = T("minecraft:planks")
gadget_recipe("zinc_buckler", ["Z", "ZWZ", "Z"], {"Z": T("forge:ingots/zinc"), "W": PLANKS}, "zinc_buckler")
gadget_recipe("vulcanite_buckler", ["FV", "VWV", "VF"], {"V": T("forge:ingots/vulcanite"), "W": PLANKS,
                                                         "F": I(f"{NS}:flint_and_vulcanite")}, "vulcanite_buckler")
gadget_recipe("orichalcum_buckler", ["OEO", "OWO", "O"], {"O": T("forge:ingots/orichalcum"), "W": PLANKS,
                                                          "E": I("minecraft:ender_eye")}, "orichalcum_buckler")
gadget_recipe("lemurite_shield", ["LDL", "LWL", "L"], {"L": T("forge:ingots/lemurite"), "W": PLANKS,
                                                       "D": T("forge:gems/diamond")}, "lemurite_shield")
gadget_recipe("ceruclase_shield", ["SCS", "CWC", "SCS"], {"C": T("forge:ingots/ceruclase"), "W": PLANKS,
                                                          "S": I("minecraft:snow_block")}, "ceruclase_shield")
gadget_recipe("rubracium_gauntlet", ["LL", "III"], {"I": T("forge:ingots/rubracium"), "L": T("forge:leather")}, "rubracium_gauntlet", 2)
gadget_recipe("brass_knuckles", ["II", "III"], {"I": T("forge:ingots/brass")}, "brass_knuckles")
gadget_recipe("electrum_magnet", ["EEL", "E", "EER"], {"E": T("forge:ingots/electrum"), "L": T("forge:gems/lapis"),
                                                       "R": T("forge:dusts/redstone")}, "electrum_magnet")
gadget_recipe("etherium_goggles", ["RER"], {"E": T("forge:ingots/etherium"), "R": T("forge:dusts/redstone")}, "etherium_goggles")
gadget_recipe("ore_detector", ["AL", "ACA", "RA"], {"C": T("forge:storage_blocks/copper"), "A": T("forge:ingots/carmot"),
                                                     "R": T("forge:storage_blocks/redstone"), "L": T("forge:leather")}, "ore_detector")
write(DATA / f"{NS}/recipes/gadget/ore_detector_tuning.json", {"type": f"{NS}:ore_detector", "category": "equipment"})

# blocks the etherium goggles show through walls (besides anything that is a signal source or has a powered state)
tag("blocks", f"{NS}:redstone_components", *[f"minecraft:{b}" for b in (
    "redstone_wire", "repeater", "comparator", "redstone_torch", "redstone_wall_torch", "observer", "piston", "sticky_piston",
    "piston_head", "moving_piston", "dispenser", "dropper", "hopper", "redstone_lamp", "note_block", "target",
    "daylight_detector", "lever", "tripwire_hook", "tripwire", "redstone_block", "sculk_sensor", "calibrated_sculk_sensor",
    "lectern", "tnt", "bell", "lightning_rod", "jukebox")],
    "#minecraft:buttons", "#minecraft:pressure_plates", "#minecraft:rails", "#minecraft:doors", "#minecraft:trapdoors",
    "#minecraft:fence_gates")

GADGET_EN = {
    "entity.metallurgy.pier_knight": "Pier Knight",
    "block.metallurgy.ice_shield": "Ice Shield",
    "tooltip.metallurgy.ore_detector_empty": "Craft it with up to 3 metal ingots to tune it to their ores",
    "tooltip.metallurgy.ore_detector_metal": "Metal %s: %s",
    "tooltip.metallurgy.electrum_magnet_cycle": "Sneak + use to change mode",
    # JEI information pages
    "jei.metallurgy.process_time": "Processing time: %s s (%s ticks)",
    "jei.metallurgy.fuel_speed": "%s: %sx speed",
    "jei.metallurgy.info.tar": "Liquid Tar forms lakes in the Overworld. A tar source block with no other tar source next to it slowly cools down into Tar Ore, which drops Tar and sometimes Bitumen. Tar is a weak fuel; Bitumen makes roads.",
    "jei.metallurgy.info.thermite": "Powerful furnace fuels. In Metallurgy machines Thermite also doubles the speed and Infused Ignatius triples it. The amount of items they smelt can be changed in metallurgy-common.toml.",
    "jei.metallurgy.info.lemurite_shield": "Hold right click to block and become invisible: mobs lose track of you and other players can't see you. It can be held up for 10 seconds; the longer you use it, the longer the cooldown.",
    "jei.metallurgy.info.ceruclase_shield": "Raising it builds a hollow sphere of ice around you and halves your fall distance. The ice melts away a moment after you lower the shield.",
    "jei.metallurgy.info.bucklers": "Bucklers only block for a short time and go on cooldown after blocking a hit, but you can walk, sprint and attack normally while they are raised. The Vulcanite buckler blasts melee attackers away, the Orichalcum buckler reflects ranged damage and pulls the shooter to you.",
    "jei.metallurgy.info.gauntlet": "Wear one gauntlet in each hand. Punches cost a little food, stun the target, then hurl it where you are looking, smashing through the blocks it hits. Punching again while it is stunned charges a stronger throw.",
    "jei.metallurgy.info.ore_detector": "Craft the Metal Detector with up to 3 ingots of metals that have an ore to tune it (craft it alone to clear it). Using it scans 8 blocks around you for a few seconds: matching ores are outlined through walls and the LED of each metal found blinks. 25 uses per tuned metal.",
    "jei.metallurgy.info.electrum_magnet": "Pulls dropped items within 6 blocks towards you while it is anywhere in your inventory. Sneak + right click to switch between off, metal items only and everything.",
    "jei.metallurgy.info.etherium_goggles": "Wear them on your head to see redstone components through walls within 8 blocks.",
    "jei.metallurgy.info.phosphorus_lamp": "Mobs cannot spawn within 8 blocks of a Phosphorus Lantern (range configurable). It can stand on the ground, hang from a ceiling or stick to a wall.",
    "jei.metallurgy.info.vulcanite_tnt": "A mining explosive: stronger than TNT, cuts through stone very easily and drops all the blocks it breaks.",
    "jei.metallurgy.info.krik_armor": "Krik armor makes you float above the ground. Use the Krik altitude keys (arrow up/down by default, rebindable) to go higher or lower; the current altitude is shown on screen.",
    "jei.metallurgy.info.tartarite_paragon": "Surround a Tartarite tool or armor piece with 4 blocks of another metal in a crafting grid: it absorbs that metal (its Paragon) and gains its effects, counting double for armor.",
}
MISC_EN.update(GADGET_EN)
