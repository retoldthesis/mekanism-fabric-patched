# Changelog

Based on the community Fabric port MekanismForFabric **v1.20.1-0.1.1.12**.

## 0.1.1.12-patched.7 - 2026-12-25
- Fixed blank/missing inventory icons for all factories (and every other `mekanism:composite` model) when ModernFix `dynamic_resources` is on: the composite's child models never had their parents resolved and baked to zero quads. See `patches/composite-parents`.

## 0.1.1.12-patched.6 - 2026-12-23
- Fixed the `Stack size changed by a different amount (N) than requested (0)` ERROR flood (a stack trace per tick, 25,000+ lines in minutes) from an Electrolytic Separator draining gas into a gas tank item. Fabric `Storage.insert` returns the amount inserted, the ported log check expected Forge's remainder (0). Transfers were fine, only the check was wrong. See `patches/insert-log-fix`.

## 0.1.1.12-patched.5 - 2026-12-21
- Fixed a dedicated server crash (`NoClassDefFoundError: net/minecraft/class_1132`) when crafting with Mekanism items, for example in an AE2 crafting terminal. A client-only class was named in the recipe upgrade code. See `patches/server-class-fix`.

## 0.1.1.12-patched.4 - 2026-12-21
- Fixed a server crash (`This registry can't create intrusive holders`) when a fluid got into an Electrolytic Separator. Same call was in the Oredictionificator and the JEI helper. See `patches/fluid-fixes`.
- Fixed buckets not fitting into the Electrolytic Separator, Rotary Condensentrator, Chemical Washer, PRC, Nutritional Liquifier and Fluidic Plenisher: their tank sizes were still in the wrong unit (x81).
- Shift+scroll mode switching works again (Configurator, tanks, jetpack...). The original mixin was removed in patched.1 because it crashed; it's rewritten without the local capture. See `patches/scroll-fix`.
- Water in GUI gauges and pipes is blue again instead of white/grey; Fabric's vanilla water handler returns white when asked without a world position. See `patches/water-tint`.
- Upgrade window (and crafting window) slots: the item showed up in the top-left corner of the GUI instead of in the window slot, because vanilla's private `renderSlot` can't be overridden like on Forge. A small mixin now hands virtual slots to the window element. See `patches/virtual-slot-render`.

## 0.1.1.12-patched.3 - 2026-12-21
- Fixed the crash `An outer transaction is already active on this thread` (for example shift-clicking a fluid item into a machine). All 241 places that opened an outer transaction now open a nested one when another transaction is already running. See `patches/txfix`.
- New: `mekanism-compat-recipes` 0.1.0, 65 AE2 / Farmer's Delight recipes the port was missing.

## 0.1.1.12-patched.2 - 2026-12-20
- Fixed cardboard boxes not unpacking (the break-permission check in `BlockCardboardBox.canReplace` was inverted). One byte. See `patches/cardboard-box-fix`.

## 0.1.1.12-patched.1 - 2026-12-19
- Runs on Fabric Loader 0.16.14 (dependency lowered from `>=0.18.3`).
- Bundles MixinExtras 0.5.0.
- Removed the bundled fabric-permissions-api 0.3.3: it broke Simple Voice Chat on 1.20.1 (missing method).
- Removed `LevelRendererMixin` (conflicted with Sodium) and `MouseHandlerMixin` (crash on scroll from an uninitialised LocalRef).
- Made mixin injectors non-fatal (`defaultRequire` 1 -> 0).
- `BlockModelDeserializerMixin` now returns null instead of throwing on models with a foreign `loader` key, which fixes purple Tinkers' Construct / Sophisticated Backpacks models.
