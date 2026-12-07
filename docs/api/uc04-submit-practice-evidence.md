# UC-04 — Submit Practice Evidence API

**Owner:** Trần Nguyễn Minh Cường · **Reviewer:** Võ Nguyễn Ngọc Bích (pending)
**Authority:** FR-04; report pages 12–13; owner scope decisions.
[Plan](../../.agent/plans/uc04-submit-practice-evidence-plan.md) ·
[Trace](../traceability/uc04-submit-practice-evidence.md) ·
[Storage operations](../development/PRACTICE_MEDIA_STORAGE.md)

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

## Authorization and transport

All paths include the existing `/api` servlet context; controller mappings omit it.
Use the UC-01 Bearer access token. Both the security filter and the service facade check access.

| Capability | Allowed roles |
|---|---|
| `POST /practice/evidence`, `POST /practice/drafts`, `POST /practice/drafts/{id}/submit`, `PUT`/`DELETE /practice/drafts/{id}`, `GET /practice/drafts`, `GET /practice/history` | BARISTA (own records only) |
| `GET /practice/evidence/{id}/media` | BARISTA **owner**, scoped TRAINER, or MANAGER (legacy reviewer policy retained) |
| `GET /practice/pending`, `GET /practice/pending/{id}` | TRAINER, MANAGER |

ADMIN receives 403; anonymous receives 401. Credential/onboarding CSRF chains are unchanged;
bearer resource requests follow existing UC-01 semantics. Responses use the existing
`ApiResponse` / `ErrorResponse` envelopes. Persistence entities are never serialized.

## Endpoints

| Method | Path | Input | Success |
|---|---|---|---|
| POST | `/practice/evidence` | multipart: `programId`, `skillId`, `notes?`, `file` | 201 `PracticeEvidenceView` (`PENDING`) |
| POST | `/practice/drafts` | same multipart | 201 `PracticeEvidenceView` (`DRAFT`) |
| GET | `/practice/drafts` | — | 200 `PracticeEvidenceView[]`, own drafts, `updatedDate` DESC |
| PUT | `/practice/drafts/{id}` | multipart: `notes?`, `file?` | 200 `PracticeEvidenceView` |
| POST | `/practice/drafts/{id}/submit` | query: required `programId` (no body) | 200 `PracticeEvidenceView` (`DRAFT`→`PENDING`) |
| DELETE | `/practice/drafts/{id}` | — | 200 `ApiResponse<Void>`, `data: null` |
| GET | `/practice/history` | — | 200 own `PENDING`+`ASSESSED`, `submissionDate` DESC |
| GET | `/practice/evidence/{id}/media` | — | 200 binary (see below) |
| GET | `/practice/pending` | — | 200 `PendingEvidenceView[]`, `criteria: []` |
| GET | `/practice/pending/{id}` | — | 200 `PendingEvidenceView` with criteria |

**Removed:** the former JSON `POST /practice/submit` and its `PracticeEvidenceInput` DTO.
Legacy V11 URL rows remain readable through history/pending and render as external links.

### Multipart form fields

| Field | Kind | Requirement |
|---|---|---|
| `programId` | text | Required on create and query on final Draft submit; positive eligible ACTIVE self-assigned programme; not editable on a bound Draft |
| `skillId` | text | Required on create; positive; must exist. Omitted on draft update (skill is immutable) |
| `notes` | text | Optional; trimmed; blank → `null`; max 2000 characters |
| `file` | file part | Required on create; optional on draft update. `image/jpeg` or `video/mp4`, 1…52 428 800 bytes |

Sending a new `file` on draft update **replaces** the stored media; omitting it keeps the
existing file and updates notes only.

### Example upload

```http
POST /api/practice/evidence
Authorization: Bearer <access-token>
Content-Type: multipart/form-data; boundary=----X

------X
Content-Disposition: form-data; name="programId"

123
------X
Content-Disposition: form-data; name="skillId"

1
------X
Content-Disposition: form-data; name="notes"

My first real upload
------X
Content-Disposition: form-data; name="file"; filename="dose.jpg"
Content-Type: image/jpeg

<binary>
------X--
```

