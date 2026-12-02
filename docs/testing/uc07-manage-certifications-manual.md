# UC-07 - Manage Certifications Manual Testing Guide

Use the current integrated local target at http://localhost:8080.

Preserve `.env`, signing keys and database volumes.

## Prerequisites

1. Ensure the backend is running with the latest Flyway migration (V9).
2. Ensure the frontend is running.
3. Have at least one user with TRAINER or MANAGER role.
4. Have at least one user with BARISTA role.

## Test Scenario 1: Database Setup

Insert a dummy analytics record for a Barista with score >= 80.0:

```sql
INSERT INTO analytics (user_id, competency_score)
VALUES (<barista_user_id>, 85.5)
ON CONFLICT (user_id) DO UPDATE SET competency_score = 85.5;
```

## Test Scenario 2: Access Control

### Test 2.1: Unauthorized Access

- Login as a BARISTA.
- Try to navigate to `/certifications`.
- **Expected**: Should be redirected or see "Access Denied" message.

### Test 2.2: Authorized Access

- Login as a TRAINER or MANAGER.
- Navigate to `/certifications`.
- **Expected**: Certifications page loads successfully.

## Test Scenario 3: Eligible Baristas Tab

- Click on "Eligible Baristas" tab.
- **Expected**: Table displays Baristas with `competency_score >= 80.0`.
- **Columns to verify**: Name, Email, Competency Score, Action button.

## Test Scenario 4: Issue Certificate

- Click "Issue Certificate" button for an eligible Barista.
- Dialog opens with Barista name and score.
- Enter optional comments (e.g., "Excellent performance").
- Click "Issue Certificate".
- **Expected**:
  - Success message "Certificate issued successfully."
  - Dialog closes.
  - Barista appears in "Issued Certificates" tab.

## Test Scenario 5: Issued Certificates Tab

- Click on "Issued Certificates" tab.
- **Expected**: Table displays all issued certificates.
- **Columns to verify**: Barista (name + email), Issued By, Issue Date, Comments.

## Test Scenario 6: Exception Handling

- Change the Barista's score in the DB to `75.0`, or use a Barista ID not in the `analytics` table.
- Attempt to issue certificate via API.
- **Expected**: `400 Bad Request` with `code: "NOT_ELIGIBLE"` and the appropriate error message.

## Test Scenario 7: UI/UX Validation

- Resize browser to mobile width (< 768px).
- **Expected**: Tables and dialogs remain usable.
- Refresh page and observe loading indicators.
- **Expected**: `LoadingSpinner` appears while data fetches.

---

# Certification Module README

# Certification boundary

Certification eligibility based on competency thresholds. Requirement mapping: UC-07.

Status: implemented locally; PR review and merge pending.

## Implemented scope (UC-07)

- `controller/CertificateController.java` — HTTP endpoints for eligible baristas, issued certificates, and certificate issuance.
- `controller/CertificateExceptionHandler.java` — Scoped exception translation for `CertificateFailure`.
- `service/CertificateService.java` — Public facade interface.
- `service/impl/CertificateServiceImpl.java` — Transactional orchestration with Trainer/Manager authorization and eligibility threshold enforcement.
- `service/CertificateFailure.java` — Localized runtime failure for certification business rules.
- `dto/CertificateView.java`, `dto/EligibleBaristaView.java`, `dto/IssueCertificateRequest.java` — Safe read/write DTOs.
- `entity/Certificate.java` — Aggregate root with barista, issuer, issue date, and comments.
- `dao/CertificateRepository.java` — JPA repository with native query views joining users for display.

## Cross-module contract

Uses `CurrentIdentityFacade` from `identity` for authoritative Trainer/Manager role checks.

Read-only access to `analytics` table (placeholder for UC-05/UC-06 scoring results) via `JdbcTemplate` to respect the no-direct-cross-module-DAO rule.

## Database

`V9__certifications.sql` adds `certificates` table and a placeholder `analytics` table.

V1-V8 are unchanged and immutable.

## Pending integration

UC-05/UC-06 will populate the `analytics` table with real competency scores.

The certification threshold (currently hardcoded at 80.0) should be externalized to configuration once UC-06 defines target thresholds.
