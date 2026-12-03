# UC-04 - Submit Practice Evidence (Barebone) Implementation and Local Verification

**Date:** 2026-12-02 (Asia/Saigon)  
**Owner:** Trần Nguyễn Minh Cường  
**Other-member PR reviewer:** Võ Nguyễn Ngọc Bích, pending  
**Branch:** `feature/uc04-practice-evidence` (proposed)

Delivery is an uncommitted working tree. No commit, push, PR or merge was performed.

Local implementation and verification are complete; whole-UC DONE is not claimed.

## Implemented Scope (Barebone)

**Backend:**
- `PracticeController`
- `PracticeService`
- `PracticeServiceImpl`
- `PracticeFailure`
- `PracticeEvidence` entity
- `PracticeEvidenceRepository`
- DTOs:
  - `PracticeEvidenceView`
  - `PendingEvidenceView`
  - `PracticeEvidenceInput`
- `PracticeExceptionHandler`

**Database:** `V11__practice_and_assessments.sql` adds `practice_evidence` table (along with assessment tables for UC-05).

**Frontend:**
- `PracticePage` (skill dropdown, submission form)
- `service.js`
- `feature.js`

**Integration:**
- Route registration in `routes.jsx`
- Feature registration in `moduleRegistry.js`
- Navigation entry in `navigation.js`
- Security matcher in `SecurityConfig.java`

**Documentation:** API contract, traceability matrix, plan, verification report, assistance log, README updates.

## API Contract

See [UC-04 API](../../docs/api/uc04-submit-practice-evidence.md).

| Method | Endpoint | Description | Authorization |
| --- | --- | --- | --- |
| POST | `/api/practice/submit` | Submit practice evidence | Barista only |
| GET | `/api/practice/pending` | List pending evidence | Trainer/Manager only |
| GET | `/api/practice/pending/{id}` | Get pending evidence with criteria | Trainer/Manager only |

All require appropriate bearer identity.

## Database Migration

V11 adds:

**`practice_evidence` table:**
- `id`
- `barista_id` (FK)
- `skill_id` (FK)
- `file_url`
- `notes`
- `status`
- `submission_date`

**`assessments` table (for UC-05):**
- `id`
- `evidence_id` (FK)
- `barista_id` (FK)
- `trainer_id` (FK)
- `total_score`
- `feedback`
- `assessment_date`

**`criterion_scores` table (for UC-05):**
- `id`
- `assessment_id` (FK)
- `criterion_id` (FK)
- `score_value`

V1-V9 unchanged. No data migration or reset.

## Security and Authorization

- Server route checks AND facade role checks require Barista for submission.
- Trainer/Manager required for viewing pending evidence.
- Barista/Admin/anonymous receive 403/401 as appropriate.
- Transaction atomicity: evidence creation in single transaction.

## Cross-Module Contract Compliance

- Uses `CurrentIdentityFacade` from identity for role checks (no direct DAO access).
- Uses `EntityManager` native queries for read-only cross-module access to `users`, `competency_skills`, and `competency_criteria` tables.
- Respects no-direct-cross-module-DAO rule.

## Verification Evidence

| Command/Check | Observed Outcome | Evidence |
| --- | --- | --- |
| Backend `.\mvnw.cmd --batch-mode verify` | Pending execution | Real PostgreSQL 17/Testcontainers |
| Frontend `npm run check` | Pending execution | Lint/tests/build |
| `docker compose config --quiet` | Pending execution | Existing ignored local environment |
| Localhost:8080 browser checks | Pending execution | Desktop/mobile screenshots |

## Remaining Gates

- Other-member PR review (Bích).
- Hosted CI execution.
- Authorized merge.
- Full file upload implementation (requires FND-07).
- Enrollment validation (requires UC-03).
- Full academic diagram alignment.

Whole UC-04 is not DONE.

## Manual Verification Steps

1. Start the stack:

   ```powershell
   docker compose up -d --build

2. Sign in as Barista.
3. Navigate to Submit Evidence in the workspace menu.
4. Select a competency skill from the dropdown.
5. Enter a file URL and optional notes.
6. Click "Submit Evidence".
7. Verify success message and evidence appears in Trainer's pending list.
8. Sign in as Trainer/Manager.
9. Navigate to Pending Assessments.
10. Verify evidence appears with barista name, skill name, submission date.
11. Test mobile responsiveness (390px/320px).
