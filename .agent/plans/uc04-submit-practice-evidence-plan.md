# UC-04 - Submit Practice Evidence (Barebone Implementation)

**Tasks:** UC04-P/I: IN_REVIEW; UC04-V: IN_PROGRESS (review/CI/merge pending), 2026-12-02.  
**Owner:** Trần Nguyễn Minh Cường (complete vertical slice).  
**Other-member reviewer:** Võ Nguyễn Ngọc Bích; implementation review pending.  
**Branch:** `feature/uc04-practice-evidence` (proposed).  
**Baseline:** Existing working tree at time of implementation.

No commit, push, PR or main merge authorized here.

## Approved sources and scope

Authority: owner's UC-04 implementation request, FR-04, report pages 12-13 (main, alternate and exception flows), conceptual Class Diagram page 18 (PracticeEvidence entity), and the UC-04 sequence diagram.

External full-resolution Class/Sequence sources remain unavailable; the implementation design below is labeled as such. Original academic PDF/UML unchanged. No other-member business module was edited.

Approved functions (barebone):

- Barista submits practice evidence with skill selection (URL-based, not file upload).
- Evidence is stored with PENDING status.
- Trainer/Manager can view pending evidence with criteria.
- Evidence status can be updated to ASSESSED.
- Exception: Barista not authorized -> 403 FORBIDDEN.

Explicit exclusions: File upload/storage (requires FND-07), draft functionality, enrollment validation (requires UC-03), media validation (jpg/mp4/50MB limits), secure object storage. Current implementation uses URL references only.

## Ownership and affected files

| Path/layer | Owner | Change | Authorization/review |
| --- | --- | --- | --- |
| `backend/.../practice/{controller,service,service/impl,dto,entity,dao}` | Cường | HTTP/facades/transactions/persistence | Owner UC-04 request; Bích review pending |
| `backend/.../db/migration/V11__practice_and_assessments.sql` | Cường | New practice_evidence table + assessment tables | V1-V9 immutable; Bích review pending |
| `frontend/src/features/practice/{PracticePage.jsx,service.js,feature.js}` | Cường | Real API page, skill dropdown, submission form | Owner UC-04 request; Bích review pending |
| `frontend/src/app/routes.jsx` | Shared/Cường | Render PracticePage under existing guards | Necessary integration; Bích reviews |
| `frontend/src/app/workspace/navigation.js` | Shared/Cường | Add practice entry for BARISTA | Required permission; Bích reviews |
| `common/config/SecurityConfig.java` | Shared/Cường | Narrow `/practice/**` authentication matcher | Owner-approved shared security scope; Bích review pending |
| `docs/{api,traceability,testing}`; `.agent/{TASKS,plans,reports}` | Cường | Plan, API/trace, execution evidence, assistance log | Documentation preparation permitted |

## Cross-module agreement

**Provider:** Cường/practice.  
**Consumer:** Cường/assessment (UC-05).  
**Contract:** PracticeService facade provides pending evidence list and individual evidence with criteria for assessment.

Uses `EntityManager` native queries to read from `users`, `competency_skills`, and `competency_criteria` tables to respect the no-direct-cross-module-DAO rule.

**Mock-only preparation:** None.

This is a minimal foundation to support UC-05.

## Security and data

- Server route checks AND facade role checks require Barista for submission, Trainer/Manager for viewing pending evidence.
- Barista cannot view other baristas' evidence (future: enrollment scope).
- Transaction atomicity: evidence creation in single transaction.
- No migration of existing data; V11 is forward-only.
- BR-01 enrollment validation not enforced (requires UC-03).
- File upload not implemented; URL references only.

## Verification, traceability and completion

- **Backend:** Real PostgreSQL integration tests for submission, role denial, pending list.
- **Frontend:** UI tests for skill dropdown, submission form, loading/empty/error states.
- **Commands:** `.\mvnw.cmd --batch-mode verify`, `npm ci`, `npm run check`, `docker compose config --quiet`.
- **Evidence:** Localhost:8080 browser checks, desktop/mobile screenshots.
- **Trace:** Update `docs/traceability/uc04-submit-practice-evidence.md` and `docs/api/uc04-submit-practice-evidence.md`.
- **Other-member review and merged PR remain pending; whole UC is not DONE.**
