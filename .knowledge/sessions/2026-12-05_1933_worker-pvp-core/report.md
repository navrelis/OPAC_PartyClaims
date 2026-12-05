# pvp-core report

## T1 server core (in progress)
- af0b1120 core: `teamclaims/pvp/` (PvpManager, PvpRules, PvpCommands, PvpSavedData), config (5 options), packet 114 ClientboundPvpStatePacket, ClientPvpState, hooks in CommonEvents.onLivingHurt + ServerCore.canAddLivingEntityEffect ([Team Claims]), lang en+de (40 keys).
- e66daee8 + fix: 15 gametests (TeamClaimsPvpTestCases + Fabric/NeoForge wrappers).
- Test runs: pending (Fabric run in progress). Final section follows when all runs are done.
- 26daf1d0 lead review fixes: duel ends in ServerPlayer.die hook (MixinServerPlayer, [Team Claims]) + tick fallback; combat recorded only when CommonEvents.onLivingHurt lets damage through (PvpRules.onDamageAllowed); fixed cooldown overflow for players without combat; +2 tests (17 total).
- Test recorder with embedded channel (NeoForge hasChannel NPE in tests only).
- Runs so far: Fabric runBootTest 210/210, NeoForge runTeamClaimsGameTest 210/210, Fabric runBootTestFtb 244/244, Fabric save compat 4/4, NeoForge save compat 4/4. Pending: NeoForge FTB rerun, Fabric rerun, full build.
