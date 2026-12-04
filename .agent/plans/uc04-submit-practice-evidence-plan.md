# UC-04 — Submit Practice Evidence

**Tasks:** UC04-P / UC04-I: IN_REVIEW · UC04-V: IN_PROGRESS
**Date:** 2026-12-04 (Asia/Saigon)
**Owner:** Trần Nguyễn Minh Cường (complete vertical slice)
**Other-member reviewer:** Võ Nguyễn Ngọc Bích — implementation review pending
**Branch:** current working branch; record the actual name with `git branch --show-current`
in the PR. This plan claims no commit, push, PR or merge.
**Supersedes:** the earlier barebone (URL-reference) UC-04 plan. Historical barebone
evidence is retained in git history; this document describes the current scope.

## Approved sources and scope

Authority: owner's full UC-04 implementation request; FR-04; report pages 12–13
(main, alternate and exception flows); conceptual Class Diagram page 18
(`PracticeEvidence`, evidence states PENDING/ASSESSED); BR-01; NFR-01/03/04;
`docs/design/UI_DESIGN_SYSTEM.md`. Full-resolution external Class/Sequence sources
remain unavailable — the design below is an implementation design, not recovered UML.
The original academic PDF/UML is unchanged.

### Owner decisions recorded for this task

| Decision | Choice | Consequence |
|---|---|---|
| BR-01 / UC-03 dependency | Keep **skill-based** submission; do not build training programs | Report main-flow steps 1–2 ("My Training Programs" → program skills) are ADAPTED to a competency-skill dropdown. BR-01 enrollment validation stays a documented UC-03 gap, to be mediated when UC-03 lands |
| Migration numbering | **V12** forward migration | V11 is applied and immutable. Teammate's `V10__training_programs.sql` (UC-03, Bích) is applied before V11/V12 |
| Storage approach | Simplest sure-fire option = existing **avatar pattern** | Private local volume, random UUID keys, authenticated reads, transaction rollback/commit cleanup. No external object storage, CDN or media service |

### Implemented functions

- Barista uploads a real **JPG or MP4 ≤ 50 MB** for a selected competency skill.
- Evidence is stored privately and marked `PENDING`; success notice matches the report.
- **Drafts:** save, edit notes, replace media, submit later, delete with confirmation.
- **Submission history:** own `PENDING` / `ASSESSED` rows with authenticated media preview.
- **Trainer/Manager review:** pending list, pending detail with criteria, and authenticated
  inline image/video inside the UC-05 assessment dialog.
- Exceptions: missing file, invalid type, oversize, content/type mismatch, missing skill,
  foreign draft, unavailable media, wrong role, anonymous.

### Explicit exclusions

BR-01 enrollment validation (UC-03); BR-02 Trainer assignment scope (UC-03);
program/task navigation; HTTP Range/progressive video streaming (NFR-04 partial);
media transcoding, thumbnailing or full decode validation; antivirus scanning;
orphan-file cleanup job; object storage/CDN; draft pagination; editing a draft's skill.

## Ownership and affected files

| Path / layer | Owner | Change | Authorization / review |
|---|---|---|---|
| `backend/.../practice/{controller,dao,dto,entity,service,service/impl}` | Cường | Rewrite for multipart upload, drafts, history, media | Owner UC-04 request; Bích review pending |
| `backend/.../practice/config/PracticeMediaProperties.java`, `PracticeMediaConfiguration.java` | Cường | New validated storage settings + properties registration | Module-local; no shared config edit |
| `backend/.../practice/media/PracticeMediaStorage.java` | Cường | New private storage adapter (FND-07 scope) | Owner storage decision; Bích review pending |
| `backend/.../db/migration/V12__practice_evidence_media.sql` | Cường | New forward migration | V11 immutable; V10 (Bích) applied first; numbering coordinated |
| `backend/.../common/config/SecurityConfig.java` | Shared / Cường | Replace `/practice/**` catch-all with per-method role matchers | Owner-approved shared security scope; Bích review pending |
| `backend/src/main/resources/application.yml` | Shared / Cường | Enable multipart, 50 MB/52 MB limits, Tomcat swallow, media directory | Coordinated shared config; Bích review pending |
| `backend/Dockerfile`, `docker-compose.yml`, `deployment/nginx/default.conf`, `frontend/nginx.conf`, `.env.example`, `scripts/Start-Backend.ps1` | Cường (deployment/infra) | Persistent media volume, nonroot directory, 52 m gateway limit, `media-src` CSP, env mapping | Cường owns infra per TEAM_ASSIGNMENTS; Bích reviews |
| `frontend/src/features/practice/{PracticePage.jsx,service.js,EvidenceMedia.jsx,README.md}` | Cường | Upload form + tabs, FormData service, authenticated blob media | Owner UC-04 request |
| `frontend/src/features/assessment/AssessmentPage.jsx` | Cường (UC-05, same owner) | Render `EvidenceMedia` instead of external link | Same-owner consumer change |
| `frontend/src/app/routes.test.jsx` | Shared / Cường | Replace obsolete URL-form route test with upload/draft assertions | Necessary regression update; Bích reviews |
| `backend/src/test/.../practice/PracticeIntegrationTest.java`, `application-test.yml` | Cường | 7 real-PostgreSQL tests + test media directory | No other module's tests weakened |
| `docs/{api,traceability,testing,development}`, `.agent/{plans,reports,TASKS,DESIGN,PROJECT_CONTEXT}`, module READMEs, root README | Cường | Full documentation set | Documentation preparation permitted |

