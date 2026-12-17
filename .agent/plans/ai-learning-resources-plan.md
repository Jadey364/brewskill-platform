# UC-03 AI Learning Resources feature plan

Task: AI Learning Resources A–F / IN_REVIEW / 2026-12-17

Responsible member: Võ Nguyễn Ngọc Bích. Required other-member reviewer: Trần Nguyễn Minh Cường. Feature branch: `feature/ai-learning-resources`, based on fetched `origin/main` at `9bc2307`. Local commits only.

## Approved sources and scope

The approved task attachment extends UC-03 theory materials with an independent resource library, asynchronous PDF-to-lesson, narration and question generation, exact-version reviews, program reuse approvals, and Barista theory learning. It supersedes the historical EN02 restriction on online theory lessons and quizzes for this feature. Report page 11 establishes Trainer/Manager program ownership and page 18 supplies the conceptual TrainingProgram, User and Skill links. The linked full Class and Sequence sources were inaccessible. The [feature design](../../docs/design/ai-learning-resources.md) supplies the new flows. Practical evidence, assessment, scoring, analytics and certification stay in their existing modules.

## Ownership and affected files

| Path or layer | Primary owner | Planned change | Authorization and review |
|---|---|---|---|
| `backend/src/main/java/edu/hcmute/brewskill/training/{controller,service,dao,domain,dto,storage,config}` | Bích | Staff library, version audit, program usage, Barista theory, PDF generation and private assets | Approved A–F, Cường review |
| `frontend/src/features/training/` | Bích | Staff library and editor, program usage and Barista learning | Approved A–F, Cường review |
| `backend/src/main/resources/db/migration/V18__ai_learning_resources.sql` | Bích | Add learning resource, usage, review, task and learner data | V18 explicitly authorized 2026-12-17 after fetch and all-ref inspection showed V1–V17 |
| `common/config/SecurityConfig.java`, `frontend/src/app/{routes.jsx,workspace/navigation.js}` | Bích | Add scoped learning endpoints and staff navigation | Shared scope explicitly confirmed 2026-12-17, Cường review |
| `backend/src/main/resources/application.yml`, `backend/pom.xml`, `backend/Dockerfile`, `docker-compose.yml` | Bích coordinates with Cường | Only required settings, binaries, private persistent storage and dependencies | Shared scope explicitly confirmed 2026-12-17, Cường review |
| Module tests, this plan, feature design, traceability and evidence | Bích | Validate and document the implemented slice | Cường review |

## Cross-module agreement

Reuse the existing Identity current actor/eligible account and Competency Training Skill facades, along with Training's program/assignment/enrollment persistence. Training's existing competency usage read adds a learning resource count for Bích's Competency deletion guard. Program counts and archive policy stay separate. Training's existing Identity role-dependency reader protects responsible Trainer assignments. No Cường-owned business module changes. Additive endpoint and routing changes use the current authenticated transport. V1–V17 remain immutable. Recheck open PRs and migration reservations before an authorized merge.

## Security and data

Staff get published or approved library content for reuse. Only the responsible Trainer and authorized Managers can read and edit private drafts. The service checks account role, Trainer program assignment and current self-enrollment on every relevant request, including media and quiz requests. Content and usage audits are independent. Resource and program locks serialize stale writes. Provider credentials remain server-side. The source upload and all media are private, and learner quiz reads project out answers until server grading.

## Verification, traceability and completion

The [verification report](../reports/ai-learning-resources-verification.md) lists executed Maven, npm, Compose, migration, gateway, browser and live Gemini checks. Cường review, hosted CI and an authorized merged PR remain required for DONE.

## Gemini provider update

The owner approved native Gemini Free Tier generation on this branch. Bích owns the provider adapter, worker error handling and focused tests in Training. The previously authorized shared scope covers provider defaults in application configuration, Compose and the environment example. Cường reviews the update. Existing browser, endpoint, persistence and review contracts are used without a new migration or dependency. Verification uses local fixtures for failure cases and a short original barista PDF for the live provider and media flow. Work stays in the working tree for the owner's review.

The Gemini follow-up adds allowlisted attempt and worker diagnostics in Training before reproducing the reported failure on the existing localhost stack. Bích owns the adapter, worker and regression tests. Cường reviews the integration. The diagnosis determines any subsequent request, retry or grounding change. Verification uses the original stored demo source, authenticated Trainer endpoints and the current schema.

## Local narration follow-up

Use an offline A/B comparison of the stored Espresso V6 narration to select the delivery runtime. Bích owns narration and media tests. The existing authorization covers backend image and configuration changes, with Cường review. Reuse the render-only queue, short-lived job workspace and versioned media storage. Verify CPU inference, measured audio and cue timing, browser playback, and draft approval controls without making a Gemini request.
