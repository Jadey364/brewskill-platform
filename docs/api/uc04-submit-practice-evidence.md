# UC-04 - Submit Practice Evidence API (Barebone)

**Owner:** Trần Nguyễn Minh Cường  
**Reviewer:** Võ Nguyễn Ngọc Bích (pending)  
**Authority:** Owner UC-04 request, FR-04, report pages 12-13

[Implementation Plan](../../.agent/plans/uc04-submit-practice-evidence-plan.md)

This describes the implemented local contract; full academic sequence alignment is pending.

## Authorization and Transport

All paths below include the existing `/api` context. Use the UC-01 Bearer access token.

- Barista may submit evidence.
- Trainer/Manager may view pending evidence.
- ADMIN is denied; no ADMIN bypass is introduced.
- Both the security filter and service facade check access.
- Cookie credential/onboarding CSRF policies are unchanged.
- Anonymous unsafe requests without CSRF can be rejected with `403` before authentication.
- Authenticated bearer callers follow UC-01 resource policy.
- Responses use existing `ApiResponse`/`ErrorResponse` envelopes.
- Persistence entities are private.

## API Endpoints

| Method | Path | Input | Data / Success |
|---|---|---|---|
| POST | `/api/practice/submit` | `PracticeEvidenceInput` | `PracticeEvidenceView` / 201 |
| GET | `/api/practice/pending` | None | `PendingEvidenceView[]` / 200 |
| GET | `/api/practice/pending/{id}` | None | `PendingEvidenceView` / 200 |

## Data Contracts

### PracticeEvidenceInput

| Field | Requirement |
|---|---|
| `skillId` | Required |
| `fileUrl` | Required |
| `notes` | Optional |

### PracticeEvidenceView

- `id`
- `baristaId`
- `skillId`
- `fileUrl`
- `notes`
- `status`
- `submissionDate`

### PendingEvidenceView

- `id`
- `baristaId`
- `baristaName`
- `skillId`
- `skillName`
- `fileUrl`
- `notes`
- `submissionDate`
- `criteria` (list of `CriterionView`)

## Example Submission Request

```http
POST /api/practice/submit
Authorization: Bearer <access-token>
Content-Type: application/json
```

```json
{
  "skillId": 12345,
  "fileUrl": "https://example.com/practice-evidence",
  "notes": "Practice submission"
}
```

## Error Responses

| Condition | HTTP Status | Error Code |
|---|---:|---|
| Validation failure | 400 | `VALIDATION_ERROR` |
| Non-Barista submission | 403 | `FORBIDDEN` |
| Non-Trainer/Manager viewing | 403 | `FORBIDDEN` |
| Missing/expired bearer | 401 | `UNAUTHORIZED` |

## Persistence and Concurrency

- V11 adds the `practice_evidence` table.
- BIGINT IDs.
- Bounded fields.
- Restrictive parent foreign keys to `users(id)` and `competency_skills(id)` with `ON DELETE RESTRICT`.
- Indexed `barista_id` and `status`.
- V1-V9 are unchanged.
- No sample practice data is migrated.
- Evidence creation is atomic.
- Concurrent submissions are allowed (no uniqueness constraint).
- Status transitions (`PENDING` -> `ASSESSED`) are handled by the UC-05 assessment service.

## Required Downstream Integration

- UC-05 consumes pending evidence for assessment.
- File upload/storage (FND-07) is not implemented; current implementation uses URL references only.
- Enrollment validation (UC-03) is not enforced.
- Media validation (jpg/mp4/50MB limits) is not implemented.
- BR-01 enrollment validation remains pending.
- No consumer module was edited here.
