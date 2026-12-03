# 06: Client / server separation and synchronisation

## 1. What was reviewed
- Every class outside `client/` that imports `net.minecraft.client.*` or `com.mojang.blaze3d.*`: `integration/jei/*`, `integration/tinkers/MoltenMetals`, `fluid/ModFluids`, `item/MetalTooltips`.
- Every reference from common code to classes in `client/`.
- The network channel `metallurgy:main` and its 4 packets.
- Server-authoritative logic in effects, gadgets and machines.
- Config sides.

| Area | Result |
|---|---|
| Client event subscribers | All `@Mod.EventBusSubscriber(value = Dist.CLIENT)` (ClientSetup, EffectClientEvents, GadgetClientEvents, ExternalWeaponTooltips, key mappings) |
| JEI plugin | Only loaded by JEI (client-only; `mods.toml` `side="CLIENT"`) |
| Fluid client extensions (`ModFluids.TarFluidType`, `MoltenMetals.MoltenType`) | Standard `initializeClient(Consumer<IClientFluidTypeExtensions>)` anonymous classes. Forge only calls this on the client. OK |
| Packets | `SyncBundlePacket` and `TotemAnimationPacket` (S→C) dispatch via `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, …)` into `client/ClientPacketHandlers`. `AmordrineJumpPacket` and `KrikLevelPacket` (C→S) are validated on the server (armour present, jump count, max level). All handlers use `enqueueWork`. Protocol version "1" is required on both sides |
| Authority | Effects that change the world (drops, damage, block changes, Pier Knight, chamber) run on `!level.isClientSide`. Movement effects (Amordrine, Krik, Quicksilver) use client prediction plus server validation, like 1.12.2 |
| Runtime | Only the **integrated** server (single player) has run. **No dedicated server or LAN/multiplayer session has been tested.** See CS-001 |

## 2. Findings

### CS-001: Not tested on a dedicated server
- **Severity:** Medium (risk of a server crash at startup or on first block-entity tick) | **Confidence:** Medium | **Status:** Unverified
- **Why it matters:** single player runs the integrated server in a client JVM, so client classes are always present and a side-safety mistake can't show up there. The static review found no definite violation, but it found three "safe by convention" spots (CS-002, CS-003, MoltenMetals' client imports) that only a dedicated server run can confirm.
- **Validation (mandatory before any release):**
  1. `gradlew runServer` with no other mods, then with Tinkers + Spartan (+ Mantle).
  2. In each configuration, check that the server starts, generates spawn, and accepts a client.
  3. Place and run an alloyer, a crusher and a sublimation chamber. Equip Krik, Amordrine and Ignatius armour. Use a gauntlet, the goggles and the detector. Throw V.T.N.T. Summon a Pier Knight.
  4. Check `logs/latest.log` for `NoClassDefFoundError`, `RuntimeException: Attempted to load class … for invalid dist DEDICATED_SERVER`, or `ClassNotFoundException`.
- **Depends on:** none. Do it before other fixes, so regressions can be told apart from existing problems.

### CS-002: Common machine blocks reference client tick methods
- **Severity:** Low | **Confidence:** Medium (expected to be safe) | **Status:** Probable but requires testing
- **Affected:** `machine/AlloyerBlock.getTicker` L54-58, `machine/CrusherBlock.getTicker` L57, `machine/SublimationChamberBlock.getTicker` L100 → `client/MachineClient::tickMachine` / `::tickChamber` (MachineClient imports `net.minecraft.client.Minecraft`).
- **Analysis:** method references compile to `invokedynamic`, which is only linked when that branch runs (`level.isClientSide`), and that never happens on a dedicated server. Many mods ship this pattern and it works, but it relies on JVM lazy linking rather than an explicit side guard, and it would break if `MachineClient` ever gains a static initialiser that touches client classes.
- **Fix (optional, defensive):** return `null` for the client ticker when `FMLEnvironment.dist.isDedicatedServer()`, or move the client ticker behind a small `ClientHooks` interface set from client setup.
- **Validation:** CS-001.

### CS-003: `MetalTooltips` imports `Screen` (client) and is used from common items
- **Severity:** Low | **Confidence:** Medium | **Status:** Probable but requires testing
- **Affected:** `item/MetalTooltips` L17 (`Screen.hasShiftDown/hasControlDown`), called from `appendHoverText` in `MetalTools.*`, `MetalArmorItem`.
- **Analysis:** vanilla only builds tooltips on the client, so a dedicated server never runs this code. Some server-side mods do call `getTooltipLines` on the server, though (e.g. for chat item links or search indexing), and that would load `Screen` → `NoClassDefFoundError`.
- **Fix:** read the modifier keys through a client-only helper, or guard with `FMLEnvironment.dist.isClient()`, and return the "collapsed" tooltip on the server.
- **Validation:** CS-001. Optionally call `stack.getTooltipLines(null, TooltipFlag.NORMAL)` from a server command in a dev server.

### CS-004: Krik altitude level is not synced to the client on login
- **Severity:** Low | **Confidence:** High | **Status:** Static (inherited from 1.12.2)
- **Affected:** `effect/data/PlayerEffectData.krikHeight` (saved L93/L104), `client/EffectClientEvents.changeKrik` L98-110, `network/KrikLevelPacket`.
- **Current:** the client keeps its own copy (prediction) and the server saves its value. After a relog the server still has, say, 3, while the client starts at 0. The client applies hover movement and shows the HUD from 0. The next key press makes the client 1 and the server 4.
- **1.12.2:** identical design (`PacketKrikEditPlayerLevel`, no login sync), so this is parity. It's still a real, small desync.
- **Fix (recommended):** send the saved `krikHeight` to the player on `PlayerLoggedInEvent`, `PlayerRespawnEvent` and `PlayerChangedDimensionEvent`, either through the existing `SyncBundlePacket` or a small `KrikSyncPacket`.
- **Validation:** set level 3, relog, and check that the HUD shows 3 and the hover height matches.

### CS-005: Effect roster and material overrides are not synced from server to client
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:**
  - `config/EffectsConfig`: COMMON config, never sent to clients.
  - `material/MaterialLoader`: the `config/metallurgy/materials.json` override is local, as documented in PORTING.md.
- **Impact:** if a server disables an effect or changes stats, clients show stale tooltips (effects listed, old damage numbers). Gameplay is server-authoritative, so nothing breaks, but players are misled. Changed tool attack damage/speed is also predicted client-side for the attack cooldown.
- **Fix (optional):**
  - Make the effect roster a `SERVER` config (synced automatically by Forge) or send it at login.
  - For materials, send a hash at login and warn (or disconnect with a clear message) on mismatch.

### CS-006: `MoltenMetals` imports client rendering classes in a common class
- **Severity:** Informational | **Status:** Static
- `integration/tinkers/MoltenMetals` L10-18 imports `RenderSystem`, `Camera`, `ClientLevel`, `FogRenderer` and `FogShape`, but they are only used inside the anonymous `IClientFluidTypeExtensions`. That's the standard Forge pattern (the same as `ModFluids`) and safe. It's covered by the CS-001 test with Tinkers on a dedicated server.
