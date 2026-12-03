"""Checks the generated resources for the mistakes that compile fine but break in game (audit CQ-001).

Run on its own (python tools/validate_data.py) or automatically at the end of generate_assets.py.
Exits with status 1 and a list of problems if anything is wrong.

Checks: JSON syntax; model parents, textures and overrides; blockstate -> model; en_us names for every block and
item; loot tables; recipe items and results (vanilla ids against the bundled 1.20 list, so 1.12-only ids like
minecraft:stonebrick are caught); shaped recipe keys; optional-mod recipes guarded by forge:mod_loaded; tag
entries; advancement icons and parents; sounds; worldgen references. Textures and models of other mods'
namespaces (spartanweaponry, tconstruct...) are not checked because their files aren't available here.
"""
import json
import sys
from collections import defaultdict
from pathlib import Path

NS = "metallurgy"
RES = Path(__file__).resolve().parent.parent / "src/main/resources"
A, D = RES / "assets", RES / "data"
V = json.load(open(Path(__file__).with_name("vanilla_1_20.json"), encoding="utf-8"))
VITEMS, VBLOCKS, VTEX, VBMODELS = set(V["items"]), set(V["blocks"]), set(V["textures"]), set(V["block_models"])
BUILTIN_PARENTS = {"minecraft:item/generated", "minecraft:item/handheld", "minecraft:builtin/generated", "builtin/generated",
                   "builtin/entity", "minecraft:builtin/entity", "item/generated", "item/handheld", "minecraft:item/handheld_rod",
                   "forge:item/bucket_drip", "forge:item/bucket", "minecraft:item/template_shield", "minecraft:item/template_spawn_egg"}
issues = defaultdict(list)


def load(p):
    try:
        return json.load(open(p, encoding="utf-8"))
    except Exception as e:  # noqa: BLE001 - report every broken file
        issues["invalid json"].append(f"{p.relative_to(RES)}: {e}")
        return None


def rl(s, default="minecraft"):
    s = s.lstrip("#")
    return s.split(":", 1) if ":" in s else (default, s)


def walk(o, fn):
    if isinstance(o, dict):
        fn(o)
        for v in o.values():
            walk(v, fn)
    elif isinstance(o, list):
        for v in o:
            walk(v, fn)


def tex_ok(ref):
    ns, path = rl(ref)
    if ns == "minecraft":
        return path in VTEX or path.startswith(("entity/", "gui/", "misc/"))
    if ns == NS:
        return (A / ns / "textures" / (path + ".png")).exists()
    return True


def model_ok(ref):
    if ref in BUILTIN_PARENTS:
        return True
    ns, path = rl(ref)
    if ns == "minecraft":
        return path in VBMODELS or path.startswith("item/") or path in (
            "block/block", "block/cube", "block/cube_all", "block/cube_bottom_top", "block/cube_top", "block/cube_column",
            "block/orientable", "block/thin_block")
    if ns == NS:
        return (A / ns / "models" / (path + ".json")).exists()
    return True


data = {p: load(p) for p in list(RES.rglob("*.json")) + list(RES.rglob("*.mcmeta"))}
blocks = {p.stem for p in (A / NS / "blockstates").glob("*.json")}
items = {p.stem for p in (A / NS / "models/item").glob("*.json")}


def item_ok(ref, mods):
    ns, path = rl(ref)
    if ns == "minecraft":
        return path in VITEMS
    if ns == NS:
        return path in items or path in blocks
    return ns in mods or ns == "forge"


def block_ok(ref):
    ns, path = rl(ref)
    if ns == "minecraft":
        return path in VBLOCKS
    return path in blocks if ns == NS else True


# models
for p, m in data.items():
    if not m or "/models/" not in p.as_posix() or p.suffix != ".json":
        continue
    rel = p.relative_to(RES)
    if "parent" in m and not model_ok(m["parent"]):
        issues["model parent missing"].append(f"{rel} -> {m['parent']}")
    for k, t in (m.get("textures") or {}).items():
        if isinstance(t, str) and not t.startswith("#") and not tex_ok(t):
            issues["texture missing"].append(f"{rel} [{k}] -> {t}")
    for o in m.get("overrides") or []:
        if not model_ok(o["model"]):
            issues["override model missing"].append(f"{rel} -> {o['model']}")

