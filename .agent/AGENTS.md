# BrewSkill development workflow

Authority: explicit owner instructions, approved requirements/design and recorded
decisions, then implementation evidence. Before feature implementation read the
[official assignments](../docs/TEAM_ASSIGNMENTS.md), `PROJECT_CONTEXT.md`, `TASKS.md`,
`DESIGN.md`, relevant rules, selected UC, Class/Sequence sources and current code.
The assignment document owns responsibility; it does not override product requirements.

## Ownership and coordination

- Võ Nguyễn Ngọc Bích: UC-01/02/03/08; backend identity/competency/training;
  frontend auth/users/competency/training; global UI/layout/routing and security coordination.
- Trần Nguyễn Minh Cường: UC-04/05/06/07; backend/frontend practice/assessment/analytics/
  recommendation/certification; media storage, deployment, CI and integration infrastructure.
- Each UC owner implements frontend, backend, migrations, unit/relevant integration tests,
  documentation and evidence. Do not split frontend/backend ownership or move recommendations
  outside UC-06 without an approved requirement.
- Never edit the other member's business module without explicit authorization from that
  member or the project owner. Record who authorized which paths/scope in the plan and PR.
  Prefer provider-owner changes for shared contracts; authorization does not replace review.
- Identify cross-module/consumer impacts before changing shared APIs/DTOs or configuration.
  Both members agree relevant contracts before dependent implementation. Shared POM/package/
  application config/router/CSS/API transport/Compose/migration changes need coordination
  and explicit other-member PR review. No direct cross-module DAO/entity/ServiceImpl access.

## Required feature workflow

1. Read approved requirements and UC specifications, including main, alternate and exception flows.
2. Examine Class/Sequence Diagrams; record inaccessible sources and unresolved conflicts.
3. Create a file-level plan in `.agent/plans` using the [feature template](templates/feature-plan.md)
   before coding. Record the official owner, other-member reviewer and cross-owner authorization.
4. Identify frontend, controller/DTO, facade, implementation/domain, DAO/entity/migration,
   shared contracts, test and documentation impacts; agree provider/consumer changes first.
5. Implement only approved scope on the UC feature branch. Follow the modular architecture
   and [UI Design System](../docs/design/UI_DESIGN_SYSTEM.md); no unrelated module modifications.
6. Add meaningful success, alternate, exception, boundary and authorization tests, including
   roles, account states, BR-01 enrollment, BR-02 Trainer scope and BR-03 scoring where relevant.
7. Run applicable Maven/npm/Compose and real integration checks, recording observed results.
   Mocked dependencies support preparation, not final BR/UC acceptance. Documentation-only
   work validates links, ownership/catalogue consistency, scope and evidence without claiming runtime acceptance.
8. Update traceability, API/design decisions, tests and verification evidence. Use the
   [Git workflow](../docs/development/GIT_WORKFLOW.md) and PR template; the other member reviews.
9. Mark a UC DONE only after the full [Definition of Done](../docs/TEAM_ASSIGNMENTS.md#definition-of-done-per-uc),
   including passing relevant CI, approval and a merged PR. Never infer completion from a folder.

## Architecture, migrations and evidence

Use feature packages and public service interfaces/facades. No controller-to-DAO/entity/
implementation coupling, business logic in UI/mappers, speculative entities or global entity buckets.
Public DTOs stay separate from persistence. Both members coordinate Flyway numbering.
**Never modify shared migration history after it has been applied to a shared environment.**
Use a new forward migration; never reset shared data to hide a migration conflict.

Roles remain BARISTA, TRAINER, MANAGER. Server-side role plus enrollment/assignment/
ownership checks protect private data. Foundation security denies unfinished endpoints;
UI navigation/role selection is not access control. Do not commit credentials, uploaded
evidence, dumps or private user data. Do not weaken tests or fabricate acceptance results.

The current local scaffold has no authorized remote/PR history. No branches, commits,
PRs, remotes, pushes or repository rules are created automatically by documentation work.
Never invent GitHub usernames: CODEOWNERS stays comment-only until identities and access
are verified. Explicitly request other-member review even for a sole-owner module.
Record substantive AI assistance, sources, review and rejected suggestions using the log
template; assistance is not product scope or implementation evidence.
