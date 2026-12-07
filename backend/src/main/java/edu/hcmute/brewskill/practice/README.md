# Practice boundary

Practice evidence upload, drafts, history and authorized media access.
**Requirement mapping:** UC-04 (full) · **Owner:** Trần Nguyễn Minh Cường
**Status:** implemented and manually verified locally; automated suites, other-member
review, hosted CI and merge pending. Automated integrated verification now passes; older statements below are updated where applicable.

## Layers

```text
PracticeController (multipart HTTP, DTOs, binary media)
        ↓
PracticeService (public facade)
        ↓
PracticeServiceImpl (authorization, transactions, file lifecycle)
        ↓
PracticeEvidenceRepository / PracticeMediaStorage
        ↓
PostgreSQL 17 + private media volume
```

- `controller/PracticeController` — evidence/draft create, draft list/update/submit/delete,
  history, binary media, pending list/detail.
- `controller/PracticeExceptionHandler` — global `@Order(-1)` advice: `PracticeFailure`,
  413 for multipart limits, 400 for malformed requests. Ordering matters: without it a
  413 surfaced as the catch-all 500.
- `service/PracticeService` — public facade. **`listPendingEvidence`,
  `getPendingEvidenceWithCriteria`, `markAsAssessed` keep their signatures for UC-05.**
- `service/impl/PracticeServiceImpl` — Barista/reviewer/owner checks, skill existence,
  notes bounds, transaction synchronization for file cleanup.
- `service/PracticeFailure` — localized status/code/message failure.
- `config/PracticeMediaProperties` + `PracticeMediaConfiguration` — validated storage
  directory and its registration (module-local; the shared application class is untouched).
- `media/PracticeMediaStorage` — streamed write with a 50 MB cap, magic-byte validation,
  UUID keys, atomic move, symlink-refusing reads, best-effort removal.
- `dto/` — `PracticeEvidenceView`, `PendingEvidenceView` (public);
  `MediaUpload`, `EvidenceMedia` (internal). `PracticeEvidenceInput` was **removed** when
  JSON URL submission was replaced by authenticated upload.
- `entity/PracticeEvidence` — media metadata, `DRAFT`/`PENDING`/`ASSESSED` transitions,
  `updatedDate`.
- `dao/PracticeEvidenceRepository` — pending list, own drafts, own history.

## Cross-module contracts

- `CurrentIdentityFacade` (identity) for authoritative identity and singleton role.
- Read-only `EntityManager` native queries on `users`, `competency_skills`,
  `competency_criteria`. **No cross-module DAO/entity/ServiceImpl access.**
- Consumed by UC-05 assessment through the facade; UC-05 required no change.

## Database

`V11__practice_and_assessments.sql` (immutable) created the table.
`V14__practice_evidence_media.sql` adds media columns, `updated_date`, DRAFT support,
checks and `(barista_id, status)` index. Teammate `V10__training_programs.sql` (UC-03)
is applied first. V15 Training adds authoritative participation and progress after V14. Legacy URL rows stay readable without inferred Training association.

## Verification

`backend/src/test/.../practice/PracticeIntegrationTest` — 7 real-PostgreSQL tests with
`@AfterEach` child-first cleanup so referencing rows never break other test classes.
All7 original tests passed in the integrated306-test Maven verify; see the UC03 integration verification report.

## Documented gaps

BR-01/BR-02 are integrated through the public TrainingParticipationFacade; persisted legacy review remains unchanged. Remaining limits: no Range/progressive streaming;
magic-byte validation only (no transcode/thumbnail/antivirus); orphan-file window with no
cleanup job; single-node local volume; draft skill immutable; drafts unpaginated.

Contracts: `docs/api/uc04-submit-practice-evidence.md`.
Operations: `docs/development/PRACTICE_MEDIA_STORAGE.md`.