## Data contracts

### PracticeEvidenceView

`id`, `baristaId`, `skillId`, `skillName`, `fileUrl`, `mediaUrl`, `mediaType`,
`originalFilename`, `notes`, `status`, `submissionDate`, `updatedDate`, `participation`

### PendingEvidenceView

`id`, `baristaId`, `baristaName`, `skillId`, `skillName`, `fileUrl`, `mediaUrl`,
`mediaType`, `originalFilename`, `notes`, `submissionDate`, `criteria` (`CriterionView[]`), `participation`

`participation` is null for persisted unscoped legacy records, otherwise contains
`programId`, `programSkillId`, `enrollmentId`, `activationVersion` resolved by the backend.
These are output references; clients cannot supply the internal link/enrollment/activation fields.

- `mediaUrl` is **API-relative**: `/practice/evidence/{id}/media`. Clients prepend the
  API base and send the Bearer token; it is not a public URL.
- `fileUrl` is non-null only for legacy V11 URL rows; `mediaUrl` is non-null only for
  uploaded media. Exactly one is set.
- `originalFilename` is the **internal random storage key**, not the client filename.
  Client filenames are never trusted, stored or echoed. UI labels derive from `mediaType`.
- `status` ∈ `DRAFT`, `PENDING`, `ASSESSED`. `submissionDate` is `null` for drafts.

### Internal DTOs (not exposed over HTTP)

- `MediaUpload(String contentType, long size, InputStream content)`
- `EvidenceMedia(byte[] content, String contentType)`