**Removed:** `backend/.../practice/dto/PracticeEvidenceInput.java` (JSON URL submission DTO).
**Unchanged and relied upon:** `V11__practice_and_assessments.sql`, teammate `V10`,
`AssessmentServiceImpl`, `CompetencyAssessmentCatalog`, `httpClient.js`, UI primitives,
`routes.jsx`, `navigation.js`, `moduleRegistry.js` (practice route already registered).

No other member's business module was edited.

## Cross-module agreement

| Provider | Consumer | Contract | Status |
|---|---|---|---|
| Bích / identity (`CurrentIdentityFacade`) | Cường / practice | `requireCurrentIdentity()` → authoritative singleton role + userId; 401 when absent/stale | Existing approved contract, unchanged |
| Bích / competency (UC-02) | Cường / practice | Read-only skill catalog `GET /competency/skills`; `EntityManager` native reads of `competency_skills`, `competency_criteria`, `users` | Existing; no direct cross-module DAO/entity access |
| Cường / practice (`PracticeService`) | Cường / assessment (UC-05) | `listPendingEvidence()`, `getPendingEvidenceWithCriteria(id)`, `markAsAssessed(id)` | **Signatures preserved**; UC-05 required no change |
| Cường / practice media | Cường / assessment UI | `mediaUrl` = API-relative `/practice/evidence/{id}/media`; shared `EvidenceMedia` component | Same-owner integration |

Mock-only preparation: **none**. All flows use real PostgreSQL, real files and the real gateway.

## Security and data

- Server matchers **and** service checks: Barista for upload/drafts/history; owner Barista
  or Trainer/Manager for media; Trainer/Manager for pending. ADMIN denied business access.
- Draft access is owner-scoped and returns 404 (not 403) for foreign IDs, so existence
  is not disclosed.
- Media is never public: no static path, random keys only, symlink read refused,
  `Cache-Control: no-store`, client filename never stored or echoed.
- Validation at four layers: UI accept/type/size → gateway 52 m → Spring 50 MB/52 MB →
  storage magic-byte + streamed byte cap → DB `media_check`.
- Transaction atomicity: file written before row; rollback deletes the new file;
  commit deletes replaced/deleted files. Notes-only draft edit registers **no** cleanup.
- Migration: V12 extends immutable V11 (nullable legacy `file_url`/`submission_date`,
  media columns, `updated_date`, DRAFT status, checks, composite index). Legacy URL rows
  remain readable and reviewable. No data reset, no history rewrite.

## Verification, traceability and completion

Required: real-PostgreSQL success/alternate/exception/ownership/rollback tests; frontend
lint/tests/build; Compose validation; live gateway upload/draft/review/assessment flow;
mobile and keyboard evidence; screenshots.

Actual observed results, not-run checks and open items are recorded in
[verification](../reports/uc04-submit-practice-evidence-verification.md).
Requirement→code→test mapping and the acceptance checklist are in
[traceability](../../docs/traceability/uc04-submit-practice-evidence.md).
Contract: [API](../../docs/api/uc04-submit-practice-evidence.md).
Operations: [media storage guide](../../docs/development/PRACTICE_MEDIA_STORAGE.md).

**Remaining DoD gates:** automated suite execution, notes-length check, API denial matrix,
mobile/keyboard evidence, screenshots, constraint reconciliation, other-member PR review,
hosted CI, authorized merge. **Whole UC-04 is not DONE.**
