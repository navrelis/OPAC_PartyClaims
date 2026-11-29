## cc-compile: claims opacity compiles, tests, compatibility (DONE)

- Step 1 (fe19f9cc, f5942c00): `./gradlew -q :Fabric:compileGametestJava :NeoForge:compileGametestJava` -> exit 0. Fixes: `ClientPlayerClaimInfoManager.onAdd` gave no opacity (now `null`: not sent, main = 100 %); test API casts, `ByteBuf` wrapping. Rule check of the previous worker's code: no rule broken (own NBT key "o", "co" capability, 100 % without server support, redraw for all receivers via `handleClaimsProperty`, team option path persists it, top byte masked in /about, welcome title, MainMenu, hub map).
- Step 2 (fe19f9cc): de_de `…playerConfig.claims.opacity` = "Deckkraft des Claim-Bereichs" (de_de holds fork keys only, en_us order); `PlayerConfigScreen.Builder` skips the row while `!isClaimsOpacitySupported()`.
- Step 3 (005d3628): `:Fabric:runBootTest` -> "All 169 required tests passed", BUILD SUCCESSFUL; `:NeoForge:runTeamClaimsGameTest` -> "All 169 required tests passed", BUILD SUCCESSFUL (1.5.0 had 156; +13 color tests). The first run failed 2 new tests for test mistakes only (1.5.0 has 16 transformers, not 17; a missing name decodes as "").
- Step 4 (5aa26a01, read only): the pack jar (sha256 b80d9fb2…, confirmed) vs a scratchpad build of 9e76e6a2 (sha256 02ca0640…). Same size (2,517,594 bytes), version `1.5.0+opac.0.32.7`, 1,290 files (1,269 classes, 21 resources) + 253 dirs, same order. Per-file sha256: 1,289 of 1,290 identical. Only difference: `META-INF/MANIFEST.MF` `Implementation-Timestamp`/`Timestampe` (build time, build-only). The file name differs (renamed for the pack), not the content.

| Case | Expected | Actual | Test |
|---|---|---|---|
| old server -> old client | 1.5.0 bytes round-trip | pass | oldAndNewClientsAndServersOnTheWire |
| new server -> old client | colours/names unchanged, "o"/"co" ignored, unknown option id skipped | pass | same |
| new packet without opacity | byte-identical to 1.5.0 | pass | same |
| old server -> new client | opacity null = 100 %, no "co" = row hidden | pass | same |
| new server -> new client | colour + opacity 40 arrive | pass | same |
| saved FFRRGGBB / 80RRGGBB | int unchanged, drawn as 1.5.0 at 100 %/missing | pass | serverSendsOpacityNextToTheColour, savedColoursAreDrawnAsBefore |
| 8-digit value from an old client (real packet) | stored as is, opacity unchanged | pass | eightDigitColourFromAnOldClient |
| existing server config | claims.opacity once where claims.color is; 2nd load no change | pass | existingServerConfigGetsOpacityOnce |
| black | stored as 010101 | pass | pickedBlackIsNotTheAutomaticColour |
| team / range 0-100 / sub inherits main | as colour | pass | teamOpacityIsSharedAndPersisted, serverSendsOpacityNextToTheColour |

Changed files: ClientPlayerClaimInfoManager, PlayerConfigScreen, de_de.json, TeamClaimsColorTestCases, TeamClaimsColorTest (Fabric), TeamClaimsColorTestNeoForge.
Open points:
- The old side is the 1.5.0 encoder and decoder copied from 9e76e6a2 into the test, not the 1.5.0 jar's classes.
- A new world with an existing 1.5.0 config file runs no transformers (upstream behaviour, ServerDataInitializer), so `claims.opacity` stays non-configurable there until it is added by hand. The main checkout's stale `run-boottest/config/openpartiesandclaims-server.toml` lacks it; my worktree's run dirs were fresh. Not verified on the main checkout's run dir.
- Redraw for other players and the 0 % hub map were checked by code reading and unit values, not in a running client.
- Background tasks: all ended (lock wait, quiet waits, build, monitors). Game lock released.
