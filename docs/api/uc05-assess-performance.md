# UC-05 - Assess Performance API

## Integrated PR7 contract — 2026-12-07 (current)

Baseline `41b2dd967bcbce61e5ce41ca787b843c69114c9e`, owner-authorized PR7/UC03
integration. The current default schema is V13 Competency → immutable V14 Practice
→ V15 Training. Earlier dated V14 Training reservations and URL-write examples are
historical and superseded by this integration. No applied SQL history is rewritten.

Practice keeps the upstream managed JPEG/MP4 multipart workflow, private media,
Draft editing/replacement/deletion, own History and shared EvidenceMedia viewer.
Every multipart create (`POST /api/practice/evidence`, `POST /api/practice/drafts`)
requires scalar `programId`, `skillId`, optional `notes` and a `file`. Missing,
noninteger or nonpositive programId returns400. Unknown/duplicated scalar fields,
including forged participation references, return400. Draft edit accepts only
notes/file. Final `POST /api/practice/drafts/{id}/submit?programId={id}` explicitly
requires a valid programme; there is no JSON URL submission endpoint or fallback.

TrainingParticipationFacade derives programme/link/enrollment/activation references
from backend data in the existing transaction. New Drafts require an eligible ACTIVE
self-assigned programme but do not freeze unsubmitted references. Final submission
rechecks lifecycle, current enrollment activation, Skill availability and responsible
Trainer eligibility, then protects historical associations. A bound Draft cannot
silently change programme or activation; stale participation returns409. Legacy
unscoped Drafts can bind only during an explicit eligible new submission, never by
migration/inference. Owners may edit/delete their Draft after closure; cannot submit it.

Locks follow Programme → Evidence. Reused NOWAIT row locks plus refresh/rechecks
protect lifecycle and Draft mutation/submit/delete/assessment races. Only PENDING and
ASSESSED evidence contributes to submitted progress. Valid evidence submitted while
ACTIVE stays assessable after COMPLETED/CANCELLED/ARCHIVED by the current authorized
Trainer; all other scope/reference/privacy checks still apply. Its assessment updates
progress without changing lifecycle or issuing a certificate. Persisted legacy submitted
evidence/assessments keep null participation, retain prior authorized assessment/media
access and never contribute to programme progress. Scoped Trainer media/pending reads
require Training scope; non-owner Barista media remains403, unrelated Trainer404.

Practice reuses Training's actual paged ACTIVE self catalogue, required Skills and
validated deep links, with an empty state when no eligible programme exists. Drafts/
History load only when their tab is selected. Auth/transport/UI/storage/scoring remain
the existing implementations. Details and evidence are recorded in the
[integration verification](../../.agent/reports/uc03-enhancements-verification.md).

## Owner-approved UC03 participation/progress integration — 2026-12-07

Assessment retains its existing request/scoring/criteria/analytics/certificate
behavior. For scoped evidence it now obtains the real pending record through
PracticeService.requireAssessmentEvidence: Training verifies current responsible
Trainer and immutable program/link/enrollment/activation references before the
evidence NOWAIT lock/refresh. Previously valid evidence remains assessable after
COMPLETED/CANCELLED/ARCHIVED without requiring its historical Barista to remain
login-eligible. Closed status never bypasses scope/reference checks. Legacy evidence
remains unassigned and retains the earlier assessment workflow; no inferred backfill.

The persisted Assessment captures the same immutable participation snapshot and
commits with existing evidence marking/scoring. Distinct completed association
projections implement Training's batch progress port from Assessment's own table.
No scores or private peer outcomes cross that progress boundary, no automatic
program transition/certificate issuance is added, and Trainer scope is rechecked.
Feature exception handlers precede the generic fallback so scope/validation errors
retain their real status rather than becoming generic500 responses.
[Current UC03 contracts](uc03-manage-training-programs.md),
[business rules](../requirements/business-rules/uc03-training-enhancements.md),
[authorization/plan](../../.agent/plans/uc03-manage-training-programs-plan.md).
Required Cuong review and official DoD remain separate gates.

**Owner:** Trần Nguyễn Minh Cường\
**Reviewer:** Võ Nguyễn Ngọc Bích (pending)\
**Authority:** Owner UC-05 request, FR-05, report pages 13-14

