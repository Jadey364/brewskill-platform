# UC-05 changed-file inventory

**Base:** Existing working tree at time of implementation  
**Branch:** `feature/uc05-assess-performance` (proposed)  
**Status:** All changes are uncommitted.

No dependency, identity implementation or other business module is changed.

Backend adds controller, DTO, facade, entity, repository and PostgreSQL migration. Frontend replaces assessment fixtures with the approved API-backed scoring interface.

V10 adds `assessments` and `criterion_scores` tables (shared with UC-04); V1-V9 remain unchanged.

## Changed-file inventory

| Change | Path |
|---|---|
| Updated | `.agent/DESIGN.md` |
| Updated | `.agent/PROJECT_CONTEXT.md` |
| Updated | `.agent/TASKS.md` |
| Updated | `README.md` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/assessment/README.md` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/competency/README.md` |
| Updated | `backend/src/main/resources/db/migration/README.md` |
| Updated | `docs/traceability/README.md` |
| Updated | `docs/api/README.md` |
| Updated | `docs/requirements/use-cases/README.md` |
| Updated | `frontend/src/app/routes.jsx` |
| Updated | `frontend/src/app/workspace/navigation.js` |
| Updated | `frontend/src/features/assessment/README.md` |
| Updated | `frontend/src/features/assessment/feature.js` |
| Removed obsolete fixture | `frontend/src/features/assessment/fixtures.js` |
| Updated | `frontend/src/features/assessment/service.js` |
| Added | `.agent/plans/uc05-assess-performance-plan.md` |
| Added | `.agent/reports/uc05-assess-performance-ai-assistance.md` |
| Added | `.agent/reports/uc05-assess-performance-changes.md` |
| Added | `.agent/reports/uc05-assess-performance-verification.md` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/controller/AssessmentController.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/controller/AssessmentExceptionHandler.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/dao/AssessmentRepository.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/dao/CriterionScoreRepository.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/dto/AssessmentInput.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/dto/AssessmentView.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/dto/CriterionScoreInput.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/entity/Assessment.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/entity/CriterionScore.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/service/AssessmentFailure.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/service/AssessmentService.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/assessment/service/impl/AssessmentServiceImpl.java` |
| Added | `docs/api/uc05-assess-performance.md` |
| Added | `docs/traceability/uc05-assess-performance.md` |
| Added | `docs/testing/uc05-assess-performance-manual.md` |
| Added | `frontend/src/features/assessment/AssessmentPage.jsx` |

## Runtime and generated files

Runtime scripts/logs/generated review credentials remain under ignored `work/` and `backend/target/`.

No build output, local environment, private key or runtime credential is a deliverable.

See [verification and manual run instructions](uc05-assess-performance-verification.md)
and [API contract](../../docs/api/uc05-assess-performance.md).
