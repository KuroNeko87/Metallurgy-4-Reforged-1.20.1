# 02: Forge / Minecraft API migration audit

Scope: every 1.12.2 API family that the mod used, its 1.20.1 replacement, and whether the replacement is appropriate. Reference: Forge 47.3.0 (1.20.1) source and MinecraftForge documentation for 1.20.x.

## 1. Migration table

| Area | 1.12.2 | 1.20.1 implementation | Verdict |
|---|---|---|---|
| Registration | `RegistryEvent.Register`, `@ObjectHolder`, `RegistrationConfig` toggles | 16 `DeferredRegister`s, all registered on the mod bus in `MetallurgyReforged` (18 `.register(bus)` calls including the Tinkers fluid registers, which only run when Tinkers is present) | OK |
| Registry names | `metallurgy:<metal>_<type>`, metadata sub-items | Flattened names, same `metallurgy` namespace (03) | OK |
| Event buses | `@Mod.EventBusSubscriber`, `MinecraftForge.EVENT_BUS.register(instance)` for effects | Same pattern. 93 effect instances registered on `MinecraftForge.EVENT_BUS`. Client subscribers use `value = Dist.CLIENT` | OK |
| Lifecycle | preInit/init/postInit, proxies | Mod constructor (materials, registers, config), `FMLCommonSetupEvent`, `FMLClientSetupEvent`. No proxies | OK |
| Block properties | `Material`, `setHardness`, `setHarvestLevel` | `BlockBehaviour.Properties` with `mapColor`, `strength` and `requiresCorrectToolForDrops`. Harvest level via `mineable/pickaxe` + `needs_*_tool` + `metallurgy:needs_tier_5/6` tags. Every block except V.T.N.T. (which breaks instantly, like TNT) is pickaxe-mineable | OK |
| Tool tiers > diamond | `EnumHelper.addToolMaterial` with harvest level 5–7 | `Tier` + `TierSortingRegistry` with tag-gated tiers 5–7 | OK. Note API-003 on overrides |
| Armour material | `EnumHelper.addArmorMaterial` | `ArmorMaterial` implementation keeping the 1.12.2 slot order and `{13,15,16,11}` multipliers | OK |
| Tile entities | `ITickable`, `TileEntity` | `BlockEntity` + `BlockEntityTicker` through `createTickerHelper`. Server and client tickers are separated (client ticker for sounds/particles) | OK. Sidedness note CS-002 |
| Inventories | `ISidedInventory`, `IItemHandler` caps | `WorldlyContainer` + `SidedInvWrapper` exposed through `getCapability` per face | OK. Behaviour notes PER-001, PER-004 |
| Containers / GUI | `IGuiHandler`, `Container`, `GuiContainer` | Plain `MenuType` (no extra data buffer; machine state comes from `ContainerData` and a client-side container), `AbstractContainerMenu`, `AbstractContainerScreen`, `MenuScreens.register` in client setup | OK |
| Synced machine progress | `IInventory.getField` | `ContainerData` | Note API-002 |
| Capabilities | `CapabilityManager.register` + `IStorage` | `RegisterCapabilitiesEvent`, `AttachCapabilitiesEvent`, `ICapabilitySerializable` | Note API-001 |
| Networking | `SimpleNetworkWrapper` with 9 packets | `SimpleChannel metallurgy:main`, protocol "1" required on both sides, 4 packets. Server handlers validate state (Amordrine jump count, Krik max level) and use `enqueueWork`. Client handlers are in `client/ClientPacketHandlers` | OK |
| Config | `@Config` annotation classes | `ForgeConfigSpec`: `metallurgy-common.toml`, `metallurgy-effects.toml` (COMMON) | OK. Coverage in PAR-010 |
| Creative tabs | `CreativeTabs` subclasses | `DeferredRegister<CreativeModeTab>` | OK |
| Entities | `EntityRegistry.registerModEntity` | `DeferredRegister<EntityType>`, `EntityAttributeCreationEvent` for the Pier Knight, renderers in `EntityRenderersEvent` | OK |
| Fluids | `Fluid`/`FluidRegistry`, `BlockFluidClassic` | `FluidType` + `ForgeFlowingFluid` + `LiquidBlock` + `BucketItem`. Client extensions via `initializeClient`. Bucket tint via `DynamicFluidContainerModel.Colors` | OK |
| Harvest drops | `HarvestDropsEvent` | Global loot modifier `metallurgy:tool_effects` (codec-registered, `data/forge/loot_modifiers/global_loot_modifiers.json`) | OK. This is the documented 1.20.1 replacement |
| Ore dictionary | `OreDictionary` | Forge tags (`forge:ingots/*`, `forge:dusts/*`, `forge:ores/*`, `forge:raw_materials/*`, `forge:storage_blocks/*`) | OK |
| Recipes | JSON with `forge:ore_shaped` and `metallurgy:registry_condition` | `minecraft:crafting_shaped/shapeless`, 3 custom `RecipeType`s + serializers (alloying, crushing, sublimation) + a special recipe (`tartarite_paragon`). The converter lost item metadata: **RES-001** | Defect in data, not in API use |
| Furnace fuel | `IFuelHandler` | `FurnaceFuelBurnTimeEvent` (`MiscEvents.fuel`) | OK |
| World generation | `IWorldGenerator` | Configured/placed features + Forge biome modifiers (05) | OK |
| Advancements | `CriterionTrigger` | `SimpleCriterionTrigger` subclasses registered with `CriteriaTriggers.register` | OK |
| Damage sources | `new DamageSource(...)` | `damageSources()` helpers | Parity note PAR-007 |
| Access transformers, mixins | none | none. One reflective write to the mod's own static fields (`ModMetals.init`, L85) | OK (own class, no obfuscation concern) |
| Data generation | hand JSON + 1.12.2 generated folder | Python generator `tools/generate_assets.py` (not Forge datagen). Output is committed | Acceptable. See CQ-002 |