# blockstates, names, loot
for b in sorted(blocks):
    bs = data[A / NS / "blockstates" / f"{b}.json"] or {}
    refs = []
    for v in (bs.get("variants") or {}).values():
        refs += [x["model"] for x in (v if isinstance(v, list) else [v])]
    for part in bs.get("multipart") or []:
        a = part["apply"]
        refs += [x["model"] for x in (a if isinstance(a, list) else [a])]
    for r in refs:
        if not model_ok(r):
            issues["blockstate model missing"].append(f"{b} -> {r}")
lang = data[A / NS / "lang/en_us.json"] or {}
for b in sorted(blocks):
    if f"block.{NS}.{b}" not in lang:
        issues["missing en_us name"].append(f"block.{NS}.{b}")
for i in sorted(items - blocks):
    # override models (Spartan "_blocking"/"_throwing", bow "_pulling_n", active tools) and the "extended" parents aren't items
    if f"item.{NS}.{i}" not in lang and not i.endswith(("_blocking", "_throwing", "_loaded", "_firing", "_active")) \
            and "_pulling_" not in i and not i.startswith("extended"):
        issues["missing en_us name"].append(f"item.{NS}.{i}")
NO_LOOT = {"tar", "ice_shield"} | {b for b in blocks if b.startswith("molten_")}
for b in sorted(blocks - NO_LOOT):
    if not (D / NS / "loot_tables/blocks" / f"{b}.json").exists():
        issues["loot table missing"].append(b)

# recipes
for p in sorted((D / NS / "recipes").rglob("*.json")):
    r = data[p]
    if not r:
        continue
    rel = p.relative_to(D)
    t = r.get("type", "?")
    mods = {c.get("modid") for c in r.get("conditions", []) if c.get("type") == "forge:mod_loaded"}
    if t.split(":")[0] not in ("minecraft", NS, "forge") and t.split(":")[0] not in mods:
        issues["optional-mod recipe without mod_loaded"].append(f"{rel} ({t})")

    def chk(o, rel=rel, mods=mods):
        if isinstance(o.get("item"), str) and not item_ok(o["item"], mods):
            issues["recipe uses unknown item"].append(f"{rel} -> {o['item']}")
        if "data" in o and "item" in o:
            issues["recipe uses 1.12 metadata"].append(f"{rel} -> {o['item']}:{o['data']}")
    walk(r, chk)
    res = r.get("result")
    if isinstance(res, str) and not item_ok(res, mods):
        issues["recipe uses unknown item"].append(f"{rel} -> {res}")
    if t == "minecraft:crafting_shaped":
        pat = r.get("pattern", [])
        keys = set("".join(pat)) - {" "}
        if len({len(x) for x in pat}) > 1:
            issues["shaped recipe rows differ in length"].append(str(rel))
        if keys ^ set(r.get("key", {})):
            issues["shaped recipe key mismatch"].append(f"{rel} {sorted(keys ^ set(r.get('key', {})))}")

# tags
for p in D.rglob("tags/**/*.json"):
    t = data[p]
    parts = p.relative_to(D).parts
    kind = parts[2]
    for v in (t or {}).get("values", []):
        ref = v if isinstance(v, str) else v["id"]
        required = True if isinstance(v, str) else v.get("required", True)
        if ref.startswith("#") or not required:
            continue
        if kind == "items" and not item_ok(ref, set()):
            issues["tag entry unknown"].append(f"{p.relative_to(D)} -> {ref}")
        if kind == "blocks" and not block_ok(ref):
            issues["tag entry unknown"].append(f"{p.relative_to(D)} -> {ref}")
        if kind == "fluids" and rl(ref)[0] != "minecraft" and "molten_" in ref:  # molten fluids exist only with Tinkers
            issues["optional fluid tag entry is required"].append(f"{p.relative_to(D)} -> {ref}")

# advancements
for p in (D / NS / "advancements").rglob("*.json"):
    a = data[p] or {}
    icon = a.get("display", {}).get("icon", {}).get("item")
    if icon and not item_ok(icon, set()):
        issues["advancement icon unknown"].append(f"{p.name} -> {icon}")
    if "parent" in a:
        ns, path = rl(a["parent"])
        if ns == NS and not (D / NS / "advancements" / (path + ".json")).exists():
            issues["advancement parent missing"].append(f"{p.name} -> {a['parent']}")

