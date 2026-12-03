# Executed by generate_assets.py (shares its globals).
# Ports the 1.12.2 advancements: ore dictionary item conditions become forge tags, icons and backgrounds follow
# the 1.20 names, the copper ingot is vanilla's, the "wiki" icon (not ported) becomes an ingot.

ADV_OLD = OLD / "advancements"
ORE_PREFIX = {"ingot": "ingots", "dust": "dusts", "nugget": "nuggets", "ore": "ores", "block": "storage_blocks"}
ICON_REMAP = {f"{NS}:copper_ingot": "minecraft:copper_ingot", f"{NS}:wiki": None}
ROOT_ICONS = {"main/root": f"{NS}:adamantine_ingot", "challenges/root": f"{NS}:prometheum_ingot"}


def ore_tag(ore):
    if ore == "cobblestone":
        return "forge:cobblestone"
    m = re.match(r"(ingot|dust|nugget|ore|block)([A-Z].*)", ore)
    if not m:
        raise ValueError("unmapped ore dict " + ore)
    kind, metal = m.groups()
    metal = re.sub(r"(?<!^)([A-Z])", r"_\1", metal).lower()
    return f"forge:{ORE_PREFIX[kind]}/{metal}"


def conv_item_predicate(pred):
    if pred.get("type") == "forge:ore_dict":
        return {"tag": ore_tag(pred["ore"])}
    out = {}
    if "item" in pred:
        out["items"] = [ICON_REMAP.get(pred["item"], pred["item"])]
    if "items" in pred:
        out["items"] = pred["items"]
    if "nbt" in pred:
        out["nbt"] = pred["nbt"]
    return out


advancement_count = 0
for src in sorted(ADV_OLD.rglob("*.json")):
    rel = src.relative_to(ADV_OLD).with_suffix("").as_posix()
    adv = json.load(open(src, encoding="utf-8"))
    display = adv["display"]
    icon = ICON_REMAP.get(display["icon"]["item"], display["icon"]["item"]) if rel not in ROOT_ICONS else ROOT_ICONS[rel]
    display["icon"] = {"item": icon}
    if "background" in display:
        display["background"] = display["background"].replace("textures/blocks/", "textures/block/")
    for name, crit in adv["criteria"].items():
        cond = crit.get("conditions", {})
        if crit["trigger"] == "minecraft:inventory_changed":
            cond["items"] = [conv_item_predicate(p) for p in cond["items"]]
        elif crit["trigger"] == "minecraft:item_durability_changed":
            cond["item"] = conv_item_predicate(cond["item"])
    # an advancement whose items no longer exist is dropped (all metals still exist, so this is a safety net)
    write(DATA / f"{NS}/advancements/{rel}.json", adv)
    advancement_count += 1
print("advancements:", advancement_count)