## 2. Findings

### API-001: Player capability `LazyOptional` is never invalidated
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `effect/data/PlayerEffectData.Attacher.attach`, L126-135.
- **Current:** `LazyOptional.of(() -> data)` is handed to the provider, but `event.addListener(optional::invalidate)` is never called.
- **Expected (Forge 1.20.1 capability contract):** providers invalidate their optionals when the entity is removed, so that holders of a cached optional don't keep the old player object alive.
- **Impact:** small memory retention if another mod caches the optional. There is no functional effect inside Metallurgy, which always calls `getCapability` fresh.
- **Fix:** `event.addListener(optional::invalidate);`. Note: if a `PlayerEvent.Clone` handler is ever added, it has to call `original.reviveCaps()` before reading, then `invalidateCaps()` (PER-003).
- **Validation:** code review; respawn and dimension change still work.

### API-002: Machine progress is synced through `ContainerData`, which truncates values to 16 bits
- **Severity:** Low | **Confidence:** High (mechanism), Low (impact) | **Status:** Static
- **Affected:** `machine/FueledMachineBlockEntity`, `data` (L63+).
- **Current:** vanilla `ClientboundContainerSetDataPacket` sends each value as a `short`. Burn time and burn duration above 32,767 ticks wrap on the client, so the flame gauge shows a wrong value. Server logic is unaffected.
- **Reachable?** Metallurgy's own fuels top out at 64 items × 200 ticks (`metallurgy-common.toml` max), and vanilla lava is 20,000, so no. Only fuels from other mods with a burn time above 32,767 would trigger it. Vanilla furnaces have the same limitation.
- **Fix (optional):** send burn values scaled (e.g. percent) or split into two shorts.
- **Validation:** a fuel with a burn time of 40,000 via datapack/KubeJS shows a correct gauge.

### API-003: The `materials.json` override only partly re-tiers ores and can crash on null objects
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `material/MaterialLoader.load/merge/parse`, `PORTING.md` "Material overrides".
- **Current:**
  1. Ore mining requirements come from data tags generated at build time (`mineable/pickaxe`, `needs_*_tool`, `metallurgy:needs_tier_*`), so changing `ore_harvest_level` in the override changes the light level and tooltip but **not** which pickaxe can mine the ore. In 1.12.2, overriding the stat changed the block's harvest level.
  2. An override like `"tool_stats": null` merges as `JsonNull`, then `getAsJsonObject` throws in `parse` during mod construction, which crashes the game. The error message doesn't point at the config file.
- **Fix:** (1) document that mining tiers are data-driven (datapack tag override), or apply them at runtime. Documenting is recommended. (2) Wrap `parse` per entry with a clear error naming `config/metallurgy/materials.json`, and skip null values in `merge`.
- **Validation:** an override with `"tool_stats": null` gives a readable error, or is ignored with a warning.
