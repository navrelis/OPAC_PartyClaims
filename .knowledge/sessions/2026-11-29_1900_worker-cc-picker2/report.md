# cc-picker2: claim colour picker (CCb), work in progress

Progress so far (final report follows in step 6):
- Step 1 cd710ede: `@Override` back above `setCastValue`; `:Fabric:compileGametestJava :NeoForge:compileGametestJava` exit 0, no errors.
- Step 2 f26902ca: automatic colour fix, row write fails when the box filter refuses the text, no revert into a replaced config.
- Step 3 543e0732: 2 tests through the client's real option storage.
- Step 4: runBootTest "All 179 required tests passed", runTeamClaimsGameTest "All 179 required tests passed"; clean build running.

Next steps if a successor continues:
- Step 4: check the clean build (`:Fabric:clean :NeoForge:clean :Common:clean :Fabric:build :NeoForge:build --no-build-cache`, output in the scratchpad `clean-build.txt`); compare `git status --porcelain --ignored` before/after (scratchpad `files-before.txt`/`files-after.txt`) before removing anything.
- Step 5 (lead rules): `run-client1/options.txt` prepared (master volume 0, de_de, guiScale 4; ignored by git). Take `/f/Coding/.knowledge/game.lock`, start `:Fabric:runClient` with `JAVA_TOOL_OPTIONS=-Dfabric.addMods=F:\Coding\NytheriaDirector\build\libs\nytheria-director-1.2.0.jar -Dnytheria.director.virtualMouse=true` (Fabric API already on the runtime), send `sounds block:["*"]`, no `marker`, no `perf_create_world` (create the world by hand: screen_click keys `menu.singleplayer`, `selectWorld.create`). Open the OPAC menu with key binding `gui.xaero_pac_key_open_menu`. Shots: 213x120 and 480x270 at scale 4 in German, one normal size in English; normal colour with opacity, automatic, inherited (sub-config), refused, keyboard focus. Refused: world with cheats OFF (owner is not op), claim one chunk, then set `maxPlayerClaims = 0` in the world's `serverconfig/openpartiesandclaims-server.toml` and reopen; the server then refuses config writes. Everything else NOT CHECKED.
- Open points so far: a late answer after a timeout can show a false "refused" on a later Done (never a false success; no request ids in the wire format). A party admin's refused write to the party claims config gets no answer (server line 158) and shows the timeout. The map note (CCc) has no free 4th status line at 213x120 (layout uses 116 of 120 px); it must share the 3 status lines.
