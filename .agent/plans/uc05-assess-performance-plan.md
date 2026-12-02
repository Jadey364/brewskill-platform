# UC-05 - Assess Performance

**Tasks:** UC05-P/I: IN_REVIEW; UC05-V: IN_PROGRESS (review/CI/merge pending), 2026-12-02.  
**Owner:** Trần Nguyễn Minh Cường (complete vertical slice).  
**Other-member reviewer:** Võ Nguyễn Ngọc Bích; implementation review pending.  
**Branch:** `feature/uc05-assess-performance` (proposed).  
**Baseline:** Existing working tree at time of implementation.

No commit, push, PR or main merge authorized here.

## Approved sources and scope

Authority: owner's UC-05 implementation request, FR-05, report pages 13-14 (main, alternate and exception flows), conceptual Class Diagram page 18 (Assessment and CriterionScore entities), and the UC-05 sequence diagram.

External full-resolution Class/Sequence sources remain unavailable; the implementation design below is labeled as such. Original academic PDF/UML unchanged. No other-member business module was edited.

Approved functions:

- Trainer views pending practice evidence with criteria.
- Trainer assesses evidence with individual criterion scores.
- System validates all criteria are scored before submission.
- Competency skill is locked via `protectForAssessment()` after first assessment.
- Evidence status is updated to ASSESSED.
- Competency score is recalculated and stored in analytics table (completes UC-07).
- Exception: Missing scores -> 400 MISSING_SCORES.
- Exception: Evidence not found/already assessed -> 404 NOT_FOUND.

Explicit exclusions: Draft functionality, BR-02 Trainer scope validation (requires UC-03), weighted scoring (requires BR-03 approval), notification mechanism, file upload validation (requires FND-07).

## Ownership and affected files

| Path/layer | Owner | Change | Authorization/review |
| --- | --- | --- | --- |
| `backend/.../assessment/{controller,service,service/impl,dto,entity,dao}` | Cường | HTTP/facades/transactions/persistence | Owner UC-05 request; Bích review pending |
| `backend/.../db/migration/V10__practice_and_assessments.sql` | Cường | New assessments and criterion_scores tables | V1-V9 immutable; Bích review pending |
| `frontend/src/features/assessment/{AssessmentPage.jsx,service.js,feature.js}` | Cường | Real API page, criteria scoring, feedback | Owner UC-05 request; Bích review pending |
| `frontend/src/app/routes.jsx` | Shared/Cường | Render AssessmentPage under existing guards | Necessary integration; Bích reviews |
| `frontend/src/app/workspace/navigation.js` | Shared/Cường | Add assessment entry for TRAINER | Required permission; Bích reviews |
| `common/config/SecurityConfig.java` | Shared/Cường | Narrow `/assessments/**` TRAINER matcher | Owner-approved shared security scope; Bích review pending |
| `backend/.../competency/service/CompetencyAssessmentCatalog.java` | Bích (UC-02) | Provider contract for skill protection | Existing provider; Cường consumes |
| `docs/{api,traceability,testing}`; `.agent/{TASKS,plans,reports}` | Cường | Plan, API/trace, execution evidence, assistance log | Documentation preparation permitted |

## Cross-module agreement

Provider: Bích/competency (`CompetencyAssessmentCatalog.protectForAssessment()`). Consumer: Cường/assessment.

Contract: Assessment service calls `protectForAssessment()` within the same transaction (MANDATORY propagation) before saving scores. This locks the skill and returns an immutable snapshot with criteria. Rollback removes the protection marker. Committed protection blocks all skill/criteria edits and deletion.

Provider: Cường/practice (`PracticeService`). Consumer: Cường/assessment.

Contract: Assessment service reads pending evidence with criteria, validates all criteria are scored, marks evidence as ASSESSED after successful assessment.

## Security and data

- Server route checks AND facade role checks require Trainer for assessment.
- Barista/Manager/Admin are denied assessment submission.
- Transaction atomicity: skill protection, assessment creation, criterion scores, evidence status update, and analytics recalculation in single transaction.
- No migration of existing data; V10 is forward-only.
- BR-02 Trainer scope validation not enforced (requires UC-03).
- BR-03 weighted scoring not implemented (simple average used).
- Analytics table updated with average competency score per barista.

## Verification, traceability and completion

- **Backend:** Real PostgreSQL integration tests for assessment submission, role denial, missing scores, skill protection, analytics recalculation.
- **Frontend:** UI tests for criteria scoring, feedback, loading/empty/error states.
- **Commands:** `.\mvnw.cmd --batch-mode verify`, `npm ci`, `npm run check`, `docker compose config --quiet`.
- **Evidence:** Localhost:8080 browser checks, desktop/mobile screenshots.
- **Trace:** Update `docs/traceability/uc05-assess-performance.md` and `docs/api/uc05-assess-performance.md`.
- **Other-member review and merged PR remain pending; whole UC is not DONE.**
