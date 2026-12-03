# Executed by generate_assets.py (shares its globals).
# Farmer's Delight integration (optional): knives for a curated set of metals, their tags, recipes, models,
# names, and the alloyer / crusher as cooking heat sources.
# Knife textures are Farmer's Delight's iron knife (MIT, see farmersdelight/LICENSE-FarmersDelight) recoloured
# with the metal's ingot palette, using recolor_weapon() from spartan.py.
# Keep FD_KNIFE_METALS in sync with FarmersDelightCompat.KNIFE_METALS (validate_data.py checks the two).
FD = Path(__file__).resolve().parent / "farmersdelight"
FD_KNIFE_METALS = ["bronze", "silver", "electrum", "steel", "damascus_steel", "black_steel",
                   "platinum", "orichalcum", "mithril", "adamantine"]
FD_LOADED = {"type": "forge:mod_loaded", "modid": "farmersdelight"}
fd_knives = []
for metal in FD_KNIFE_METALS:
    assert any(m["name"] == metal and "tool_stats" in m for m in metals), metal
    name = f"{metal}_knife"
    item = f"{NS}:{name}"
    fd_knives.append({"id": item, "required": False})
    recolor_weapon(FD / "iron_knife.png", ASSETS / f"textures/item/farmersdelight/{name}.png", ingot_palette(metal))
    write(ASSETS / f"models/item/{name}.json",
          {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/farmersdelight/{name}"}})
    # same shape as Farmer's Delight's own knives (farmersdelight:iron_knife)
    write(DATA / f"{NS}/recipes/farmersdelight/{name}.json", {
        "type": "minecraft:crafting_shaped", "conditions": [FD_LOADED], "category": "equipment",
        "key": {"m": {"tag": f"forge:ingots/{metal}"}, "s": {"item": "minecraft:stick"}},
        "pattern": ["m", "s"], "result": {"item": item}})
    MISC_EN[f"item.{NS}.{name}"] = metal.replace("_", " ").title() + " Knife"
for tag in ("forge", "farmersdelight"):
    write(DATA / f"{tag}/tags/items/tools/knives.json", {"replace": False, "values": fd_knives})
# lit alloyer / crusher heat a cooking pot or skillet placed on top (Farmer's Delight checks the "lit" property itself)
write(DATA / "farmersdelight/tags/blocks/heat_sources.json",
      {"replace": False, "values": [f"{NS}:alloyer", f"{NS}:crusher"]})
print("farmer's delight:", len(FD_KNIFE_METALS), "knives")
