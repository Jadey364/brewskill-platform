# UC-04 — changed-file inventory

**Base:** the working tree at the start of the full UC-04 task (barebone UC-04 + UC-05 +
UC-07 already present, teammate `V10__training_programs.sql` applied).
**Status:** working-tree changes; no commit/index mutation claimed here.
No other member's business module was edited. V11 and teammate V10 are unchanged.

## Backend — added

| Path | Purpose |
|---|---|
| `backend/src/main/java/edu/hcmute/brewskill/practice/config/PracticeMediaProperties.java` | Validated `brewskill.practice.media.directory` record |
| `.../practice/config/PracticeMediaConfiguration.java` | `@EnableConfigurationProperties` registration (module-local; shared application class untouched) |
| `.../practice/media/PracticeMediaStorage.java` | Private storage: streamed write, 50 MB cap, magic-byte validation, UUID keys, atomic move, read/remove |
| `.../practice/dto/MediaUpload.java` | Internal upload DTO (type, size, stream) |
| `.../practice/dto/EvidenceMedia.java` | Internal media DTO (bytes, type) |
| `backend/src/main/resources/db/migration/V12__practice_evidence_media.sql` | Forward migration: media columns, DRAFT, checks, composite index |
| `backend/src/test/java/edu/hcmute/brewskill/practice/PracticeIntegrationTest.java` | 7 real-PostgreSQL tests + `@AfterEach` cross-class cleanup |

## Backend — rewritten

| Path | Change |
|---|---|
| `.../practice/controller/PracticeController.java` | Multipart evidence/drafts, draft submit/delete, history, binary media, pending list/detail |
| `.../practice/controller/PracticeExceptionHandler.java` | Global `@Order(-1)` advice: `PracticeFailure`, 413 multipart limit, 400 request errors |
| `.../practice/dao/PracticeEvidenceRepository.java` | Added own-draft and own-history finders |
| `.../practice/dto/PracticeEvidenceView.java` | 12 fields incl. `skillName`, `mediaUrl`, `mediaType`, `originalFilename`, `updatedDate` |
| `.../practice/dto/PendingEvidenceView.java` | 12 fields incl. media metadata + criteria |
| `.../practice/entity/PracticeEvidence.java` | Media fields, `updateDraft`, `submitDraft`, `markAsAssessed`, `updatedDate` |
| `.../practice/service/PracticeService.java` | 11 methods; **UC-05 consumer signatures preserved** |
| `.../practice/service/impl/PracticeServiceImpl.java` | Upload/draft/history/media orchestration, owner-scoped drafts, transaction cleanup |
| `.../common/config/SecurityConfig.java` | Per-method practice matchers replace the `/practice/**` catch-all |
| `backend/src/main/resources/application.yml` | Multipart enabled 50 MB/52 MB, threshold 0, Tomcat swallow 52 MB, media directory |
| `backend/src/test/resources/application-test.yml` | `target/test-practice-media` |
| `backend/Dockerfile` | Creates/chowns `/var/lib/brewskill/practice-media` alongside avatars |
| `.../practice/README.md` | Full module boundary documentation |
| `backend/src/main/resources/db/migration/README.md` | V10 note + V11/V12 sections |

## Backend — removed

| Path | Reason |
|---|---|
| `.../practice/dto/PracticeEvidenceInput.java` | JSON URL submission replaced by authenticated multipart upload |

Previously removed in the barebone slice and still absent:
`frontend/src/features/practice/fixtures.js`.

## Frontend — added

| Path | Purpose |
|---|---|
| `frontend/src/features/practice/EvidenceMedia.jsx` | Authenticated blob fetch + object-URL lifecycle; image/video render; legacy URL fallback; shared with assessment |

## Frontend — rewritten

| Path | Change |
|---|---|
| `frontend/src/features/practice/PracticePage.jsx` | File input + New Submission / Drafts / History tabs, edit-draft mode, delete confirmation, media dialog |
| `frontend/src/features/practice/service.js` | FormData transport for all write endpoints |
| `frontend/src/features/practice/README.md` | Full module documentation |
| `frontend/src/features/assessment/AssessmentPage.jsx` | Renders `EvidenceMedia` instead of an external link (same owner, UC-05) |
| `frontend/src/app/routes.test.jsx` | Obsolete URL-form test replaced by upload/draft form assertions |
| `frontend/nginx.conf` | CSP adds `media-src 'self' blob:` |

## Infrastructure

| Path | Change |
|---|---|
| `docker-compose.yml` | `PRACTICE_MEDIA_DIRECTORY`, `brewskill_practice_media_data` volume + mount |
| `deployment/nginx/default.conf` | `/api/practice/` location: `client_max_body_size 52m`, 120 s send/read timeouts |
| `.env.example` | `PRACTICE_MEDIA_DIRECTORY=../private-assets/practice-media` |
| `scripts/Start-Backend.ps1` | Env-mapping regex includes `PRACTICE_` |

## Documentation

| Change | Path |
|---|---|
| Rewritten | `.agent/plans/uc04-submit-practice-evidence-plan.md` |
| Rewritten | `.agent/reports/uc04-submit-practice-evidence-verification.md` |
| Rewritten | `.agent/reports/uc04-submit-practice-evidence-changes.md` |
| Rewritten | `.agent/reports/uc04-submit-practice-evidence-ai-assistance.md` |
| Rewritten | `docs/api/uc04-submit-practice-evidence.md` |
| Rewritten | `docs/traceability/uc04-submit-practice-evidence.md` |
| Rewritten | `docs/testing/uc04-submit-practice-evidence-manual.md` |
| **Added** | `docs/development/PRACTICE_MEDIA_STORAGE.md` |
| Section update | `.agent/TASKS.md` (FND-07, UC-04 rows) |
| Section update | `.agent/DESIGN.md` (UC-04 section) |
| Section update | `.agent/PROJECT_CONTEXT.md` (UC-04 paragraph) |
| Section update | `docs/api/README.md`, `docs/traceability/README.md` (FR-04 row) |
| Section update | `docs/requirements/use-cases/README.md` (status column + table repair) |
| Section update | `README.md` (Application foundation, Frontend development) |

## Unchanged and relied upon

`V11__practice_and_assessments.sql`; teammate `V10__training_programs.sql`;
`AssessmentServiceImpl` and all UC-05 classes; `CompetencyAssessmentCatalog` / UC-02;
`CurrentIdentityFacade`; `shared/api/httpClient.js`; all `components/ui` primitives;
`app/routes.jsx`, `app/workspace/navigation.js`, `features/moduleRegistry.js`;
`CompetencyIntegrationTest` and `AuthenticationIntegrationTest` (their earlier CI
adjustments are retained, not re-edited here).

## Excluded from delivery

Ignored `.env`, `private-assets/` keys, uploaded media, `backend/target/`,
`frontend/dist/`, `node_modules/`, `work/` logs and local test accounts.
No credentials, tokens or private user data appear in any deliverable.
