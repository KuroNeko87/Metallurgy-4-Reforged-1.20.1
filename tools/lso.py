# Executed by generate_assets.py (shares its globals).
# Legendary Survival Overhaul integration: data only (no code, no dependency). LSO reads
# data/<item or block namespace>/legendarysurvivaloverhaul/temperature/... and ignores it when LSO is absent.
# Values follow LSO's own vanilla data (lit furnace 6.0, coal 600 ticks, iron/diamond/gold armour resistances).
LSO = DATA / f"{NS}/legendarysurvivaloverhaul/temperature"
for block in ("alloyer", "crusher"):
    write(LSO / f"blocks/{block}.json", [{"properties": {"lit": "true"}, "temperature": 6.0},
                                         {"properties": {"lit": "false"}, "temperature": 0.0}])
# heater fuels: coal is 600 ticks; thermite and infused ignatius get the same 2x / 3x as in Metallurgy machines
write(LSO / "fuel_items/thermite_dust.json", {"duration": 1200, "thermal_type": "HEATING"})
write(LSO / "fuel_items/ignatius_fuel.json", {"duration": 1800, "thermal_type": "HEATING"})
# themed armour only: (resistance key, [helmet, chestplate, leggings, boots])
LSO_ARMOR = {
    "ignatius": ("heat_resistance", [0.5, 1.0, 1.0, 0.5]),   # LSO iron values
    "vulcanite": ("heat_resistance", [0.5, 1.5, 1.0, 1.0]),  # LSO diamond values
    "ceruclase": ("cold_resistance", [0.5, 1.0, 1.0, 0.5]),  # LSO gold values
    "deep_iron": ("cold_resistance", [0.5, 0.5, 0.5, 0.5]),
}
for metal, (key, values) in LSO_ARMOR.items():
    for piece, value in zip(("helmet", "chestplate", "leggings", "boots"), values):
        entry = {"cold_resistance": 0.0, "heat_resistance": 0.0, "temperature": 0.0, "thermal_resistance": 0.0}
        entry[key] = value
        write(LSO / f"items/{metal}_{piece}.json", entry)
print("legendary survival overhaul: 2 blocks, 2 fuels,", 4 * len(LSO_ARMOR), "armour pieces")
