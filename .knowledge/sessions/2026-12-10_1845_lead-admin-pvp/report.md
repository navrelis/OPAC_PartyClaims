# v1.7.2 lead report: claims admin mode + PvP fixes

Branch `fix/admin-mode` (from fabric-port 1.7.1). Jars in `ExportedJars/v1.7.2/` (gitignored), Fabric jar in the Nytheria dev instance (1.7.1 moved to `F:\Coding\NytheriaDevelopment\mods_backup\`).

## Per requirement
- "admin mode doesn't work": the user used `/oparties admin-mode` (parties); claims bypass is `/oclaims admin-mode`. One-switch fix dropped by the user.
- Claims admin mode, no restrictions (oclaims-admin): admin check first in `ChunkProtection.hasChunkAccess` (beats nonally mode, over-limit block, addon overrides); claim commands and `PlayerClaimActionRequestHandler` skip the party/server claiming-mode permission in admin mode. Limits/budgets already skipped via force path (verified).
- Act as player (online/offline): hub Admin page section "Act as" (admin-mode button, name box, Act as / Stop, current identity) running `/oclaims admin-mode` / `impersonate`.
- PvP (pvp-fix): duels override OPAC claim player protection (`ChunkProtection.onEntityInteraction`) and scoreboard friendly fire (`MixinPlayer.canHarmPlayer`), duelists only. New option `pvpOverridesServerProperty` (default true, `MixinServerPlayer` redirect of `isPvpAllowed`): switch and duels work with pvp=false in server.properties. The switch itself had no code bug.

## Checks
Both loaders build; gametests Fabric/NeoForge 218 each, FTB 252 each, save compat 4 each (lead, merged branch 142a0dce). Jars contain no gametest classes. Stale pre-1.6 run configs in the main checkout's test run dirs (run-boottest-ftb, NeoForge/runs/teamClaimsGameTest*) were deleted; they regenerate.

## Manual checklist (in-game, dedicated server)
- `/oclaims admin-mode` on: break/open/unclaim in another player's claim and a team claim.
- Hub Admin page: Act as an offline player, unclaim one of their chunks and claim a new one via the hub map and World Map; Stop.
- With pvp=false in server.properties: two players with /pvp on can fight; /pvp off protects; duel between party members inside a protected claim and between scoreboard-team members works.

## Model usage
Opus 72.7% (pvp-fix worker 36% — unclear bug, see decisions; lead 37% incl. a stopped first worker), Sonnet 27.3%. Over the 15% Opus guideline because the PvP bug was an unclear multi-hook bug.

## Limitations
Admin cannot unclaim anchor chunks with force (would leave stale anchors). Better Combat cleave uses its own ally logic (not changed). Not tested on the user's real server.
