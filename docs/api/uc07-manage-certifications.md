# UC-07 - Manage Certifications API

## PR7/UC03 regression — 2026-12-07

On integrated main41b2dd9, the existing Assessment writer still recalculates the stored
analytics AVG(total_score); eligibility uses the unchanged80 threshold. Real API
verification covers legacy null-reference assessment, scoped media assessment,
eligibility, below-threshold rejection, Barista403 and explicit Manager issuance.
Assessment/100% Training progress never issues a certificate or closes a programme.
No certification production implementation was changed by PR7 or this integration.
Full UC06 analytics/recommendation UI/API is absent from this merged baseline; no new
UC06 contract is invented. See the [integration evidence](../../.agent/reports/uc03-enhancements-verification.md).

Owner: Trần Nguyễn Minh Cường; reviewer: Võ Nguyễn Ngọc Bích (pending).

Authority: owner UC-07 request, FR-07, report pages 15-16.

Plan: [UC-07 Manage Certifications Plan](../../.agent/plans/uc07-manage-certifications-plan.md).

This describes the implemented local contract; full academic sequence alignment is pending.

## Authorization and transport

All paths below include the existing `/api` context. Use the UC-01 Bearer access token.

Only current, active, completed TRAINER or MANAGER identities may manage certifications. BARISTA and ADMIN are denied; no ADMIN bypass is introduced.

Both the security filter and service facade check access. Cookie credential/onboarding CSRF policies are unchanged.

Anonymous unsafe requests without CSRF can be rejected 403 before authentication; authenticated bearer callers follow UC-01 resource policy.

Responses use existing ApiResponse/ErrorResponse envelopes; persistence entities are private.

## API endpoints

| Method | Path | Input | Data / success |
|---|---|---|---|
| GET | `/api/certificates/eligible` | None | `EligibleBaristaView[]` / 200 |
| GET | `/api/certificates` | None | `CertificateView[]` / 200 |
| POST | `/api/certificates/issue` | `IssueCertificateRequest` | `CertificateView` / 201 |

### EligibleBaristaView

- `userId`
- `fullName`
- `email`
- `competencyScore`

### CertificateView

- `id`
- `baristaId`
- `baristaName`
- `baristaEmail`
- `issuedById`
- `issuedByName`
- `issueDate`
- `comments`

### IssueCertificateRequest

- `baristaId` (required)
- `comments` (optional, max 2000)

### Example issuance request

```json
{
  "baristaId": 5,
  "comments": "Excellent espresso extraction skills."
}
```

## Error responses

| Condition | HTTP status | Error code | Message |
|---|---|---|---|
| Validation failure | 400 | `VALIDATION_ERROR` | Validation error |
| Barista is not eligible | 400 | `NOT_ELIGIBLE` | This Barista has not yet met the required competency thresholds for certification. |
| Non-Trainer/Manager identity | 403 | `FORBIDDEN` | Access denied |
| Missing or expired bearer token | 401 | `UNAUTHORIZED` | Authentication is required. |

## Persistence and concurrency

V9 adds `certificates` and placeholder `analytics` tables.

- BIGINT IDs
- Bounded fields
- Restrictive parent FKs to `users(id) ON DELETE RESTRICT`
- Indexed `barista_id`

V1-V8 are unchanged.

No sample certification or fake analytics data is migrated.

Eligibility check and certificate insert occur in one atomic transaction.

Concurrent issuance to the same barista is allowed (no uniqueness constraint on `barista_id`); each issuance creates a new certificate record.

## Required downstream integration

UC-05/UC-06 will populate the `analytics` table with real competency scores.

The certification threshold (currently hardcoded at 80.0 in `CertificateServiceImpl`) should be externalized to `application.yml` once UC-06 defines target thresholds.

No consumer module was edited here.

BR-03 weights, conversion, aggregation, rounding, targets and thresholds remain unapproved and are not invented.

The placeholder `analytics.competency_score` represents a simplified single-value eligibility check, not a full weighted competency calculation.

---

# UC-07 Implementation Trace

Sources: owner UC-07 request; FR-07; report pages 15-16 (main, alternate, exception flows); conceptual Class Diagram page 18 (Certificate entity); sequence diagram (UC-07 tab).

Full external Class/Sequence sources remain unavailable; the following maps implementation responsibilities, not fabricated academic diagram messages.

## Requirement and code traceability

| Requirement / flow | Design and code | Verification |
|---|---|---|
| Main flow: View eligible baristas | `CertificateController.listEligibleBaristas` -> `CertificateService.listEligibleBaristas` -> `JdbcTemplate` query on `analytics` + `users` | Pending integration test |
| Main flow: Issue certificate | `CertificateController.issue` -> `CertificateService.issueCertificate` -> eligibility check + `Certificate` save | Pending integration test |
| Alternate flow: View issued certificates | `CertificateController.list` -> `CertificateService.listCertificates` -> `CertificateRepository.findAllViews` | Pending integration test |
| Exception: Barista not eligible | `CertificateServiceImpl` throws `CertificateFailure(400, "NOT_ELIGIBLE")` | Pending integration test |
| Authorization: Trainer/Manager only | `CurrentIdentityFacade.requireCurrentIdentity` + service role check + `SecurityConfig` | Pending security test |
| UI: Two-tab layout | `CertificationsPage` with Eligible Baristas and Issued Certificates tabs | Pending UI test |
| UI: Issue dialog | `Dialog` component with confirmation and comments field | Pending UI test |
| Database: V9 migration | `V9__certifications.sql` adds `certificates` + placeholder `analytics` | Pending migration test |

## Sequence diagram alignment

| Sequence step | Lifeline | Code | Status |
|---|---|---|---|
| Manager opens Certifications | Frontend | `CertificationsPage` `useEffect` -> `service.listEligibleBaristas` | MATCH |
| Frontend calls GET /eligible | `CertificateController` | `@GetMapping("/eligible")` | MATCH |
| Controller calls service | `CertificateService` | `listEligibleBaristas()` | MATCH |
| Service checks authorization | `CurrentIdentityFacade` | `requireCurrentIdentity` + role check | MATCH |
| Service queries analytics | `JdbcTemplate` | `SELECT ... FROM analytics WHERE competency_score >= 80.0` | MATCH |
| Service returns eligible list | `CertificateController` | `ApiResponse.success(eligible)` | MATCH |
| Frontend renders table | `CertificationsPage` | Map eligible data to table rows | MATCH |
| Manager clicks Issue Certificate | Frontend | `setIssueDialog(barista)` | MATCH |
| Frontend calls POST /issue | `CertificateController` | `@PostMapping("/issue")` | MATCH |
| Controller calls service | `CertificateService` | `issueCertificate(issuerId, request)` | MATCH |
| Service checks eligibility | `JdbcTemplate` | `SELECT competency_score FROM analytics WHERE user_id = ?` | MATCH |
| Service throws if ineligible | `CertificateFailure` | 400 NOT_ELIGIBLE | MATCH |
| Service saves certificate | `CertificateRepository` | `saveAndFlush(certificate)` | MATCH |
| Service returns certificate view | `CertificateController` | `ApiResponse.success(certificateView)` | MATCH |
| Frontend shows success | `CertificationsPage` | `setNotice` + `refresh` | MATCH |

## Pending gates

- Other-member PR review (Bích).
- Hosted CI execution.
- Authorized merge.
- UC-05/UC-06 real integration.
- Full academic diagram alignment.
