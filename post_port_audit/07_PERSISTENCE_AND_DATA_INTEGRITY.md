# 07: Persistence and data integrity

## 1. Persistent state inventory

| State | Storage | Save/load reviewed | Notes |
|---|---|---|---|
| Alloyer/crusher inventory, burn time, progress, speed boost, stored XP | `FueledMachineBlockEntity.saveAdditional/load` L311-332 (`ContainerHelper`) | Yes | Contents drop on break (`MachineBlock.dropContents` L92-99) |
| Sublimation chamber metal/fuel, fuel time, active time, effect, affected players | `SublimationChamberBlockEntity` L337-362; update tag L366-376 for the client renderer | Yes | Item-loss bug PER-001 |
| Player effect data (bundles, Krik height, counters) | Capability `metallurgy:effect_data`, `PlayerEffectData.save/load` L93-104 | Yes | Not copied on death (PER-003). Login sync CS-004 |
| Phosphorus lamp positions | `SavedData` per dimension (`PhosphorusLampData`), updated from `PhosphorusLampBlock.onPlace/onRemove` L92-107 | Yes | PER-004 |
| Pier Knight owner | Synched entity data (UUID) + `addAdditionalSaveData` L256; owner flag in `getPersistentData()` | Yes | Removed on knight death/despawn (`PierKnight` L217) |
| Gadget/effect flags on entities (buckler hit, Lemurite flag, Ceruclase shield centre, gauntlet delay, Sanguinite state, Damascus) | `Entity.getPersistentData()` (`ForgeData`) | Yes | Footprint: PRF-002 |
| Item NBT (detector tuning, Celenegil/Electrum toggle, Tartarite paragon metal) | Item tags | Yes | Mithril no longer writes enchant NBT (documented change) |
| Configs | `metallurgy-common.toml`, `metallurgy-effects.toml`, optional `config/metallurgy/materials.json` | Yes | Robustness API-003 |
| World data from 1.12.2 | N/A | | 1.12.2 worlds can't be upgraded (REG-001) |

Runtime: save/reload of machines and player data has only been exercised informally (the user played and relogged during M3–M6). There is no recorded, targeted save/reload test (12_TESTING_RESULTS).

## 2. Findings

### PER-001: The sublimation chamber deletes excess metal inserted by automation
- **Severity:** Medium (permanent item loss) | **Confidence:** High | **Status:** Static (inherited from 1.12.2)
- **Affected:**
  - `machine/SublimationChamberBlockEntity.canPlaceItem` L258-266.
  - `canPlaceItemThroughFace` L268-271.
  - The capability via `SidedInvWrapper`.
  - The end of the effect at L190-196 (`items.set(METAL_SLOT, ItemStack.EMPTY)`).
- **1.12.2:** the same design. `TileEntityChamber.isItemValidForSlot` L167-180 only checked `count < recipeAmount`, the slot limit was 64, and L337 cleared the slot. So 1.12.2 had the same bug, and in 1.12.2 it didn't even check that the item matched.
- **1.20.1:**
  - Right-clicking inserts exactly the recipe amount (`insert` L95-103), so that path is correct.
  - A hopper inserts 1 item per transfer, so it stops at the recipe amount. That path is safe too.
  - Pipes and other mods' item transport (`IItemHandler.insertItem` through `SidedInvWrapper`) insert up to 64 in one call once `canPlaceItem` passes (count < recipe amount).
  - When the effect ends, the whole slot is cleared, so everything above the recipe amount is destroyed.
- **Expected:** consume exactly the recipe amount, or never accept more than it.
- **Fix:** the minimal and safest option is to override `getMaxStackSize()` per slot. `WorldlyContainer` has no per-slot limit, so the better route is to replace the `SidedInvWrapper` with a small `IItemHandler` whose `getSlotLimit(METAL_SLOT)` returns the recipe count, or to clamp in `setItem`. Also change L193 to `items.get(METAL_SLOT).shrink(recipeCount)` so a mistake can never delete more than one batch.
- **Risks:** low. It changes 1.12.2 behaviour only by removing item loss. **This is a bug fix, not a parity change, and should be noted in PORTING.md.**
- **Depends on:** none.
- **Validation:** GameTest: insert 64 adamantine blocks through an `IItemHandler` from the top face, let the effect run out, and check that 64 minus the recipe amount remain (or that only the recipe amount was accepted).

### PER-002: Empty buckets can't be extracted from the fuel slot by automation
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `machine/FueledMachineBlockEntity.canTakeItemThroughFace` L303-306 (outputs only). The fuel slot keeps the bucket (`getCraftingRemainingItem`, L191; `canPlaceItem` L285 allows a bucket only when the slot holds no bucket).
- **Current:** a lava bucket fed in by a hopper leaves an empty bucket that a hopper below can't pull out, so the next lava bucket can't be inserted. Automated lava fuelling stops after one bucket.
- **Vanilla reference:** `AbstractFurnaceBlockEntity.canTakeItemThroughFace` allows taking a water bucket or bucket from the fuel slot through the DOWN face.
- **1.12.2:** not verified in this audit. Check `TileEntityAlloyer.canExtractItem` before changing, if strict parity matters.
- **Fix:** allow extraction of `Items.BUCKET` from the fuel slot through `Direction.DOWN`.
- **Validation:** hopper → lava bucket → machine → hopper: several buckets in a row are consumed.

### PER-003: Player effect data is not copied on respawn
- **Severity:** Informational | **Confidence:** High | **Status:** Static (same as 1.12.2)
- **Current:** there is no `PlayerEvent.Clone` handler for `PlayerEffectData`, so Krik height, Amordrine jump count and bundle caches reset on death. They are recomputed from equipment, so nothing is lost except the Krik level.
- **1.12.2:** no Clone handling for this capability either (only Amordrine's item keeping, which is ported as `AmordrineEffect.copyToRespawned`).
- **Optional:** copy `krikHeight` on Clone (`original.reviveCaps()` first). It's a usability improvement, not parity.

### PER-004: Phosphorus lamp registry trusts its own list
- **Severity:** Informational | **Status:** Static
- `PhosphorusLampData.isNearLamp` L56-67 doesn't check that a lamp block still exists at the stored position. Positions are removed in `onRemove`, which covers players, explosions, pistons (`PushReaction.DESTROY`, which runs `onRemove`) and `/setblock`. Only external editors that bypass block callbacks (e.g. WorldEdit fast mode, NBT editors) can leave stale entries, which then keep blocking spawns.
- **Optional:** verify `level.getBlockState(lamp).is(PHOSPHORUS_LAMP)` in the loop, and drop the entry if it fails. This fits together with PRF-003.
