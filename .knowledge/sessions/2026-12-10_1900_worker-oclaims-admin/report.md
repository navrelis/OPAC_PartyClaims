# oclaims-admin: v1.7.2 claims admin mode

Changed: ChunkProtection (admin check first in hasChunkAccess), ClaimsClaimCommands + PlayerClaimActionRequestHandler (admin skips mode permission checker, null-id guard), AdminTabScreen (Act as section), lang en/de, gradle.properties 1.7.2, README, ExportedJars/v1.7.2/CURSEFORGE.md, TeamClaimsAdminModeTestCases + Fabric/NeoForge wrappers.
Checked, no change needed: force path in ServerClaimsManager (claim/unclaim/forceload/anchor limits, team interceptClaim/interceptForceload, area task maxChunks); impersonate/transfer/clear for/claim as/unclaim as accept GameProfile (offline via profile cache); configs load on demand.
Not changed: unclaiming anchor chunks with force (CANT_UNCLAIM_ANCHOR) - would leave stale anchors; unclaimable-dimension check.
Open points: Act as section shows to Admin-tab users (op2/admin-menu node), not the claims-admin-mode node; impersonated offline name shown from the typed name (UUID if unknown); clear-for has no asserting test (async task); hub UI not visually checked in-game.
Evidence: build both loaders OK; Fabric 214, NeoForge 214, FTB 248/248, save compat 4/4 (BUILD SUCCESSFUL 3m58s). Commits 53a9bc17, 7cb11dc8, 12103c34.
