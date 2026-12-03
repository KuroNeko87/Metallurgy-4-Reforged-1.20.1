# 10: Code quality audit

## 1. Overview

| Metric | Value |
|---|---|
| Java source files | 220 (258 classes in the jar, including inner/anonymous classes) |
| Python generator modules | 9 (`generate_assets.py` + machines, worldgen, misc, gadgets, advancements, spartan, tinkers, machines_compat) |
| Files with the GPL-3 header and original-author attribution | 220 / 220 |
| `TODO`/`FIXME`/`HACK` in Java | 1 (`item/MetalItem` L53, stale: PAR-006) |
| `printStackTrace` / `System.out` | 0 |
| Reflection | 1 (`ModMetals.init` L85, on its own fields) |
| Mixins / access transformers | 0 |
| Automated tests (JUnit / GameTest) | 0 |

Structure: the package layout follows features (`machine`, `effect/{armor,weapon,tool,all}`, `gadget`, `misc`, `integration/{jei,spartan,tinkers}`, `client`, `network`, `config`, `material`), with client code isolated in `client/`. Every one of the 93 effects is its own class, mirroring 1.12.2, so a 1:1 comparison with the original is easy, which suits an audit-friendly port. Comments explain the deliberate differences from 1.12.2 next to the code that implements them.

## 2. Findings

### CQ-001: No automated checks on generated data or gameplay
- **Severity:** Low (maintainability; it's the root reason RES-001 shipped) | **Confidence:** High | **Status:** Static
- **Current:** about 9,500 JSON files come from Python. Nothing checks that recipe item IDs exist, that every block has a loot table and model, or that recipe signatures are unique. Those checks were run by hand for this audit (`/tmp/audit/validate.py`). There are no GameTests.
- **Fix (recommended, no production-code change):**
  1. Add `tools/validate_data.py`, based on the audit validator, and run it at the end of `generate_assets.py`. It should fail on unknown `minecraft:` IDs (using a bundled vanilla 1.20.1 item list), missing models/textures/loot, or duplicate recipe IDs.
  2. Optionally, add a `src/gametest` source set with the GameTests proposed in 12 (PER-001, PAR-001, RES-001, a machine round trip). GameTests run with `gradlew runGameTestServer` and don't touch the production code.
- **Validation:** the validator reports the 102 RES-001 files before the fix and 0 after.

### CQ-002: PORTING.md status section is out of date
- **Severity:** Low (documentation) | **Status:** Static
- **Affected:** `PORTING.md`
  - "M4" is still unchecked (`- [ ] M4`), although 4a–4c are all checked.
  - "Later / optional: Tinkers 3, Spartan Weaponry and other integrations" is unchecked, although M7 and M8 are done.
  - "Not ported yet: retrogen, fluids (molten metals), alloy dust tier tooltip, iron/gold dusts": molten metals (M8) and iron/gold dusts (M2.5) are done.
- **Fix:** update the list and add the findings that KuroNeko87 accepts as known gaps (PAR-001…008).

### CQ-003: Inline fully qualified class names
- **Severity:** Informational
- **Affected:**
  - `item/ModTabs` L103 and `client/ClientSetup` L91-102 (`it.hurts.metallurgy_reforged.integration.tinkers.MoltenMetals`, `net.minecraftforge.client.model.DynamicFluidContainerModel`).
  - `misc/PhosphorusLampData` L60.
  - `MetallurgyReforged` L54-55.
  - `effect/MetallurgyEffect` L100.
- These were added as minimal-diff patches during milestones. Use normal imports.

### CQ-004: Mutable public static metal fields filled by reflection
- **Severity:** Informational
- **Affected:** `material/ModMetals` L25-73, `init` L77-93.
- The `public static Metal ADAMANTINE;`-style fields are assigned reflectively from `materials.json`. It's safe today, because overrides can't remove metals (`MaterialLoader.readInto` ignores unknown names). However, a typo in the bundled JSON would leave a field `null` with only a WARN, and that would surface later as an NPE in an effect.
- **Fix (optional):** after `init`, assert that every field is non-null and fail fast with the metal name.

### CQ-005: Generator depends on a local 1.12.2 checkout
- **Severity:** Informational
- `python tools/generate_assets.py <path to 1.12.2 checkout>` needs the original repository. Generated output is committed, so building doesn't need it. Re-generating does. Document the 1.12.2 commit hash used, so that output is reproducible.
