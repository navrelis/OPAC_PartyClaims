## cc-compile: claims opacity compiles, tests, compatibility (IN PROGRESS)

Status: steps 1-2 done, step 3 waiting for the game lock (held by the stress test), step 4 building the 1.5.0 reference jar.

- Step 1 (f5942c00, fe19f9cc): `./gradlew -q :Fabric:compileGametestJava :NeoForge:compileGametestJava` -> exit 0.
  Fixes: `ClientPlayerClaimInfoManager.onAdd` passed no opacity (now `null` = not sent, main 100 %); test file API casts (`getValueType` via `PlayerConfigOptionSpec`), `ByteBuf.copy()` wrapped in `FriendlyByteBuf`.
  Rule check of the previous worker's code: no rule broken found (opacity sent in its own NBT key "o", "co" capability flag, 100 % without server support, redraw on change for all receivers via `handleClaimsProperty` -> `syncToPlayersSubClaimPropertiesUpdate`, team sub-configs persist it through the generic team option path, top byte masked in `/about`, welcome title, MainMenu and hub map).
- Step 2 (fe19f9cc): de_de `gui.xaero_pac_player_config_playerConfig.claims.opacity` = "Deckkraft des Claim-Bereichs" (de_de holds fork keys only, placed in en_us key order); `PlayerConfigScreen.Builder` skips the `claims.opacity` row while `!isClaimsOpacitySupported()`.
- Step 3: new tests `oldAndNewClientsAndServersOnTheWire`, `eightDigitColourFromAnOldClient`, `savedColoursAreDrawnAsBefore`, `existingServerConfigGetsOpacityOnce` (Fabric + NeoForge wrappers). Not run yet.
