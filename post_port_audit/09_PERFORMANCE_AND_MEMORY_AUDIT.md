# 09: Performance and memory audit

**No profiling was done.** The environment has no game runtime, and the user's sessions didn't include Spark or a similar profiler. Everything below comes from code inspection; impacts are estimates and are marked "Probable but requires testing" unless stated otherwise.

## 1. Hot paths reviewed

| Hot path | Frequency | Cost per call | Assessment |
|---|---|---|---|
| Effect `LivingTickEvent` handlers (15 classes) + `PlayerTickEvent` handlers (7) | every living entity / player, every tick | `getLevel` → `isEnabled` (cached config value) + `armorLevel` (4 slot reads, `instanceof`, a Tartarite NBT check) | PRF-001 |
| `GadgetEvents.onLivingTick` L55-60, `GauntletItem.tickPunched` L104-108 | every living entity, every tick (server) | `getPersistentData()` | PRF-002 |
| `MiscEvents.denySpawn` → `PhosphorusLampData.isNearLamp` L56-67 | every natural spawn placement check | linear scan of all lamps in the dimension | PRF-003 |
| Metal detector scan (`GadgetClientEvents.scanOres`) | every 5 ticks, **only while a detector is held** and off cooldown | 17³ = 4,913 block state reads | OK |
| Goggles scan + x-ray render (`scanRedstone`, `onRenderLevel` L223+) | scan every 10 ticks and render every frame, **only while goggles are worn** | 4,913 reads per scan; one block model render per detected component per frame | PRF-004 |
| Machine server tick | every tick per loaded machine | `canProcess()` → full recipe lookup | PRF-005 |
| Global loot modifier `tool_effects` | every block/entity loot roll | early exit when the tool isn't a Metallurgy tool | OK |
| Worldgen | per new chunk | about 190–237 extra ore attempts (Overworld) | WG-001 |
| Resource loading | startup and reload | 9,559 JSON files; 2,766 Spartan log lines (RES-002) | Startup time not measured |

## 2. Findings

### PRF-001: Many per-entity tick listeners each check equipment
- **Severity:** Low | **Confidence:** Medium | **Status:** Probable but requires testing
- **Affected:** the 15 effect classes subscribed to `LivingEvent.LivingTickEvent` and the 7 to `TickEvent.PlayerTickEvent`; `effect/MetallurgyEffect.getLevel` L108-117 and `armorLevel` L81-95.
- **Current:** for each living entity in loaded chunks, every tick, each listener runs `getLevel`, which is 4 armour-slot reads plus `instanceof`. With 500 entities that's about 7,500 listener calls and 30,000 slot reads per tick. Each is cheap (no allocation), so this is likely under 1 ms/tick, but it grows with mob farms. 1.12.2 had the same structure.
- **Fix (optional):** one `LivingTickEvent` dispatcher that computes the entity's metal set once (cache per entity, invalidated on `LivingEquipmentChangeEvent`) and calls only the effects of the metals it wears or holds.
- **Validation:** Spark profile of a 300-mob farm with and without the mod. Act only if `metallurgy` shows above about 2% of tick time.

### PRF-002: `getPersistentData()` adds a `ForgeData` tag to every living entity
- **Severity:** Low | **Confidence:** High (mechanism) | **Status:** Static
- **Affected:** `gadget/GadgetEvents.onLivingTick` L60 (reads `BUCKLER_HIT` on every entity), `gadget/GauntletItem.tickPunched` L106, and the Lemurite flag check L124 (visibility event).
- **Current:** Forge's `Entity.getPersistentData()` creates the tag when it's absent, and `saveWithoutId` then writes `ForgeData:{}` for every living entity that ever ticked near a player. That's a small size increase in every entity save and one allocation per entity. It's harmless, but unnecessary.
- **Fix:** keep transient flags (buckler hit, punch delay) in a server-side `WeakHashMap<LivingEntity, …>` or an entity capability attached only when set. Alternatively, only tick entities in a `Set` populated when a punch or buckler hit happens.
- **Validation:** NBT dump of a vanilla zombie before and after (no `ForgeData` key).

### PRF-003: Spawn denial scans every lamp in the dimension
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `misc/PhosphorusLampData.isNearLamp` L56-67, called from `misc/MiscEvents.denySpawn` L26-30 for each `SpawnPlacementCheck`.
- **Current:** O(number of lamps) per spawn attempt, plus `level.isLoaded` per lamp in range. That's fine for tens of lamps, and noticeable with hundreds (lamps are cheap lighting).
- **Fix (optional):** index lamps by chunk (`Long2ObjectMap<LongSet>`) and check only the chunks within range (range ≤ 64 → at most 9×9 chunks). Combine with PER-004.
- **Validation:** place 500 lamps and compare `denySpawn` time in Spark.

### PRF-005: Machines search every recipe on every burning tick
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:**
  - `machine/FueledMachineBlockEntity.tick` L155-170 calls `canProcess()` each tick while burning.
  - `CrusherBlockEntity.currentRecipe` L54-57 and `AlloyerBlockEntity` L56 call `recipe/ModRecipes.findCrushing/findAlloying/findSublimation` L62-93.
- **Current:**
  - Each call does `getAllRecipesFor(type)`, which copies the recipe list in 1.20.1, and then a linear scan (122 crushing, 18 alloying recipes).
  - The cost is one list allocation plus up to 122 `Ingredient.test` calls per crusher per tick.
  - Vanilla furnaces use `RecipeManager.CachedCheck` to avoid exactly this.
- **Fix:**
  - Cache the last matched recipe per block entity, and re-check it only when the input slots change (`setChanged` / `setItem`).
  - Or use `RecipeManager.createCheck`-style caching.
- **Validation:** Spark with 50 running crushers. Act only if it's measurable.

### PRF-004: Goggles x-ray renders block models in immediate mode every frame
- **Severity:** Informational | **Status:** Probable but requires testing
- **Affected:** `client/GadgetClientEvents.onRenderLevel` L223+, `XRayRenderTypes`.
- **Current:** only while Etherium goggles are worn, every detected redstone component within 8 blocks is re-rendered each frame. A dense redstone build (hundreds of components) can cost FPS while the goggles are on.
- **Fix (optional):** cap the rendered count (nearest N) or cache a `VertexBuffer` rebuilt on each scan.
