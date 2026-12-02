# UC-07 changed-file inventory
Base: existing working tree at time of implementation.
Branch: `feature/uc07-certifications` (proposed).
All changes are uncommitted. No dependency, identity implementation or other
business module is changed.
Backend adds controller, DTO, facade, entity, repository and PostgreSQL migration.
Frontend replaces certification fixtures with the approved API-backed two-tab
layout and issue dialog.
V9 adds two tables; V1-V8 remain unchanged.

| Change | Path |
|---|---|
| Updated | `.agent/DESIGN.md` |
| Updated | `.agent/PROJECT_CONTEXT.md` |
| Updated | `.agent/TASKS.md` |
| Updated | `README.md` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/certification/README.md` |
| Updated | `backend/src/main/resources/db/migration/README.md` |
| Updated | `docs/traceability/README.md` |
| Updated | `docs/api/README.md` |
| Updated | `docs/requirements/use-cases/README.md` |
| Updated | `frontend/src/app/routes.jsx` |
| Updated | `frontend/src/app/workspace/navigation.js` |
| Updated | `frontend/src/features/certification/README.md` |
| Updated | `frontend/src/features/certification/feature.js` |
| Removed obsolete fixture | `frontend/src/features/certification/fixtures.js` |
| Updated | `frontend/src/features/certification/service.js` |
| Added | `.agent/plans/uc07-manage-certifications-plan.md` |
| Added | `.agent/reports/uc07-manage-certifications-ai-assistance.md` |
| Added | `.agent/reports/uc07-manage-certifications-changes.md` |
| Added | `.agent/reports/uc07-manage-certifications-verification.md` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/controller/CertificateController.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/controller/CertificateExceptionHandler.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/dao/CertificateRepository.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/dto/CertificateView.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/dto/EligibleBaristaView.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/dto/IssueCertificateRequest.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/entity/Certificate.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/service/CertificateFailure.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/service/CertificateService.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/certification/service/impl/CertificateServiceImpl.java` |
| Added | `backend/src/main/resources/db/migration/V9__certifications.sql` |
| Added | `docs/api/uc07-manage-certifications.md` |
| Added | `docs/traceability/uc07-manage-certifications.md` |
| Added | `docs/testing/uc07-manage-certifications-manual.md` |
| Added | `frontend/src/features/certification/CertificationsPage.jsx` |

Runtime scripts/logs/generated review credentials remain under ignored `work/`
and `backend/target/`. No build output, local environment, private key or
runtime credential is a deliverable.
See [verification and manual run instructions](uc07-manage-certifications-verification.md)
and [API contract](../../docs/api/uc07-manage-certifications.md).