# sounds
for ev, d in (data[A / NS / "sounds.json"] or {}).items():
    for s in d["sounds"]:
        ns, path = rl(s if isinstance(s, str) else s["name"], NS)
        if ns == NS and not (A / NS / "sounds" / (path + ".ogg")).exists():
            issues["sound file missing"].append(f"{ev} -> {path}")

# worldgen
wg = D / NS / "worldgen"
for p in (wg / "placed_feature").glob("*.json"):
    f = (data[p] or {}).get("feature", "")
    if isinstance(f, str) and not (wg / "configured_feature" / (rl(f)[1] + ".json")).exists():
        issues["placed feature -> missing configured feature"].append(f"{p.name} -> {f}")
for p in (wg / "configured_feature").glob("*.json"):
    walk(data[p], lambda o, p=p: isinstance(o.get("Name"), str) and not block_ok(o["Name"])
         and issues["worldgen unknown block"].append(f"{p.name} -> {o['Name']}"))
for p in (D / NS / "forge/biome_modifier").glob("*.json"):
    feats = (data[p] or {}).get("features")
    for f in [feats] if isinstance(feats, str) else feats or []:
        if not (wg / "placed_feature" / (rl(f)[1] + ".json")).exists():
            issues["biome modifier -> missing placed feature"].append(f"{p.name} -> {f}")

# Farmer's Delight: the knife list in the generator must match the one the Java code registers
import re
fd_java = (RES.parent / "java/it/hurts/metallurgy_reforged/integration/farmersdelight/FarmersDelightCompat.java")
fd_py = Path(__file__).with_name("farmersdelight.py")
if fd_java.exists() and fd_py.exists():
    jm = re.search(r"KNIFE_METALS\s*=\s*List\.of\(([^)]*)\)", fd_java.read_text(encoding="utf-8"))
    pm = re.search(r"FD_KNIFE_METALS\s*=\s*\[([^\]]*)\]", fd_py.read_text(encoding="utf-8"))
    jl, pl = (re.findall(r'"([a-z_]+)"', m.group(1)) if m else None for m in (jm, pm))
    if jl != pl:
        issues["farmer's delight knife list differs between Java and generator"].append(f"{jl} vs {pl}")
    for m in jl or []:
        if f"{m}_knife" not in items:
            issues["farmer's delight knife without item model"].append(m)

# Legendary Survival Overhaul data (schemas from LSO 2.4.7: JsonTemperatureResistance, JsonPropertyValue list,
# JsonTemperatureFuelItem). LSO keys files by the namespace folder + file path.
LSO_ITEM_KEYS = {"temperature", "heat_resistance", "cold_resistance", "thermal_resistance"}
for p in sorted(D.glob("*/legendarysurvivaloverhaul/temperature/**/*.json")):
    o, rel = data[p], p.relative_to(D)
    ns, kind = rel.parts[0], rel.parts[3]
    ref = f"{ns}:{p.stem}"
    if kind == "items":
        if not isinstance(o, dict) or set(o) - LSO_ITEM_KEYS or not all(isinstance(v, (int, float)) for v in o.values()):
            issues["lso item entry malformed"].append(str(rel))
        if ns == NS and p.stem not in items:
            issues["lso entry for unknown item"].append(ref)
    elif kind == "blocks":
        if not isinstance(o, list) or not all(isinstance(e, dict) and isinstance(e.get("temperature"), (int, float))
                                              and isinstance(e.get("properties", {}), dict) for e in o):
            issues["lso block entry malformed"].append(str(rel))
        if ns == NS and p.stem not in blocks:
            issues["lso entry for unknown block"].append(ref)
    elif kind == "fuel_items":
        if not isinstance(o, dict) or o.get("thermal_type") not in ("HEATING", "COOLING") or not isinstance(o.get("duration"), int):
            issues["lso fuel entry malformed"].append(str(rel))
        if ns == NS and p.stem not in items:
            issues["lso entry for unknown item"].append(ref)
    else:
        issues["lso folder not checked"].append(str(rel))

total = sum(len(v) for v in issues.values())
print(f"validate_data: {len(data)} files, {len(blocks)} blockstates, {len(items)} item models, {total} problem(s)")
for k, v in sorted(issues.items()):
    print(f"  {k}: {len(v)}")
    for x in v[:20]:
        print("    ", x)
if __name__ == "__main__" and total:
    sys.exit(1)
