# pvp-fix report

## Step 1: repro gametests (before fix)
New tests in TeamClaimsPvpTestCases (+ Fabric/NeoForge wrappers): realDamageFollowsSwitch, duelOverridesClaimProtection,
duelOverridesScoreboardTeam. They go through the real `ServerPlayer.hurt` (vanilla checks, mixins, events) and OPAC's
attack check (`CommonEvents.onEntityAttack`), with the server's `pvp` allowed.
- Fabric runBootTest / NeoForge runTeamClaimsGameTest: realDamageFollowsSwitch passes; 2 fail on both loaders:
  duelOverridesClaimProtection ("expected the duel to pass the claim's attack check"),
  duelOverridesScoreboardTeam ("expected the duel to override the team's friendly fire for melee").

## Step 2-3: fix + verification (commits dacc9c3d tests, 1f58fe2f fix)
Root causes (duels): (1) OPAC claim protection (`ChunkProtection.onEntityInteraction`, used by the attack event,
the hurt hook, projectile impact and effects) ran with no duel exception, so a claim with playersByPlayers off blocked
duelists; (2) vanilla `Player.canHarmPlayer` (scoreboard team friendlyFire false) refuses damage in `ServerPlayer.hurt`
before any hurt hook, so no event could let a duel through.
Fixes: `PvpRules.isDuel(source, target)`; one `[Team Claims]` line at the top of `ChunkProtection.onEntityInteraction`
(duel pair -> not protected); `MixinPlayer` (common, both loaders) injects `canHarmPlayer` HEAD -> true for a duel pair.
Others stay protected (claim, team) — asserted in the tests.
PvP switch: real `hurt` path (melee + arrows, both ways) works on both loaders with the server's `pvp` allowed; no code bug found.
Changed: PvpRules.java, ChunkProtection.java, MixinPlayer.java, TeamClaimsPvpTestCases.java + 2 loader wrappers.
Evidence: `:Fabric:build :NeoForge:build` exit 0; runBootTest / runTeamClaimsGameTest "All 213 required tests passed";
FTB variants "All 247"; save compat Fabric/NeoForge "All 4".

## Open points
- server.properties `pvp=false` makes `ServerPlayer.canHarmPlayer` false for everybody: then `/pvp on` and duels do
  nothing. Left as the server-wide off switch (not overridden). Likely explanation for "PvP on/off doesn't work" on the
  owner's server — ask them to check `pvp=true`. Unverified (no access to their server files).
- FTB Teams 2101.1.12 has no ally-damage/PvP code (checked the jar), so nothing to override there.
- Better Combat (in the Nytheria pack) uses `isAlliedTo`/its own relations for cleave targets; not changed. In-game only.
- Not testable here: actual dedicated server with real clients; another mod's `/pvp` command clash (none found in the
  Nytheria client pack, server mod list unknown).
- No background tasks started.

## Task 2: override server.properties pvp=false (commit d6c10413, merged fix/admin-mode d3409f7b first)
- New server option `pvpOverridesServerProperty` (default true) in TeamClaimsServerConfig after pvpToggleAllowed.
- `MixinServerPlayer` (common): `@Redirect` of `isPvpAllowed()` inside `ServerPlayer.canHarmPlayer` ->
  `PvpRules.isServerPvpAllowed` (true when the option is on and Team Claims is active). `[Team Claims]` marked.
- Gametest `serverPvpPropertyOverride` (server pvp=false): option on -> PvP-on pair hurts (melee, arrow), PvP off and
  party member protected, duel works; option off -> nobody, duel included.
- README (Updating, PvP section bullet, 1.7.2 changelog) and ExportedJars/v1.7.2/CURSEFORGE.md (1.7.2 lines) updated.
- Evidence: build exit 0; runBootTest / runTeamClaimsGameTest "All 218 required tests passed"; FTB variants "All 252";
  save compat Fabric/NeoForge "All 4".
- Open: no lang keys added — the Admin config view names options by humanising the toml key ("Pvp overrides server
  property"); the other PvP options have no lang keys either. CURSEFORGE.md line 491 misses a newline before
  "New in 1.7.2:" (not mine, left). The option is read live, no restart needed.
