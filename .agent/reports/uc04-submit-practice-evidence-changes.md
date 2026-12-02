# UC-04 changed-file inventory (barebone)

**Base:** Existing working tree at time of implementation  
**Branch:** `feature/uc04-practice-evidence` (proposed)  
**Status:** All changes are uncommitted.

No dependency, identity implementation or other business module is changed.

Backend adds controller, DTO, facade, entity, repository and PostgreSQL migration. Frontend replaces practice fixtures with the approved API-backed submission form.

V10 adds `practice_evidence`, `assessments` and `criterion_scores` tables; V1-V9 remain unchanged.

## Changed-file inventory

| Change | Path |
|---|---|
| Updated | `.agent/DESIGN.md` |
| Updated | `.agent/PROJECT_CONTEXT.md` |
| Updated | `.agent/TASKS.md` |
| Updated | `README.md` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java` |
| Updated | `backend/src/main/java/edu/hcmute/brewskill/practice/README.md` |
| Updated | `backend/src/main/resources/db/migration/README.md` |
| Updated | `docs/traceability/README.md` |
| Updated | `docs/api/README.md` |
| Updated | `docs/requirements/use-cases/README.md` |
| Updated | `frontend/src/app/routes.jsx` |
| Updated | `frontend/src/app/workspace/navigation.js` |
| Updated | `frontend/src/features/practice/README.md` |
| Updated | `frontend/src/features/practice/feature.js` |
| Removed obsolete fixture | `frontend/src/features/practice/fixtures.js` |
| Updated | `frontend/src/features/practice/service.js` |
| Added | `.agent/plans/uc04-submit-practice-evidence-plan.md` |
| Added | `.agent/reports/uc04-submit-practice-evidence-ai-assistance.md` |
| Added | `.agent/reports/uc04-submit-practice-evidence-changes.md` |
| Added | `.agent/reports/uc04-submit-practice-evidence-verification.md` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/controller/PracticeController.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/controller/PracticeExceptionHandler.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/dao/PracticeEvidenceRepository.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/dto/PendingEvidenceView.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/dto/PracticeEvidenceInput.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/dto/PracticeEvidenceView.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/entity/PracticeEvidence.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/service/PracticeFailure.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/service/PracticeService.java` |
| Added | `backend/src/main/java/edu/hcmute/brewskill/practice/service/impl/PracticeServiceImpl.java` |
| Added | `backend/src/main/resources/db/migration/V10__practice_and_assessments.sql` |
| Added | `docs/api/uc04-submit-practice-evidence.md` |
| Added | `docs/traceability/uc04-submit-practice-evidence.md` |
| Added | `docs/testing/uc04-submit-practice-evidence-manual.md` |
| Added | `frontend/src/features/practice/PracticePage.jsx` |

## Runtime and generated files

Runtime scripts/logs/generated review credentials remain under ignored `work/` and `backend/target/`.

No build output, local environment, private key or runtime credential is a deliverable.

See [verification and manual run instructions](uc04-submit-practice-evidence-verification.md)
and [API contract](../../docs/api/uc04-submit-practice-evidence.md).
