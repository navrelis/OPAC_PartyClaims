# Worker pvp-ui — report

## Task 1 (2026-12-05): hub UI for the PvP switch and party duels

Changed files:
- `Common/.../client/gui/hub/PvpHubLogic.java` (new): duel action per member row, duel status line, `/pvp` command senders (names checked with `PartyRules.isSafePlayerName`).
- `Common/.../client/gui/hub/OverviewTabScreen.java`: "PvP: On/Off" button in the right column below "About party" (after a section gap); duel status line under it.
- `Common/.../client/gui/party/PartyRow.java`, `PartyEntryList.java`, `PartyScreen.java`: duel slot left of the rank column in member rows; duel status line in the Party page header (2nd line, yellow).
- `lang/en_us.json`, `lang/de_de.json`: 23 new keys appended at the end (same order, same `%s`), JSON parsed OK, no BOM.

Controls:
- Overview toggle: hidden until `ClientPvpState.isKnown()`; click sends `/pvp on|off`. Disabled with tooltip `gui.xaero_pac_team_claims_pvp_toggle_not_allowed` or `..._pvp_cooldown` (seconds update every tick). Label "PvP: On" red / "Off" green.
- Party member rows (online, not self, safe name): Duel -> `/pvp duel <name>`; disabled with tooltip while in a duel or with another outgoing request. Cancel request / End duel -> `/pvp duel cancel`. Accept / Decline -> `/pvp duel accept|decline <name>`. Cancel/End/Answer also shown when the member is offline (state from server).
- Status line: "Dueling X" > "Challenged X" > "Duel request from X, Y" (one, by priority).
- Refresh: no listener needed; both screens already recompute every tick (Party rows by `equals`, header lines size in the layout key -> rebuild; Overview `updateWidgets` per tick).

Keys: `gui.xaero_pac_hub_pvp_{toggle,on,off,toggle_on_tooltip,toggle_off_tooltip,status_dueling,status_challenged,status_request_from}`,
`gui.xaero_pac_party_screen_duel{,_tooltip,_blocked_tooltip,_cancel_request,_cancel_request_short,_cancel_request_tooltip,_accept,_accept_short,_accept_tooltip,_decline,_decline_short,_decline_tooltip,_end,_end_short,_end_tooltip}`.

Evidence:
- `gradlew.bat :Fabric:build :NeoForge:build` -> exit 0.
- `:Fabric:runBootTest` -> All 210 required tests passed; `:NeoForge:runTeamClaimsGameTest` -> All 210 required tests passed (code commit 58e5f78d).
- Lead refresh remark: no change needed, Overview `tick()` -> `updateWidgets()` -> `updatePvpButton()`; Party `tick()` -> `refreshRows()` (DuelAction in `PartyRow.Member`, compared by `equals`) and header lines per tick.
- Background test task finished, none left running.

Open points / not verified:
- Not checked visually (no game run, no game lock taken). Layout by arithmetic: at 240 high the Overview PvP button sits at y 167-187 (with anchor button), back button at contentBottom-20; status line only drawn if it fits above the back button.
- Narrow rows: when full duel labels would leave < 48 px for the name, short labels are used ("Cancel", "End", ✔/✘; tooltips keep the full text). ✔/✘ rendering not seen.
- A member literally named "accept", "decline" or "cancel" would collide with the `/pvp duel` literals (server command shape; not changed).

## Task 2 (2026-12-05): release docs 1.7.0
- Merged `feature/pvp` (f1af1ed7; .knowledge only, no code).
- `gradle.properties`: `version=1.7.0+opac.0.32.7`.
- `README.md`: "Updating from 1.6.x" at the top, new "PvP switch and party duels" (before "Hub (P)"), PvP lines on the Overview page and the Party screen, 7 `/pvp` rows in "Commands" (+ `/pvp` unavailable while `enabled=false`), 5 PvP options in "Server config", test counts 210/210/244/244 (save compat 4 unchanged), changelog 1.7.0.
- `ExportedJars/v1.7.0/CURSEFORGE.md`: copied from 1.6.1. Changes: title, file names, release-type line, changelog (1.7.0 only), "Updating from 1.6.x", "PvP switch and party duels", Overview/Party page lines, `/pvp` command rows, feature bullet, "Upgrading from 1.6.x", 5 rows in the server owners table. Summary, categories and credits are unchanged.
- Facts come from PvpRules/PvpManager/PvpCommands, the TeamClaimsServerConfig comments and the pvp-core report. Network: PacketConstants unchanged since 1.6.1 (7001), PacketRegister +packet 114.
- `gradlew.bat clean :Fabric:build :NeoForge:build` -> exit 0. The jars are copied with their release names (build output is `open-parties-and-claims-<loader>-1.21.1-1.7.0+opac.0.32.7.jar`): fabric sha256 aec8af3fa9dc947f..., neoforge 8c84161d12cd07ea... (gitignored).
- Open points: whether 1.6.x and 1.7.0 can be mixed was not tested (the docs say so). Gametests were not re-run after the version bump (code unchanged since the 210/210 runs). The README now has mixed CRLF; the whole file was rewritten with CRLF, as it was before.
