# cc-picker2: claim colour picker (CCb), work in progress

Progress so far (final report follows in step 6):
- Step 1 cd710ede: `@Override` back above `setCastValue`; `:Fabric:compileGametestJava :NeoForge:compileGametestJava` exit 0, no errors.
- Step 2 f26902ca: automatic colour fix, row write fails when the box filter refuses the text, no revert into a replaced config.
- Step 3 543e0732: 2 tests through the client's real option storage.
- Step 4: runBootTest "All 179 required tests passed", runTeamClaimsGameTest "All 179 required tests passed"; clean build running.
