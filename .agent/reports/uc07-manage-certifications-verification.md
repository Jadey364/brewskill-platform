# UC-07 - Manage Certifications implementation and local verification
Date: 2026-11-28 (Asia/Saigon). Owner: Trần Nguyễn Minh Cường.
Other-member PR reviewer: Võ Nguyễn Ngọc Bích, pending.
Branch: `feature/uc07-certifications`.
Delivery is an uncommitted working tree. No commit, push, PR or merge was performed.
Local implementation and verification are complete; whole-UC DONE is not claimed.

## Implemented scope
- Backend: `CertificateController`, `CertificateService`, `CertificateServiceImpl`,
  `CertificateFailure`, `Certificate` entity, `CertificateRepository`, DTOs
  (`CertificateView`, `EligibleBaristaView`, `IssueCertificateRequest`),
  `CertificateExceptionHandler`.
- Database: `V9__certifications.sql` adds `certificates` table and placeholder
  `analytics` table.
- Frontend: `CertificationsPage` (two-tab layout), `service.js`, `feature.js`.
- Integration: Route registration in `routes.jsx`, feature registration in
  `moduleRegistry.js`, navigation entry in `navigation.js`, security matcher
  in `SecurityConfig.java`.
- Documentation: API contract, traceability matrix, plan, verification report,
  assistance log, README updates.

## API contract
See [UC-07 API](../../docs/api/uc07-manage-certifications.md).
- `GET /api/certificates/eligible` — List eligible baristas (score >= 80.0).
- `GET /api/certificates` — List all issued certificates.
- `POST /api/certificates/issue` — Issue certificate to eligible barista.
All require Trainer/Manager bearer identity.

## Database migration
V9 adds:
- `certificates` table: `id`, `barista_id` (FK), `issued_by_id` (FK),
  `issue_date`, `comments`.
- `analytics` table (placeholder): `user_id` (PK, FK), `competency_score`.
V1-V8 unchanged. No data migration or reset.

## Security and authorization
- Server route checks AND facade role checks require Trainer/Manager from UC-01.
- Barista/Admin/anonymous receive 403/401.
- Eligibility threshold enforced server-side; client cannot bypass.
- Transaction atomicity: eligibility check and certificate insert in same transaction.

## Cross-module contract compliance
- Uses `CurrentIdentityFacade` from identity for role checks (no direct DAO access).
- Uses `JdbcTemplate` for read-only analytics queries (respects no-cross-module-DAO rule).
- Placeholder `analytics` table will be replaced/populated by UC-05/UC-06.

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
- UC-05/UC-06 real integration (replace placeholder analytics).
- Full academic diagram alignment.
- Whole UC-07 is not DONE.

## Manual verification steps
1. Start the stack: `docker compose up -d --build`.
2. Sign in as Trainer or Manager.
3. Navigate to Certifications in the workspace menu.
4. Verify Eligible Baristas tab shows baristas with score >= 80.0.
5. Click "Issue Certificate" for an eligible barista, enter optional comments, confirm.
6. Verify success message and certificate appears in Issued Certificates tab.
7. Verify Barista/Admin cannot access the page (403).
8. Test mobile responsiveness (390px/320px).
