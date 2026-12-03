# Data formats used

- Knife recipe: `minecraft:crafting_shaped` + `forge:mod_loaded` condition.
- Tags: `{"replace": false, "values": [{"id": ..., "required": false}]}` for items that exist only with FD.
- LSO item: `{"temperature": f, "heat_resistance": f, "cold_resistance": f, "thermal_resistance": f}`.
- LSO block: `[{"properties": {"lit": "true"}, "temperature": f}, ...]`.
- LSO fuel item: `{"duration": int, "thermal_type": "HEATING"}`.

`tools/validate_data.py` now checks the LSO files against these shapes and that their item/block ids exist,
and that the knife list is identical in Java and in the generator.
