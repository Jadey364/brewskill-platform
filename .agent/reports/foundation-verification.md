# BrewSkill foundation verification — 2026-11-04

Target: `D:\HocTap\SE\brewskill-platform`. Independent Git repository on main,
all foundation files staged, no commits, inherited history or configured remote.
Evidence is from this uncommitted initialized working tree, not an invented SHA.

## Observed checks

| Check | Result |
|---|---|
| Java 17 / Maven 3.9.16 Enforcer | Passed |
| `backend\mvnw.cmd --batch-mode verify` in final project | BUILD SUCCESS; 10 tests, 0 failures/errors/skips |
| Maven compile, package, Spotless and JaCoCo | Passed; executable Boot JAR generated |
| Context startup | Passed with H2 and Flyway enabled; no business migrations |
| Health/security/connection/architecture checks | Passed |
| `npm ci` in final project | Passed using standard installed npm |
| `npm run lint` | Passed, zero warnings |
| `npm run test:run` | Passed, 2 files / 6 tests |
| `npm run build` | Passed, Vite 8.3.5 |
| `npm run dev` and HTTP request | Started, HTTP 200 and BrewSkill title verified; temporary dev process stopped |
| `docker compose config --quiet` | Passed with generated private local environment |
| `docker compose -p brewskill up -d --build` | Passed; Linux images built |
| `docker compose -p brewskill ps` | postgres, backend, frontend, gateway all running and healthy |
| Gateway GET `/api/health` | HTTP 200, success true, status UP, BrewSkill service name |
| Gateway frontend | HTTP 200; React page verified in browser |
| Gateway GET `/api/users` | HTTP 401; unfinished path denied |
| Frontend and gateway `nginx -t` | Passed |
| Backend container identity | Non-root brewskill uid 100 |
| PostgreSQL schema inspection | Only flyway_schema_history in public; no business tables |
| Browser smoke | Headless Edge; desktop 1440×960 and mobile 390×844; no overflow/page errors; unknown-route fallback and return-home navigation passed |
| Initializer preservation | Rerun left existing .env hash unchanged |
| PowerShell scripts | All parsed successfully |
| Secret exclusion | .env ignored and absent from tracked/staged files |
| Linux wrapper Git mode | 100755 |
| `git diff --cached --check` | Passed |
| Local Markdown links | Passed |
| Inherited domain/AI references | No matches in project text sources/configuration/scripts/docs; dependencies, generated output and binary report excluded |

## Scope and limitations

No UC-01–UC-08 implementation, final ERD, business migration, media storage or real
authentication/authorization policy is included. Flyway's no-migrations warning is
expected; startup and actual PostgreSQL readiness were verified.

The source report was inspected, including its embedded Class Diagram and design
hyperlinks. Full-resolution Class/Sequence sources could not be fetched; their content
alignment remains pending. See docs/design/README.md for observed conflicts.

GitHub Actions configuration is ready and its constituent local gates passed.
No hosted workflow was run because no remote/push was authorized. Linux wrapper
execution was exercised by the backend Docker build, and its executable mode is tracked.

Dependency audit: zero runtime findings, zero high/critical findings overall, six
moderate development-tooling findings in ESLint/minimatch. See
docs/development/DEPENDENCIES.md for versions and the unresolved advisory.

The Compose stack remains running for review at http://localhost:8080. Use
`docker compose -p brewskill down` to stop it while retaining the database volume.
Do not delete volumes or change existing database credentials as a reset shortcut.

## UI foundation follow-up

The UI design-system increment extends this baseline. Its current frontend counts,
responsive/browser checks and design documentation are recorded separately in
ui-design-system-verification.md. The initial 6-test frontend evidence above describes
the original technical scaffold; all eight business use cases remain planned.
