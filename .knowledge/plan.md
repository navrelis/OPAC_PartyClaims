# Plan — v1.7.2: admin mode fix + act as player

Status: open / in progress / in review / done. One Gradle invocation per checkout at a time.
(v1.7.0 plan: git history of this file.) Working branch `fix/admin-mode` (from adb6e101 = 1.7.1).

| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| 1 | Extend /oclaims admin: "Act as player" (online/offline) in hub Admin page, no limits/budgets in claims admin mode, gametests, version 1.7.2 + changelog | builds both loaders; all gametest runs green + new admin tests; works on dedicated server | – | Sonnet | long | `Common/**/claims/command/**`, `Common/**/parties/command/**`, `Common/**/client/gui/hub/**`, `Common/**/teamclaims/**`, protection/limit code, lang, gametests, docs | 1 | done (merged dddb10b0; 214/248/4 both loaders) |
| 3 | PvP fix: /pvp on/off has no effect on the server; duel must override friendly fire (OPAC claim player protection, vanilla/FTB team friendly fire, party block) | gametests reproduce + pass both loaders | – | Opus | long | `Common/**/teamclaims/pvp/**`, `CommonEvents.java`, damage mixins, gametests | 1 | done (merged e628b5da; 217/251/4 both loaders) |
| 4 | PvP mod overrides server.properties pvp=false (config, default on) | gametests both loaders | 3 | Opus (pvp-fix reuse) | short | PvP config, `MixinServerPlayer`/new mixin, lang, docs, gametests | 2 | done (merged 142a0dce) |
| 2 | Acceptance: all test runs, Nytheria instance, merge + push, report; CurseForge only after user OK | report.md | 1 | lead | – | – | 2 | done (pushed; CurseForge NeoForge 10199082, Fabric 10218436) |