[Implementation Plan](../../.agent/plans/uc05-assess-performance-plan.md)

This describes the implemented local contract; full academic sequence alignment is pending.

## Authorization and Transport

All paths below include the existing `/api` context. Use the UC-01 Bearer access token.

- Only current, active, completed TRAINER identities may submit assessments.
- BARISTA, MANAGER, and ADMIN are denied; no ADMIN bypass is introduced.
- Both the security filter and service facade check access.
- Cookie credential/onboarding CSRF policies are unchanged.
- Anonymous unsafe requests without CSRF can be rejected with `403` before authentication.
- Authenticated bearer callers follow UC-01 resource policy.
- Responses use existing `ApiResponse`/`ErrorResponse` envelopes.
- Persistence entities are private.

## API Endpoint

| Method | Path | Input | Data / Success |
|---|---|---|---|
| POST | `/api/assessments/submit` | `AssessmentInput` | `AssessmentView` / 201 |

## Data Contracts

### AssessmentInput

| Field | Requirement |
|---|---|
| `evidenceId` | Required |
| `totalScore` | Required, 0.0-100.0 |
| `feedback` | Optional |
| `criterionScores` | Required list of `CriterionScoreInput` |

### CriterionScoreInput

| Field | Requirement |
|---|---|
| `criterionId` | Required |
| `scoreValue` | Required, 0.0-100.0 |

### AssessmentView

- `id`
- `evidenceId`
- `baristaId`
- `trainerId`
- `totalScore`
- `feedback`
- `assessmentDate`

## Example Assessment Request

```http
POST /api/assessments/submit
Authorization: Bearer <access-token>
Content-Type: application/json
```

```json
{
  "evidenceId": 1,
  "totalScore": 85.5,
  "feedback": "Good improvement on dose accuracy. Work on distribution consistency.",
  "criterionScores": [
    {
      "criterionId": 1,
      "scoreValue": 85.0
    },
    {
      "criterionId": 2,
      "scoreValue": 86.0
    }
  ]
}
```

## Error Responses

| Condition | HTTP Status | Error Code |
|---|---:|---|
| Validation failure | 400 | `VALIDATION_ERROR` |
| Missing scores | 400 | `MISSING_SCORES` |
| Evidence not found or already assessed | 404 | `NOT_FOUND` |
| Non-Trainer submission | 403 | `FORBIDDEN` |
| Missing/expired bearer | 401 | `UNAUTHORIZED` |

## Persistence and Concurrency

V11 adds the `assessments` and `criterion_scores` tables.

- BIGINT IDs.
- Bounded fields.
- Restrictive parent foreign keys to `practice_evidence(id)`, `users(id)`, and `competency_criteria(id)` with `ON DELETE RESTRICT`.
- `CASCADE` for `assessment_id` in `criterion_scores`.
- Indexed `barista_id` and `assessment_id`.
- V1-V9 are unchanged.
- No sample assessment data is migrated.

Assessment creation is atomic within a single transaction:

1. Lock skill via `CompetencyAssessmentCatalog.protectForAssessment()` (`MANDATORY` propagation).
2. Validate all criteria are scored.
3. Create assessment record.
4. Create criterion score records.
5. Mark evidence as `ASSESSED`.
6. Recalculate barista's average competency score in analytics table.

Rollback removes all records and the skill protection marker.

Concurrent assessments to the same evidence are prevented by a unique constraint on `evidence_id`.

## Cross-Module Contracts

- `CompetencyAssessmentCatalog.protectForAssessment(skillId)`: Locks skill and returns immutable snapshot with criteria. `MANDATORY` propagation ensures the same transaction.
- `PracticeService.getPendingEvidenceWithCriteria(id)`: Reads pending evidence with criteria.
- `PracticeService.markAsAssessed(id)`: Updates evidence status to `ASSESSED`.
- Analytics table update via `JdbcTemplate` (completes UC-07 eligibility loop).

## Required Downstream Integration

- UC-07 reads from analytics table for certification eligibility.
- BR-02 is enforced through the public Training facade for scoped records; persisted
  unscoped legacy evidence retains its original authorized reviewer workflow.
- BR-03 weighted scoring is not implemented (simple average used).
- Notification mechanism is not implemented.

No consumer module was edited here.
