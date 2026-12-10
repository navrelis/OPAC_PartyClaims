# pvp-fix report

## Step 1: repro gametests (before fix)
New tests in TeamClaimsPvpTestCases (+ Fabric/NeoForge wrappers): realDamageFollowsSwitch, duelOverridesClaimProtection,
duelOverridesScoreboardTeam. They go through the real `ServerPlayer.hurt` (vanilla checks, mixins, events) and OPAC's
attack check (`CommonEvents.onEntityAttack`), with the server's `pvp` allowed.
- Fabric runBootTest / NeoForge runTeamClaimsGameTest: realDamageFollowsSwitch passes; 2 fail on both loaders:
  duelOverridesClaimProtection ("expected the duel to pass the claim's attack check"),
  duelOverridesScoreboardTeam ("expected the duel to override the team's friendly fire for melee").
