# UC-07 - Manage Certifications
Tasks UC07-P/I: IN_REVIEW; UC07-V: IN_PROGRESS (review/CI/merge pending), 2026-11-28.
Owner: Trần Nguyễn Minh Cường (complete vertical slice).
Other-member reviewer: Võ Nguyễn Ngọc Bích; implementation review pending.
Branch: `feature/uc07-certifications`.
Baseline: existing working tree at time of implementation.
No commit, push, PR or main merge authorized here.

## Approved sources and scope
Authority: owner's UC-07 implementation request, FR-07, report pages 15-16
(main, alternate and exception flows), conceptual Class Diagram page 18
(Certificate entity), and the UC-07 sequence diagram.
External full-resolution Class/Sequence sources remain unavailable; the
implementation design below is labeled as such. Original academic PDF/UML unchanged.
No other-member business module was edited.

Approved functions:
- View eligible Baristas (competency_score >= threshold).
- Issue certificate to eligible Barista with optional comments.
- View all previously issued certificates.
- Exception: Barista not eligible -> 400 NOT_ELIGIBLE.
- Alternate: switch between Eligible and Issued tabs.

Explicit exclusions: PDF/digital certificate file generation, certificate
download, certificate revocation workflow, threshold configuration UI,
real analytics integration (UC-05/UC-06 will populate the placeholder
`analytics` table). BR-03 scoring weights and aggregation remain with
UC-05/UC-06.

## Ownership and affected files
| Path/layer | Owner | Change | Authorization/review |
|---|---|---|---|
| `backend/.../certification/{controller,service,service/impl,dto,entity,dao}` | Cường | HTTP/facades/transactions/persistence | Owner UC-07 request; Bích review pending |
| `backend/.../db/migration/V9__certifications.sql` | Cường | New certificates table + placeholder analytics | V1-V8 immutable; Bích review pending |
| `frontend/src/features/certification/{CertificationsPage.jsx,service.js,feature.js}` | Cường | Real API page, two-tab layout, issue dialog | Owner UC-07 request; Bích review pending |
| `frontend/src/app/routes.jsx` | Shared/Cường | Render CertificationsPage under existing guards | Necessary integration; Bích reviews |
| `frontend/src/app/workspace/navigation.js` | Shared/Cường | Add certification entry for TRAINER/MANAGER | Required permission; Bích reviews |
| `common/config/SecurityConfig.java` | Shared/Cường | Narrow `/certificates/**` authentication matcher | Owner-approved shared security scope; Bích review pending |
| `backend/src/test/.../certification`; `frontend/src/features/certification/certification.test.jsx` | Cường | Real PostgreSQL/security tests and UI tests | No other business-module edits |
| `docs/{api,traceability,testing}`; `.agent/{TASKS,plans,reports}` | Cường | Plan, API/trace, execution evidence, assistance log | Documentation preparation permitted |

## Cross-module agreement
Provider: Bích/identity (`CurrentIdentityFacade` for authoritative role checks).
Consumer: Cường/certification.
Contract: Read-only access to `analytics` table via `JdbcTemplate` to respect
the no-direct-cross-module-DAO rule. UC-05/UC-06 will populate or replace this
table with actual assessment calculations. The certification threshold
(currently hardcoded at 80.0) should be externalized to configuration once
UC-06 defines target thresholds.
Mock-only preparation: UC-07 uses a placeholder `analytics` table; real
integration requires UC-05/UC-06 implementation.

## Security and data
- Server route checks AND facade role checks require Trainer/Manager from UC-01.
- Barista/Admin/anonymous are denied.
- Eligibility threshold enforced server-side; client cannot bypass.
- Transaction atomicity: eligibility check and certificate insert in same transaction.
- No migration of existing data; V9 is forward-only.
- BR-03 weights/thresholds: not invented; uses placeholder analytics table.
- `ON DELETE RESTRICT` on `certificates.barista_id` and `issued_by_id` preserves
  audit trail; Barista accounts with certificates cannot be deleted.

## Verification, traceability and completion
- Backend: Real PostgreSQL integration tests for eligibility, issuance, role denial,
  ineligible barista handling.
- Frontend: UI tests for tab switching, issue dialog, loading/empty/error states,
  role-based access.
- Commands: `.\mvnw.cmd --batch-mode verify`, `npm ci`, `npm run check`,
  `docker compose config --quiet`.
- Evidence: Localhost:8080 browser checks, desktop/mobile screenshots.
- Trace: Update `docs/traceability/uc07-manage-certifications.md` and
  `docs/api/uc07-manage-certifications.md`.
- Other-member review and merged PR remain pending; whole UC is not DONE.
