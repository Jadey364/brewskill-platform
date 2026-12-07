# BrewSkill

**Web-Based Barista Training & Competency Assessment Platform**

BrewSkill connects competency models, training programs, practice evidence, trainer
assessment, analytics, recommendations and certification for BARISTA, TRAINER and
MANAGER roles, with a separate ADMIN role for system access.

## Application foundation

After sign-in, the application opens to the confirmed role-specific workspace. Each role menu exposes its main
modules, with list, detail, form and overview shells using the shared design system.
Local fixtures are labelled sample data and are not saved.

UC-02 now provides real competency group/skill/criteria CRUD for Trainer and
Manager, with PostgreSQL persistence and the approved two-column Competency
Models layout. UC-04 provides full practice evidence submission for Barista — secure JPG/MP4
upload up to 50 MB with drafts and submission history — and authenticated
pending-evidence media review for Trainer/Manager, with PostgreSQL persistence
. UC-05 provides real Trainer assessment with criteria scoring, skill protection, and
analytics recalculation, with PostgreSQL persistence. UC-07 provides real certification
eligibility checks and issuance for Trainer and Manager, with PostgreSQL persistence
and the approved two-tab Certifications layout, now using real analytics data from UC-05.
Other business modules remain fixture previews.

UC-01 Slice 1 provides username/email password login, short-lived JWTs, current
identity/account/version checks, protected navigation and development-only ADMIN
provisioning. Full UC-01 remains incomplete: rotating refresh, Remember Me/server logout,
live Google verification and acceptance/review remain pending. UC-03 training programs
currently have schema (V10) only; UC-06 provides real scoped competency analytics, skill
gaps and computed training recommendations (read-side; review pending). Practice media
uses a private local volume with whole-object playback (no progressive streaming);
weighted scoring and Trainer-scope rules await their use cases.
The current owner-approved [authentication revision](docs/api/uc01-authentication.md)
adds role-free Sign Up with optional email, one-time single-role onboarding, ADMIN
approval for MANAGER and real Spring Google OIDC integration. Custom email verification
is removed by forward V4. Saved approved roles are reused on later sign-ins.
[Current evidence](.agent/reports/uc01-single-role-verification.md)
distinguishes local/provider-simulated tests from unverified live Google.

## Stack

- Java 17, Spring Boot 3.5.14, Maven Wrapper 3.9.16.
- Spring Web, Data JPA, Security, Validation; PostgreSQL 17 and Flyway.
- React 19, React Router 7, JavaScript/JSX, Vite 8.
- ESLint, Vitest, React Testing Library; JUnit 5, Mockito, ArchUnit, Spotless, JaCoCo.
- Docker Compose, Nginx and GitHub Actions.

## Run locally

UC01 account-security enhancement now adds rotating refresh/Remember Me/backend
logout and optional OTP-verified email/recovery to the existing identity foundation.
See the [current contract](docs/api/uc01-account-security.md),
[verification](.agent/reports/uc01-account-enhancement-verification.md) and
[Mailpit/Gmail SMTP setup](docs/development/UC01_ACCOUNT_SECURITY.md). This supersedes
the older access-only deferrals above; whole-UC review/CI/merge remains separate.
The approved local inbox is localhost:8025 under explicit Compose profile dev-mail;
the application stays localhost:8080 and SMTP has no published host port.

For Docker, use Docker Desktop with Linux containers, Docker Compose v2.20+ and
PowerShell 7.2+ for key provisioning. From the repository root:

    .\scripts\Initialize-LocalEnvironment.ps1
    .\scripts\Initialize-Authentication.ps1
    docker compose config --quiet
    docker compose -p brewskill up -d --build
    docker compose -p brewskill ps
    Invoke-RestMethod http://localhost:8080/api/health

Open http://localhost:8080. The app starts at /login. Add the AUTH_* entries from
.env.example to existing ignored .env files, and follow the provisioning guide for
an initial development ADMIN (bootstrap defaults disabled). Signing keys are required.
Each completed account has exactly one approved role. No role-switch controls exist; editing a URL never grants a role. No /ui
design showcase routes are part of the application. The isolated review stack for
this task uses port 18080; an older running stack at 8080 was preserved.

Stop the stack with docker compose -p brewskill down; the database volume is retained.

## Frontend development and checks

    cd frontend
    npm ci
    npm run dev
    npm run check

Vite serves at http://localhost:5173 and proxies /api to localhost:8085.
Competency Models (UC-02), Practice Evidence (UC-04), Assessment (UC-05) and Certifications
(UC-07) use real protected APIs and PostgreSQL persistence. UC-04 uploads JPG/MP4 up to
50 MB with drafts and history, and its media component is shared with the Trainer
assessment dialog. Other business module pages remain fixture previews. See the
[UC-02 API](docs/api/uc02-competency-models.md),
[UC-04 API](docs/api/uc04-submit-practice-evidence.md),
[UC-05 API](docs/api/uc05-assess-performance.md),
[UC-07 API](docs/api/uc07-manage-certifications.md) and
[practice media storage operations](docs/development/PRACTICE_MEDIA_STORAGE.md).

## Backend foundation

GET /api/health reports database readiness. Other unfinished backend paths remain
denied by default. Identity uses immutable V1-V3 and forward V4 onboarding migration;
existing data and legacy grants are preserved. Tests use PostgreSQL Testcontainers
and require Docker; no H2 migration acceptance is claimed.

## Architecture and design

The Java backend is a modular monolith. The React frontend uses app/ for routes,
layouts and workspace composition; features/ for owner-aligned modules; shared/
for technical contracts; and components/ui/ for reusable primitives.

The design system (docs/design/UI_DESIGN_SYSTEM.md) remains the UI contract. Read
requirements, module assignments, design alignment and agent instructions before
extending the foundation. The attached report's PDF-page-18 Class Diagram is conceptual;
the full-resolution Sequence Diagram and physical ERD remain unapproved/unavailable.

## Team responsibilities

Võ Nguyễn Ngọc Bích owns UC-01/02/03/08; Trần Nguyễn Minh Cường owns UC-04/05/06/07,
including recommendations under UC-06. Each member owns the full vertical slice and
receives review from the other member. GitHub identities remain unverified.
