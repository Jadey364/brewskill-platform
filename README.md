# BrewSkill

**Web-Based Barista Training & Competency Assessment Platform**

BrewSkill connects competency models, training programs, practice evidence, trainer
assessment, analytics, recommendations and certification for BARISTA, TRAINER and
MANAGER roles.

## Application foundation

The application opens to a role-specific workspace. Each role menu exposes its main
modules, with list, detail, form and overview shells using the shared design system.
Local fixtures are labelled sample data and are not saved.

The login route is a nonfunctional page shell. Workspace role selection is for
navigation only and does not enforce access control. Module services are explicit
unconnected interfaces. Authentication, business APIs, authorization, database
operations, media storage, scoring, eligibility and certificate generation remain
future work; no use case is considered implemented by these screens.

## Stack

- Java 17, Spring Boot 3.5.14, Maven Wrapper 3.9.16.
- Spring Web, Data JPA, Security, Validation; PostgreSQL 17 and Flyway.
- React 19, React Router 7, JavaScript/JSX, Vite 8.
- ESLint, Vitest, React Testing Library; JUnit 5, Mockito, ArchUnit, Spotless, JaCoCo.
- Docker Compose, Nginx and GitHub Actions.

## Run locally

For Docker, use Docker Desktop with Linux containers, Docker Compose v2.20+ and
PowerShell. From the repository root:

    .\scripts\Initialize-LocalEnvironment.ps1
    docker compose config --quiet
    docker compose -p brewskill up -d --build
    docker compose -p brewskill ps
    Invoke-RestMethod http://localhost:8080/api/health

Open http://localhost:8080. The app starts in the Barista workspace; use the
role selector to inspect Trainer and Manager menu structures. /login is only a
layout shell. Unknown routes show a workspace link. No /ui design showcase routes
are part of the application.

Stop the stack with docker compose -p brewskill down; the database volume is retained.

## Frontend development and checks

    cd frontend
    npm ci
    npm run dev
    npm run check

Vite serves at http://localhost:5173 and proxies /api to localhost:8085.
There are no business APIs connected to the module pages.

## Backend foundation

GET /api/health reports database readiness. Other unfinished backend paths remain
denied by default. PostgreSQL/Flyway contain no business schema or seed data.

## Architecture and design

The Java backend is a modular monolith. The React frontend uses app/ for routes,
layouts and workspace composition; features/ for owner-aligned modules; shared/
for technical contracts; and components/ui/ for reusable primitives.

The design system (docs/design/UI_DESIGN_SYSTEM.md) remains the UI contract. Read
requirements, module assignments, design alignment and agent instructions before
extending the foundation. The attached report's page-19 Class Diagram is conceptual;
the full-resolution Sequence Diagram and physical ERD remain unapproved/unavailable.

## Team responsibilities

Võ Nguyễn Ngọc Bích owns UC-01/02/03/08; Trần Nguyễn Minh Cường owns UC-04/05/06/07,
including recommendations under UC-06. Each member owns the full vertical slice and
receives review from the other member. GitHub identities remain unverified.
