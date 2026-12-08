# AGENTS.md

## Project shape

- `frontend/` is a static vanilla-JS app. There is no bundler, install step, or build: serve `frontend/HTML_Pagina/` and open `index.html`. `frontend/package.json` is a placeholder whose `test` script always fails; `frontend/index.js` is an unused `console.log` stub.
- `backend/` is a minimal Spring Boot 4 skeleton: Java 21, Maven wrapper. The only Java sources are `WorkTableApplication.java` and `controller/StatusController.java`. The previous model/repository/service/JDBC code and the legacy `backend/WorkTable/` archetype copy were deleted.
- No CI, lint, formatter, typecheck, or codegen is configured. Verification is backend tests plus a manual browser check.

## Commands (Windows)

```powershell
cd backend
.\mvnw.cmd test                                    # 1 test: contextLoads
.\mvnw.cmd spring-boot:run                         # http://localhost:8080
.\mvnw.cmd test -Dtest=WorkTableApplicationTests   # single test
```

- On Bash/macOS/Linux use `./mvnw` instead of `.\mvnw.cmd`.
- `.\mvnw.cmd test` passes (1 test: `contextLoads`); it does not exercise controllers.
- Frontend: `python -m http.server 8000` from `frontend/HTML_Pagina`, then open `http://localhost:8000`. Opening the HTML directly mostly works, but a server is safer.

## Backend endpoints

- `GET /teste` → `Spring Boot funcionando!`
- `GET /api/status` → `{"aplicacao":"WorkTable","status":"UP"}`

There is no database, persistence, or authentication configured. New dependencies should be added to `backend/pom.xml`; do not reintroduce the deleted JDBC/MySQL setup without an explicit request.

## Non-obvious constraints

- **Encoding:** sources are UTF-8 without BOM. Keep them that way: Maven fails on a UTF-16 `pom.xml`, and Windows PowerShell 5.1's `Out-File` writes UTF-16 by default; specify UTF-8 explicitly.
- **No frontend/backend integration:** the frontend uses no `fetch`/`localStorage` and loses all state on reload. The login form posts to `/login`, which does not exist; auth/Google/persistence are UI placeholders.
- **Frontend globals:** scripts are classic (not ES modules) and share global scope; order in `index.html` matters (`task-manager.js` -> `box-interactions.js` -> Flatpickr CDN -> `box-factory.js` -> ...). `box-factory.js` calls `criarTarefa` from `task-manager.js`, and `folder-manager.js` uses `ladoDir` from `box-interactions.js`. Flatpickr and fonts load from CDNs, so the date picker needs network access.
- **Task markup:** task rows come from `<template id="modeloTarefa">`; `task-manager.js` wires notes, dates, and the pomodoro/timer against that markup. Cloned rows duplicate IDs (e.g. `caixaDeTarefas`), so follow the existing convention and query from the task root (`li.querySelector(...)`), not `document.getElementById`.
- **Language:** UI strings and many identifiers are Portuguese (pt-BR). Keep new UI text Portuguese and follow the existing global-function style unless doing a deliberate refactor.
- **README:** useful overview but stale in places; trust `pom.xml`, scripts, and source over prose.
