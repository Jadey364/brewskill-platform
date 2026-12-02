# UC-05 - Assess Performance API

**Owner:** Trần Nguyễn Minh Cường  
**Reviewer:** Võ Nguyễn Ngọc Bích (pending)  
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

V10 adds the `assessments` and `criterion_scores` tables.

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
- BR-02 Trainer scope validation is not enforced (requires UC-03).
- BR-03 weighted scoring is not implemented (simple average used).
- Notification mechanism is not implemented.

No consumer module was edited here.
