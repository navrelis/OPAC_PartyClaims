# pvp-core report

## T1 server core (in progress)
- af0b1120 core: `teamclaims/pvp/` (PvpManager, PvpRules, PvpCommands, PvpSavedData), config (5 options), packet 114 ClientboundPvpStatePacket, ClientPvpState, hooks in CommonEvents.onLivingHurt + ServerCore.canAddLivingEntityEffect ([Team Claims]), lang en+de (40 keys).
- e66daee8 + fix: 15 gametests (TeamClaimsPvpTestCases + Fabric/NeoForge wrappers).
- Test runs: pending (Fabric run in progress). Final section follows when all runs are done.