### Observed history response (live local evidence, 2026-12-04)

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": 2, "baristaId": 2, "skillId": 1, "skillName": "Dosing",
      "fileUrl": null,
      "mediaUrl": "/practice/evidence/2/media",
      "mediaType": "image/jpeg",
      "originalFilename": "3aafa7b0-f9a2-43c1-b5fb-2384ee116817.jpg",
      "notes": "2nd", "status": "PENDING",
      "submissionDate": "2026-12-04T09:14:17.929024Z",
      "updatedDate": "2026-12-04T09:14:17.929024Z"
    }
  ],
  "timestamp": "2026-12-04T09:14:41.274830929Z"
}
```

## Media response

`GET /practice/evidence/{id}/media` returns raw bytes, **not** an envelope:

| Header | Value |
|---|---|
| `Content-Type` | stored `mediaType` (`image/jpeg` or `video/mp4`) |
| `Cache-Control` | `no-store` |
| `Content-Disposition` | `inline; filename="evidence-{id}.jpg"` or `.mp4` |

Observed locally: `200`, `Content-Type: video/mp4`, `Content-Length: 33867402`,
`Cache-Control: no-store`, `Content-Disposition: inline; filename="evidence-4.mp4"`.

No HTTP Range support: the client downloads the whole object and plays it from a blob URL.
See limits below.

## Errors

| Condition | HTTP | Code | Message |
|---|---:|---|---|
| Missing/empty file (report 5.1) | 400 | `MISSING_FILE` | Please select a file to upload. |
| Disallowed type, content/type mismatch, > 50 MB, Spring multipart limit (report 5.2) | 413 | `INVALID_MEDIA` | Invalid file type or file size exceeds the allowed limit. |
| Non-positive `skillId` | 400 | `VALIDATION_ERROR` | A positive skill ID is required. |
| Notes too long | 400 | `VALIDATION_ERROR` | Notes must contain at most 2000 characters. |
| Malformed multipart / missing param / non-numeric path or param | 400 | `VALIDATION_ERROR` | The request is invalid. |
| Unknown skill | 404 | `NOT_FOUND` | Skill was not found. |
| Draft not owned / not a draft | 404 | `NOT_FOUND` | Draft was not found. |
| Pending evidence missing or already assessed | 404 | `NOT_FOUND` | Evidence not found or already assessed. |
| Media row/key/file unavailable (UC-05 4.2) | 404 | `MEDIA_NOT_FOUND` | Media file could not be loaded. Please try again later or contact support. |
| Wrong role, or non-owner Barista reading another's media | 403 | `FORBIDDEN` | Access is denied. |
| Missing / expired / revoked bearer | 401 | `UNAUTHORIZED` | Authentication is required. |
| Storage write failure | 503 | `PRACTICE_STORAGE_UNAVAILABLE` | The evidence file could not be saved. Please try again. |
| Unexpected failure (e.g. database) | 500 | `INTERNAL_SERVER_ERROR` | An unexpected error occurred. |

`PracticeExceptionHandler` is a global advice with `@Order(-1)` so `PracticeFailure` and
multipart limits are translated **before** the catch-all handler; without this ordering a
413 surfaced as 500. A 500 still rolls the transaction back and removes the new file.

## Storage, validation and lifecycle

Private directory from `brewskill.practice.media.directory`
(`PRACTICE_MEDIA_DIRECTORY`); Compose mounts the named volume
`brewskill_practice_media_data` at `/var/lib/brewskill/practice-media`, owned by the
nonroot backend user.

1. Declared size and content type checked; type must be `image/jpeg` or `video/mp4`.
2. Bytes streamed to a temporary file in 64 KiB chunks with a running 50 MB cap;
   the first 16 bytes are captured.
3. Content validated: JPEG `FF D8 FF`; MP4 `ftyp` at offset 4 plus a major-brand allowlist
   (`isom`, `iso2`, `iso4`, `iso5`, `iso6`, `mp41`, `mp42`, `avc1`, `M4V `, `mmp4`, `dash`, `mp4v`).
4. Key = random UUID + `.jpg`/`.mp4`; atomic move into place (with non-atomic fallback).
5. Row saved in the same transaction. Rollback deletes the new file; commit deletes a
   replaced or deleted file. Notes-only draft edits register no cleanup.
6. Reads validate the key format and refuse symbolic links.

Limit chain: UI `accept` + type/size check → gateway `client_max_body_size 52m` on
`/api/practice/` only (other `/api/` stays 3 m) → Tomcat `max-swallow-size: 52MB` →
Spring `max-file-size: 50MB`, `max-request-size: 52MB`, `file-size-threshold: 0` →
storage cap → database `media_check`.

## Persistence

`V14__practice_evidence_media.sql` extends the applied, immutable V11–V13:
`file_url` and `submission_date` become nullable; adds `media_key VARCHAR(48)`,
`media_type VARCHAR(20)`, `media_size BIGINT`, `original_filename VARCHAR(255)`,
`updated_date TIMESTAMPTZ`; backfills `updated_date` from `submission_date`; adds
`practice_evidence_barista_status_idx (barista_id, status)`.

Immutable V14 declares four checks: `status_check` (DRAFT/PENDING/ASSESSED),
`source_check` (URL XOR media), `media_check` (type + 1…52 428 800 bytes + filename),
`submission_check` (non-draft requires `submission_date`).

Actual V13 clone → V14 → V15 verification confirms all four Practice checks exist.
TrainingMigrationTest covers fresh installation, retained V13 rows and retained V14
media Draft metadata. V15 reuses these media/source/status checks and excludes Drafts
from its partial progress index. Restrictive legacy parents remain unchanged. The
original applied Training14 is archived outside all Flyway locations; old review8094
must not use the new default chain. See the migration ledger and integration report.

## Downstream integration and limits

- UC-05 consumes `PracticeService` unchanged and renders `EvidenceMedia`; assessment sets
  `ASSESSED` and recalculates `analytics`, completing the UC-07 eligibility loop.
- **BR-01/BR-02** are enforced for scoped Training participation as described above; persisted legacy evidence retains its original authorized reviewer policy.
- Magic-byte validation is **not** full media decoding; a structurally valid but unplayable
  file can be accepted. No transcoding, thumbnails or antivirus scanning.
- Playback is whole-object blob download; **NFR-04 progressive/Range streaming is partial**.
- A crash between file write and commit, or a failed post-commit delete, can leave an
  unreachable orphan file (never public). No cleanup job exists.
- Single-node local volume: no object storage, replication or CDN. Backups are operational.
- Frontend CSP must allow `media-src 'self' blob:` for video and `img-src ... blob:` for
  images; both are set in `frontend/nginx.conf`.
