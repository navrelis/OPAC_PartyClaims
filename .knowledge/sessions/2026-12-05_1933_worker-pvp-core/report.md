# pvp-core report

## T1 server core (done)
Commits: af0b1120 core, e66daee8 + 8b551d6d tests, 26daf1d0 lead review fixes, 829c19f1 NeoForge test recorder, final report commit.
Files: new `Common/.../teamclaims/pvp/` (PvpManager, PvpRules, PvpCommands, PvpSavedData), `common/packet/teamclaims/ClientboundPvpStatePacket`,
`client/teamclaims/pvp/ClientPvpState`; edited TeamClaimsCommon, TeamClaimsServerConfig, TeamClaimsClientData (reset), PacketRegister (id 114),
upstream hooks marked [Team Claims]: CommonEvents.onLivingHurt (block at top, combat record at final allowed path), ServerCore.canAddLivingEntityEffect,
MixinServerPlayer (inject HEAD of die -> duel end); lang en_us/de_de +40 keys each (gui.xaero_pac_team_claims_pvp_*); gametests TeamClaimsPvpTestCases (17) + wrappers.
Config (teamClaims section): pvpDefaultEnabled=true, pvpToggleAllowed=true, pvpToggleCombatCooldownSeconds=10 (0..3600), partyMemberDamage=false, duelRequestTimeoutSeconds=60 (1..3600).
Commands: /pvp, /pvp on|off|dismiss, /pvp set <player> on|off (level 2), /pvp duel <player>, /pvp duel accept|decline <player>, /pvp duel cancel.
Packet 114 ClientboundPvpStatePacket: pvpEnabled, toggleAllowed, cooldownSecondsLeft (0..3600), incoming List<PlayerRef(uuid,name)> (max 64), outgoing PlayerRef?, duelOpponent PlayerRef? (names max 32; strict decode).
ClientPvpState.INSTANCE: isKnown, isPvpEnabled, isToggleAllowed, getCooldownSecondsLeft (local countdown), getIncomingRequests, getOutgoingRequest, getDuelOpponent; reset on disconnect.
Data: overworld SavedData `opacteamclaims_pvp` (switch per UUID + reminder dismissed).
Evidence (worktree, after last code change):
- `gradlew.bat :Fabric:build :NeoForge:build` -> exit 0
- :Fabric:runBootTest -> All 210 required tests passed (was 193)
- :NeoForge:runTeamClaimsGameTest -> All 210 required tests passed (was 193)
- :Fabric:runBootTestFtb -> All 244 (was 227); :NeoForge:runTeamClaimsGameTestFtb -> All 244 (was 227)
- :Fabric:runSaveCompatTest -> All 4; :NeoForge:runSaveCompatGameTest -> All 4
(Fabric FTB and save compat ran before the last test-only commit 829c19f1, whose change is the test recorder only.)
Open points:
- Combat is recorded when CommonEvents.onLivingHurt lets the hit through, which can also be an isInvulnerableTo check or a hit then eaten by i-frames.
- Explosions are never attributed (not just TNT; end crystals too), except projectile-caused (fireworks). Lightning never.
- duel_end_party/server_stop messages ignore the second arg (who); placeholders equal en/de.
- Join reminder and state go to every player, also clients without the mod (as the admin flag packet does).
- README/CurseForge docs and test-count table in README not updated (out of scope).
- No background tasks left running.
