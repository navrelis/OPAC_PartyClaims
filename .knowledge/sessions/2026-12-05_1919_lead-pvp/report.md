# Lead report — v1.7.0 PvP switch + party duels (2026-12-05)

## Implemented (requirements 2026-12-05)
- PvP switch per player (persisted `opacteamclaims_pvp`): both must have PvP on; melee, owned projectiles/potions/clouds, tamed pets; harmful effects blocked, beneficial allowed; self/TNT/lightning never blocked. `/pvp`, `/pvp on|off`, admin `/pvp set`. Combat cooldown 10 s (only damage that passes claim protection counts).
- Party members can't hurt each other unless dueling (`partyMemberDamage`, default false). Duels: `/pvp duel <player>`, accept/decline (clickable), cancel; end on death (ServerPlayer.die mixin + tick fallback), logout, leaving party, cancel, server stop; requests expire (60 s).
- Join reminder with [Turn PvP off/on] and [Dismiss] (`/pvp dismiss`, persisted); hidden when toggling is disallowed.
- Server options: pvpDefaultEnabled, pvpToggleAllowed, pvpToggleCombatCooldownSeconds, partyMemberDamage, duelRequestTimeoutSeconds.
- Hub: PvP toggle on Overview (disabled + tooltip on cooldown / not allowed), duel status line; Party page per-member Duel / Cancel request / Accept / Decline / End duel. Packet 114 syncs state. en + de.
- Docs: README (Updating from 1.6.x, PvP section, commands, config, changelog), CURSEFORGE.md, version 1.7.0+opac.0.32.7.

## Workers
pvp-core (Sonnet, server; 2 corrections: death hook, combat recording), pvp-ui (Sonnet, UI + docs; 0 corrections). No Opus.

## Checks
- NeoForge 210/210, FTB 244/244, save compat 4/4 (lead run). Fabric 210/244/4 on identical code (b4186990) in the pvp-ui worktree; in the lead worktree Fabric boot crashed in fabric-resource-loader LanguageMixin — environment (shared loom cache locked by other projects' builds, isolated Gradle home broken), not code.
- Jars: no gametest classes, version correct, sha fabric aec8af3f, neoforge 8c84161d.

## Release
- GitHub: `feature/pvp` pushed (not merged into fabric-port/feature/color-picker).
- CurseForge 1704256, Release: NeoForge 10067543, Fabric 10067546 (slug-check override approved by user).
- NytheriaDevelopment: 1.6.1 jar -> `F:\Coding\NytheriaDevelopment\mods_backup\`, 1.7.0 Fabric jar in mods.

## Manual test checklist (two clients)
1. Join: reminder shows; [Dismiss] hides it next join; [Turn PvP off] works.
2. A off, B on: neither can hurt the other (sword, bow, splash poison, wolf).
3. Hit someone, then `/pvp off` within 10 s -> refused with seconds; hub button disabled with countdown.
4. Same party: no damage; challenge via Party page -> Accept -> damage works; death ends duel; End duel button ends it.
5. Hub labels in German and at GUI scale with 320x240.
6. `/pvp` command name: check no other mod in the 647-mod pack registers `/pvp`.

## Known limitations
- Mixing 1.6.x and 1.7.0 client/server untested (new packet 114).
- In-game look of the UI not verified (no screenshots).
- Lead worktree F:/wt/opac-pvp has a broken Fabric run environment; isolated Gradle home `F:\wt\gradle-home-opac` (~GBs) can be deleted.
