# Plan — v1.7.0: PvP switch + party duels

Status: open / in progress / in review / done. One Gradle invocation per checkout at a time.
(v1.5.0 plan: git history of this file.) Working branch `feature/pvp` (from af5c93d9 = 1.6.1), lead checkout `F:/wt/opac-pvp`.

| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| 1 | Server core: per-player PvP switch (persisted, cooldown, config), party-member damage block, duels (challenge/accept/decline/cancel, end rules), damage hook both loaders, `/pvp` commands, join reminder with [Turn off] / [Dismiss], state packet to client, lang en+de, gametests | builds both loaders; all gametest runs green + new PvP tests; spec edge cases covered | – | Sonnet | long | `Common/**/teamclaims/pvp/**`, loader damage hooks, config, lang, gametests | 1 | done (merged eb18c56c; 210/210, FTB 244/244, savecompat 4/4 both loaders) |
| 2 | Client UI: PvP toggle in hub (Overview/Settings), duel buttons per member on the Party/Team page, incoming/outgoing/active duel display; actions via `/pvp` commands | builds; gametests green; no raw lang keys; layout fits 320x240 | 1 | Sonnet | long | `Common/**/client/gui/hub/**`, lang | 2 | done (58e5f78d accepted; 210/210 both loaders; merges with T3) |
| 3 | Release 1.7.0: version, README, changelog, CURSEFORGE.md, jars to ExportedJars/v1.7.0 | docs match behaviour; clean build; jars | 1, 2 | Sonnet | short | docs, gradle.properties | 3 | in progress (pvp-ui) |
| 4 | Acceptance: all test runs, Nytheria instance (old jar to backup), CurseForge Release both loaders, merge + push, report | report.md | 3 | lead | – | – | 4 | open |
