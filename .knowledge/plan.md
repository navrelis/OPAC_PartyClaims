# Plan — v1.7.2: admin mode fix + act as player

Status: open / in progress / in review / done. One Gradle invocation per checkout at a time.
(v1.7.0 plan: git history of this file.) Working branch `fix/admin-mode` (from adb6e101 = 1.7.1).

| # | Task | Definition of done | Depends | Model | Size | Files | Wave | Status |
|---|------|--------------------|---------|-------|------|-------|------|--------|
| 1 | Admin mode: one switch covers claims + parties (hub + both commands, hint message), "Act as player" (online/offline) in hub Admin page, no limits/budgets in claims admin mode, gametests, version 1.7.2 + changelog | builds both loaders; all gametest runs green + new admin tests; works on dedicated server | – | Sonnet | long | `Common/**/claims/command/**`, `Common/**/parties/command/**`, `Common/**/client/gui/hub/**`, `Common/**/teamclaims/**`, protection/limit code, lang, gametests, docs | 1 | in progress |
| 2 | Acceptance: all test runs, Nytheria instance, merge + push, report; CurseForge only after user OK | report.md | 1 | lead | – | – | 2 | open |
