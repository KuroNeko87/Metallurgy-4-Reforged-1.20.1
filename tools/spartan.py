# Executed by generate_assets.py (shares its globals).
# Spartan Weaponry integration: weapon textures (Spartan Weaponry's iron textures, Apache-2.0, recoloured with the
# metal's ingot palette), item models, recipes, tags and names for every Metallurgy metal with tools that
# Spartan Weaponry does not already cover.
from PIL import Image
import colorsys

SPARTAN = Path(__file__).resolve().parent / "spartan"
SPARTAN_COVERED = {"copper", "tin", "bronze", "steel", "silver", "electrum", "platinum"}
SPARTAN_WEAPONS = ["dagger", "parrying_dagger", "longsword", "katana", "saber", "rapier", "greatsword", "battle_hammer",
                   "warhammer", "spear", "halberd", "pike", "lance", "longbow", "heavy_crossbow", "throwing_knife",
                   "tomahawk", "javelin", "boomerang", "battleaxe", "flanged_mace", "glaive", "quarterstaff", "scythe"]
SPARTAN_NAMES = {"battle_hammer": "Battle Hammer", "parrying_dagger": "Parrying Dagger", "heavy_crossbow": "Heavy Crossbow",
                 "throwing_knife": "Throwing Knife", "flanged_mace": "Flanged Mace", "battleaxe": "Battleaxe"}
SPARTAN_TYPE_TAGS = json.load(open(SPARTAN / "tags.json"))
GRAY_MIN = 0.35  # iron pixels darker than this (outlines, grips) keep their colour


def ingot_palette(metal):
    im = Image.open(ASSETS / f"textures/item/{metal}_ingot.png").convert("RGBA")
    colors = {p[:3] for p in im.getdata() if p[3] > 0}
    return sorted(colors, key=lambda c: colorsys.rgb_to_hls(*[v / 255 for v in c])[1])


def recolor_weapon(src, dst, palette):
    im = Image.open(src).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            if s > 0.08 or l < GRAY_MIN:
                continue  # handle, string, wood, dark outline
            t = (l - GRAY_MIN) / (1 - GRAY_MIN)
            # skip the darkest palette entries (the ingot outline) so blades don't turn muddy
            lo = min(len(palette) - 1, len(palette) // 5)
            idx = lo + round(t * (len(palette) - 1 - lo))
            px[x, y] = palette[idx] + (a,)
    dst.parent.mkdir(parents=True, exist_ok=True)
    im.save(dst)


def remap_spartan_model(model, metal):
    out = json.loads(json.dumps(model))
    for key, tex in out.get("textures", {}).items():
        if tex.startswith("spartanweaponry:item/iron_"):
            out["textures"][key] = f"{NS}:item/spartan/{metal}_" + tex.split("item/iron_")[1]
    for o in out.get("overrides", []):
        if o["model"].startswith("spartanweaponry:item/iron_"):
            o["model"] = f"{NS}:item/{metal}_" + o["model"].split("item/iron_")[1]
    return out


spartan_metals = [m["name"] for m in metals if "tool_stats" in m and m["name"] not in SPARTAN_COVERED]
spartan_textures = sorted(SPARTAN.glob("iron_*.png"))
MODLOADED = {"type": "forge:mod_loaded", "modid": "spartanweaponry"}
spartan_tags = {}
spartan_en = {}
for metal in spartan_metals:
    palette = ingot_palette(metal)
    for tex in spartan_textures:
        recolor_weapon(tex, ASSETS / f"textures/item/spartan/{metal}_{tex.name[len('iron_'):]}", palette)
    for mf in sorted((SPARTAN / "models").glob("iron_*.json")):
        write(ASSETS / f"models/item/{metal}_{mf.name[len('iron_'):]}", remap_spartan_model(json.load(open(mf)), metal))
    for weapon in SPARTAN_WEAPONS:
        item = f"{NS}:{metal}_{weapon}"
        r = json.loads((SPARTAN / "recipes" / f"iron_{weapon}.json").read_text()
                       .replace("forge:ingots/iron", f"forge:ingots/{metal}")
                       .replace(f"spartanweaponry:iron_{weapon}", item))
        r["conditions"] = [MODLOADED] + r.get("conditions", [])
        r.pop("group", None)
        write(DATA / f"{NS}/recipes/spartanweaponry/{metal}_{weapon}.json", r)
        for t in SPARTAN_TYPE_TAGS.get(weapon, []):
            spartan_tags.setdefault(t, []).append({"id": item, "required": False})
        spartan_tags.setdefault(f"metallurgy_{metal}_weapons", []).append({"id": item, "required": False})
        mat = metal.replace("_", " ").title()
        spartan_en[f"item.{NS}.{metal}_{weapon}"] = f"{mat} {SPARTAN_NAMES.get(weapon, weapon.replace('_', ' ').title())}"
    # weapons melt back into nuggets
    write(DATA / f"{NS}/recipes/spartanweaponry/{metal}_nugget_from_weapons.json", {
        "type": "minecraft:smelting", "conditions": [MODLOADED], "category": "misc",
        "ingredient": {"tag": f"spartanweaponry:metallurgy_{metal}_weapons"},
        "result": f"{NS}:{metal}_nugget", "experience": 0.1, "cookingtime": 200})
    # weapon trait tag of the material (no special traits, like 1.12.2)
    write(DATA / f"{NS}/tags/spartanweaponry/weapon_traits/materials/{metal}.json", {"replace": False, "values": []})
for t, values in spartan_tags.items():
    write(DATA / f"spartanweaponry/tags/items/{t}.json", {"replace": False, "values": values})
MISC_EN.update(spartan_en)
print("spartan weaponry:", len(spartan_metals), "metals,", len(spartan_metals) * len(SPARTAN_WEAPONS), "weapons")
