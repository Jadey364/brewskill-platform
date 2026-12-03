# UC-04 Implementation Trace (Barebone)

## Sources

- Owner UC-04 request
- FR-04
- Report pages 12-13 (main, alternate, and exception flows)
- Conceptual Class Diagram page 18 (`PracticeEvidence` entity)
- Sequence diagram (UC-04 tab)

Full external Class/Sequence sources remain unavailable; the following maps implementation responsibilities, not fabricated academic diagram messages.

## Requirement and Flow Traceability

| Requirement / Flow | Design and Code | Verification |
|---|---|---|
| Main flow: Submit evidence | `PracticeController.submit` -> `PracticeService.submitEvidence` -> `PracticeEvidenceRepository.save` | Pending integration test |
| Main flow: View pending evidence | `PracticeController.listPending` -> `PracticeService.listPendingEvidence` -> `PracticeEvidenceRepository.findPendingEvidence` | Pending integration test |
| Main flow: View evidence with criteria | `PracticeController.getPending` -> `PracticeService.getPendingEvidenceWithCriteria` -> `EntityManager` native queries | Pending integration test |
| Exception: Barista not authorized | `PracticeServiceImpl` throws `PracticeFailure(403, "FORBIDDEN")` | Pending security test |
| Exception: Trainer/Manager not authorized | `PracticeServiceImpl` throws `PracticeFailure(403, "FORBIDDEN")` | Pending security test |
| Authorization: Barista submits | `CurrentIdentityFacade.requireCurrentIdentity` + service role check + `SecurityConfig` | Pending security test |
| Authorization: Trainer/Manager views | `CurrentIdentityFacade.requireCurrentIdentity` + service role check + `SecurityConfig` | Pending security test |
| UI: Submission form | `PracticePage` with skill dropdown, file URL input, notes textarea | Pending UI test |
| Database: V11 migration | `V11__practice_and_assessments.sql` adds `practice_evidence` | Pending migration test |

## Sequence Diagram Alignment

| Sequence Step | Lifeline | Code | Status |
|---|---|---|---|
| Barista opens Submit Evidence | Frontend | `PracticePage` `useEffect` -> fetch skills from `/competency/skills` | MATCH |
| Barista selects skill and submits | Frontend | `handleSubmit` -> `service.submitEvidence` | MATCH |
| Frontend calls POST `/submit` | `PracticeController` | `@PostMapping("/submit")` | MATCH |
| Controller calls service | `PracticeService` | `submitEvidence(input)` | MATCH |
| Service checks authorization | `CurrentIdentityFacade` | `requireCurrentIdentity` + role check | MATCH |
| Service creates evidence | `PracticeEvidenceRepository` | `save(evidence)` | MATCH |
| Service returns evidence view | `PracticeController` | `ApiResponse.success(evidenceView)` | MATCH |
| Frontend shows success | `PracticePage` | `setNotice` + reset form | MATCH |
| Trainer opens Pending Assessments | Frontend | `AssessmentPage` `useEffect` -> `service.listPending` | MATCH |
| Frontend calls GET `/pending` | `PracticeController` | `@GetMapping("/pending")` | MATCH |
| Controller calls service | `PracticeService` | `listPendingEvidence()` | MATCH |
| Service checks authorization | `CurrentIdentityFacade` | `requireCurrentIdentity` + role check | MATCH |
| Service queries evidence | `PracticeEvidenceRepository` | `findPendingEvidence()` | MATCH |
| Service loads cross-module data | `EntityManager` | Native queries on `users`, `competency_skills` | MATCH |
| Service returns pending list | `PracticeController` | `ApiResponse.success(pendingList)` | MATCH |
| Frontend renders table | `AssessmentPage` | Map pending data to table rows | MATCH |

## Pending Gates

- Other-member PR review (Bích).
- Hosted CI execution.
- Authorized merge.
- Full file upload implementation (FND-07).
- Enrollment validation (UC-03).
- Full academic diagram alignment.
