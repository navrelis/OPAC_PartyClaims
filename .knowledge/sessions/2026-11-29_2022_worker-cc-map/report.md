# cc-map: claim opacity on Xaero's maps (plan row CCc)

## Step 1: the plan checked against the jars (javap of only the target classes and their callers)

Jars: the pack's `xaeroworldmap-fabric-1.21.1-1.47.0` and `xaerominimap-fabric-1.21.1-26.6.0`, plus Modrinth's NeoForge builds `SnQ4SoDe` (1.47.0) and `irjR7dHk` (26.6.0). On NeoForge the target methods have the same instruction sequence (compared without Minecraft names), and the mod ids and versions are the same.

- Methods (both maps, same on both loaders apart from mapping): `protected int[] getColors(ResourceKey,int,int)`, `public int[] getChunkHighlitColor(ResourceKey,int,int)`, `private int getClaimsColor(IPlayerChunkClaimAPI,ResourceLocation)` (one call to `getColor`, one return). World Map only: `private long accountClaim(ResourceLocation,long,IPlayerChunkClaimAPI)` (one return, also for no claim).
- `getColors`: two early null returns (claims off, no claim), then neighbours through `claimsManager.get` only (never `getClaimsColor`), then 1x `getClaimsColor` of the drawn claim, then 2x `Integer.intValue` with no branch in between. World Map: fill, then border. Minimap: border, then fill. No other `intValue`.
- `getChunkHighlitColor`: calls the superclass (and so `getColors`), returns early without a claim or anchor, then 1x `getClaimsColor` of the same chunk and 1x `intValue` (border, for the anchor mark).
- **Missing in the plan:** the World Map only re-uploads highlights when `calculateRegionHash` changes, and it saves that hash on disk. `accountClaim` adds the colour to the hash, but not the opacity, so `onChunkChange`/`onDimensionChange` (which only drop the cached hash) would redraw nothing. The opacity has to go into the result of `accountClaim`. The `intValue` calls in `calculateRegionHash` must stay as they are. The Minimap has no hash: its listener raises a version number, which is enough.
- Not an issue: `getClaimsColor` is also used by `accountClaim` (for neighbours too) and by the tooltips, but `getColors`/`getChunkHighlitColor` always call it again before they read. Blending never divides by alpha. The Minimap's `WorldMapHighlighter` only passes World Map colours on, so nothing is scaled twice.
- **Mixin (bytecode of sponge-mixin 0.15.5):** `required: false` only turns `InvalidMixinException` into a warning. A failed `require` is an `Error` and would break loading the map class. So: `defaultRequire: 0` and our own check in `postApply`; until it passes, the handlers change nothing.

Injection points: `getClaimsColor` HEAD (remember, replaces RETURN: also overwritten when the method throws), `Integer.intValue` in `getColors` (2) and `getChunkHighlitColor` (1), `accountClaim` RETURN (World Map, hash; unchanged at 100 %).

## Interim state (the final report replaces this section)

- Tests came first: `:Fabric:runBootTest` with stubs (1f57f84f) ran 179 tests and 9 failed. All 9 are new and failed because the feature was missing. The 10th new test (100 % keeps the old result) and the 169 old tests passed.
- With the implementation (69483a41), `:Fabric:runBootTest` passed: "All 179 required tests passed" (169 old, 10 new). After that, only blank lines in the license headers changed.
- Running now, no result yet: a temporary, deliberately uncommitted check in `TeamClaimsXaeroMapTestCases` (marked TEMPCHECK, to be removed) that runs the real Xaero classes through the Mixin transformer, on Fabric and then NeoForge. If it is still there, remove it with `git checkout -- <that file>`.
- Not started: the final NeoForge test run without the temporary check, clean builds, checking the jars.
