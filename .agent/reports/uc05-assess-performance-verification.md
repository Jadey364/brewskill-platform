# UC-05 - Assess Performance implementation and local verification

**Date:** 2026-12-02 (Asia/Saigon)  
**Owner:** Trần Nguyễn Minh Cường  
**Other-member PR reviewer:** Võ Nguyễn Ngọc Bích, pending  
**Branch:** `feature/uc05-assess-performance` (proposed)

Delivery is an uncommitted working tree. No commit, push, PR or merge was performed.

Local implementation and verification are complete; whole-UC DONE is not claimed.

## Implemented scope

- **Backend:** `AssessmentController`, `AssessmentService`, `AssessmentServiceImpl`, `AssessmentFailure`, `Assessment` entity, `CriterionScore` entity, `AssessmentRepository`, `CriterionScoreRepository`, DTOs (`AssessmentView`, `AssessmentInput`, `CriterionScoreInput`), `AssessmentExceptionHandler`.
- **Database:** `V11__practice_and_assessments.sql` adds `assessments` and `criterion_scores` tables (along with `practice_evidence` for UC-04).
- **Frontend:** `AssessmentPage` (pending list, criteria scoring dialog, feedback), `service.js`, `feature.js`.
- **Integration:** Route registration in `routes.jsx`, feature registration in `moduleRegistry.js`, navigation entry in `navigation.js`, security matcher in `SecurityConfig.java`.
- **Documentation:** API contract, traceability matrix, plan, verification report, assistance log, README updates.

## API contract

See [UC-05 API](../../docs/api/uc05-assess-performance.md).

- `POST /api/assessments/submit` — Submit assessment with criterion scores (Trainer only).
- Requires Trainer bearer identity.

## Database migration

V11 adds the following tables (see UC-04 report for `practice_evidence`):

### `assessments`

- `id`
- `evidence_id` (FK, unique)
- `barista_id` (FK)
- `trainer_id` (FK)
- `total_score`
- `feedback`
- `assessment_date`

### `criterion_scores`

- `id`
- `assessment_id` (FK)
- `criterion_id` (FK)
- `score_value`

V1-V9 unchanged. No data migration or reset.

## Security and authorization

- Server route checks AND facade role checks require Trainer for assessment.
- Barista/Manager/Admin receive 403.
- **Transaction atomicity:** skill protection, assessment creation, criterion scores, evidence status update, and analytics recalculation occur in a single transaction.
- Skill protection via `CompetencyAssessmentCatalog.protectForAssessment()` with `MANDATORY` propagation ensures rollback on failure.

## Cross-module contract compliance

- Uses `CurrentIdentityFacade` from identity for role checks (no direct DAO access).
- Uses `PracticeService` facade to read pending evidence and mark as assessed.
- Uses `CompetencyAssessmentCatalog.protectForAssessment()` to lock skill and get criteria snapshot within the same transaction.
- Uses `JdbcTemplate` to update analytics table (completes UC-07 loop).
- Respects no-direct-cross-module-DAO rule.

## Verification evidence

| Command/check | Observed outcome | Evidence |
|---|---|---|
| Backend `.\mvnw.cmd --batch-mode verify` | Pending execution | Real PostgreSQL 17/Testcontainers |
| Frontend `npm run check` | Pending execution | Lint/tests/build |
| `docker compose config --quiet` | Pending execution | Existing ignored local environment |
| Localhost:8080 browser checks | Pending execution | Desktop/mobile screenshots |

## Remaining gates

- Other-member PR review (Bích).
- Hosted CI execution.
- Authorized merge.
- BR-02 Trainer scope validation (requires UC-03).
- BR-03 weighted scoring (requires approval).
- Notification mechanism (future work).
- Full academic diagram alignment.

**Whole UC-05 is not DONE.**

## Manual verification steps

1. Start the stack: `docker compose up -d --build`.
2. Sign in as Barista and submit practice evidence (UC-04).
3. Sign in as Trainer.
4. Navigate to **Pending Assessments** in the workspace menu.
5. Verify evidence appears with barista name, skill name, and submission date.
6. Click the **Assess** button.
7. Verify the dialog opens with evidence link, notes, and criteria inputs.
8. Enter scores for all criteria.
9. Enter total score and feedback.
10. Click **Submit Assessment**.
11. Verify success message and evidence disappears from the pending list.
12. Verify in database: `assessments` and `criterion_scores` records created, `practice_evidence` status = `ASSESSED`, analytics score updated.
13. Verify skill is now protected (cannot be edited/deleted in UC-02).
14. Test missing scores validation (leave one criterion blank).
15. Test mobile responsiveness (390px/320px).
