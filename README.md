# BrewSkill

**Web-Based Barista Training & Competency Assessment Platform**

BrewSkill prepares a competency-based training cycle for **BARISTA**, **TRAINER**,
and **MANAGER**: define competencies → create training programs → practice →
submit evidence → assess performance → calculate competency scores → analyze
skill gaps → recommend training → certification.

**Current status:** runnable technical foundation only. UC-01 through UC-08 are
planned; login, business authorization, business APIs, media storage, scoring,
recommendations and certification are not implemented.

## Stack

- Java 17, Spring Boot 3.5.14, Maven Wrapper 3.9.16.
- Spring Web, Data JPA, Security, Validation; PostgreSQL 17 and Flyway.
- React 19, React Router 7, JavaScript/JSX, Vite 8.
- ESLint, Vitest, React Testing Library; JUnit 5, Mockito, ArchUnit, Spotless, JaCoCo.
- Docker Compose, Nginx and GitHub Actions. Exact npm versions are locked in
  `frontend/package-lock.json`; Maven versions are managed by the Boot parent.

## Architecture and structure

Modular monolith: **Controller → Service interface/facade → ServiceImpl →
Domain/DAO → PostgreSQL**. Business modules own their internals. Shared technical
infrastructure lives in `common`; no business classes or schema are scaffolded.

```text
.agent/           Project context, design, rules, plans, templates and evidence
.github/          CI, issue and pull-request templates
backend/          Spring Boot application and Maven Wrapper
frontend/         React application, feature boundaries and shared infrastructure
docs/             Requirements, design, architecture, traceability, API and setup
deployment/nginx/ Single-origin gateway
scripts/          Safe environment initialization, native backend and verification
```

## Prerequisites

For Docker: Git, Docker Desktop using Linux containers, Docker Compose v2.20+,
and PowerShell. For native development: **JDK 17** (`JAVA_HOME` must name its
installation), **Node.js 22.12+ on the 22 line, or Node.js 24+**, and npm.
Node 22 is used in CI and Docker. See [Vite's Node requirements](https://vite.dev/guide/).

## Local installation and Docker startup

From a local checkout, open PowerShell in the repository root:

```powershell
.\scripts\Initialize-LocalEnvironment.ps1
docker compose config --quiet
docker compose -p brewskill up -d --build
docker compose -p brewskill ps
Invoke-RestMethod http://localhost:8080/api/health
```

Open **http://localhost:8080**. The gateway forwards frontend routes to the static
frontend and `/api/` to the backend. All four services have health checks.
PostgreSQL uses a project-scoped persistent volume. Stop with
`docker compose -p brewskill down`; the database volume is retained.

## Environment configuration

`.env.example` lists all optional local port/name settings and a blank required
database password. The initialization script creates ignored `.env`, generates
a random password only if missing, and preserves existing values. No JWT secret
or provider credentials are needed. Never commit `.env` or expose its values.

| Setting | Default |
|---|---|
| Database / user | `brewskill` / `brewskill` |
| PostgreSQL loopback port | `5440` |
| Backend loopback port | `8085` |
| Gateway loopback port | `8080` |
| Browser API prefix | `/api` |

Credentials can be overridden through the same environment variables. Ports
were chosen to avoid typical reference-project ports; adjust `.env` for other
local applications. Update the Vite proxy if changing the native backend port.

## Native development

If the full Compose stack is running, stop it with `docker compose -p brewskill down` before starting native services. The database volume is retained.

```powershell
.\scripts\Initialize-LocalEnvironment.ps1
docker compose -p brewskill up -d postgres
.\scripts\Start-Backend.ps1
# In a second terminal:
cd frontend
npm ci
npm run dev
```

Open **http://localhost:5173**; Vite forwards `/api` to `localhost:8085`.
Native Spring does not implicitly read root `.env`; the backend script maps its
database settings to process environment variables. [Detailed setup](docs/development/SETUP.md).

## Testing and CI

```powershell
cd backend
.\mvnw.cmd --batch-mode verify
# Formatting corrections, when needed: .\mvnw.cmd spotless:apply
cd ..\frontend
npm ci
npm run lint
npm run test:run
npm run build
cd ..
docker compose config --quiet
# All local gates: .\scripts\Verify.ps1
```

Linux uses `./mvnw`; its executable Git mode is tracked. `verify` resolves
dependencies, compiles, runs tests, checks formatting and writes JaCoCo coverage.
Tests use H2 only in the test profile, with Flyway enabled; Docker smoke checks
exercise PostgreSQL 17. H2 tests do not prove PostgreSQL schema compatibility.

GitHub Actions has independent backend, frontend and Compose validation jobs.
No repository remote is configured by initialization; hosted CI starts after an
authorized push. [Testing details](docs/testing/README.md).

## Foundation contract and next work

`GET /api/health` returns a success envelope when database connectivity is healthy
and HTTP 503 when unavailable. All other backend paths are denied, including for
authenticated test users. Login providers are disabled; CSRF remains enabled.
This baseline is an extension point, not the final role/assignment policy.

PostgreSQL and Flyway start without business tables; Flyway maintains its own
history table. No speculative migration or seed data is included.

Read [requirements](docs/requirements/README.md), [architecture](docs/architecture/README.md),
[design alignment](docs/design/README.md), [traceability](docs/traceability/README.md),
and [agent instructions](AGENTS.md) before implementing a feature. The source
report is included; its embedded Class Diagram was inspected. Full-resolution
Class and Sequence sources still require access and alignment. Start by resolving
the UC-01 identity/session design against those artifacts.

## UI design system

The implemented shared foundation is documented in [UI_DESIGN_SYSTEM.md](docs/design/UI_DESIGN_SYSTEM.md).
Preview the public component library at **http://localhost:8080/ui** and the responsive
workspace at **http://localhost:8080/ui/dashboard**. These contain demonstration content;
business use cases remain planned. Future features must use the shared tokens/layouts
and components unless an explicit design change is approved.

## Team responsibilities

Read the [official team assignments](docs/TEAM_ASSIGNMENTS.md), [actionable tasks](.agent/TASKS.md)
and [Git workflow](docs/development/GIT_WORKFLOW.md) before feature implementation.
Võ Nguyễn Ngọc Bích owns UC-01/02/03/08; Trần Nguyễn Minh Cường owns UC-04/05/06/07,
including recommendations under UC-06. Each owns the complete vertical slice and
receives review from the other member. GitHub usernames remain unverified; CODEOWNERS
is comment-only until verified activation. All business UCs remain planned.
