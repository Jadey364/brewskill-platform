# UC-05 Implementation Trace

## Sources

- Owner UC-05 request
- FR-05
- Report pages 13-14 (main, alternate, and exception flows)
- Conceptual Class Diagram page 18 (`Assessment` and `CriterionScore` entities)
- Sequence diagram (UC-05 tab)

Full external Class/Sequence sources remain unavailable; the following maps implementation responsibilities, not fabricated academic diagram messages.

## Requirement and Flow Traceability

| Requirement / Flow | Design and Code | Verification |
|---|---|---|
| Main flow: View pending evidence | `PracticeController.listPending` -> `PracticeService.listPendingEvidence` | Pending integration test |
| Main flow: Assess evidence | `AssessmentController.submit` -> `AssessmentService.submitAssessment` -> skill protection + assessment save + criterion scores save + evidence status update + analytics recalculation | Pending integration test |
| Exception: Missing scores | `AssessmentServiceImpl` throws `AssessmentFailure(400, "MISSING_SCORES")` | Pending validation test |
| Exception: Evidence not found | `AssessmentServiceImpl` throws `AssessmentFailure(404, "NOT_FOUND")` | Pending validation test |
| Exception: Trainer not authorized | `AssessmentServiceImpl` throws `AssessmentFailure(403, "FORBIDDEN")` | Pending security test |
| Authorization: Trainer only | `CurrentIdentityFacade.requireCurrentIdentity` + service role check + `SecurityConfig` | Pending security test |
| Skill protection | `CompetencyAssessmentCatalog.protectForAssessment()` with `MANDATORY` propagation | Pending integration test |
| Analytics recalculation | `JdbcTemplate` updates analytics table with average score | Pending integration test |
| UI: Pending list | `AssessmentPage` with table of pending evidence | Pending UI test |
| UI: Assessment dialog | `AssessmentPage` with criteria scoring inputs and feedback | Pending UI test |
| Database: V11 migration | `V11__practice_and_assessments.sql` adds `assessments` and `criterion_scores` | Pending migration test |

## Sequence Diagram Alignment

| Sequence Step | Lifeline | Code | Status |
|---|---|---|---|
| Trainer opens Pending Assessments | Frontend | `AssessmentPage` `useEffect` -> `service.listPending` | MATCH |
| Frontend calls GET `/practice/pending` | `PracticeController` | `@GetMapping("/pending")` | MATCH |
| Controller calls service | `PracticeService` | `listPendingEvidence()` | MATCH |
| Service checks authorization | `CurrentIdentityFacade` | `requireCurrentIdentity` + role check | MATCH |
| Service queries evidence | `PracticeEvidenceRepository` | `findPendingEvidence()` | MATCH |
| Service returns pending list | `PracticeController` | `ApiResponse.success(pendingList)` | MATCH |
| Frontend renders table | `AssessmentPage` | Map pending data to table rows | MATCH |
| Trainer clicks Assess | Frontend | `openAssessDialog(id)` -> `service.getPending(id)` | MATCH |
| Frontend calls GET `/practice/pending/{id}` | `PracticeController` | `@GetMapping("/pending/{id}")` | MATCH |
| Controller calls service | `PracticeService` | `getPendingEvidenceWithCriteria(id)` | MATCH |
| Service loads criteria | `EntityManager` | Native query on `competency_criteria` | MATCH |
| Service returns evidence with criteria | `PracticeController` | `ApiResponse.success(evidenceWithCriteria)` | MATCH |
| Frontend opens dialog | `AssessmentPage` | `setAssessDialog(evidence)` | MATCH |
| Trainer enters scores and feedback | Frontend | Scores state, feedback state | MATCH |
| Trainer clicks Submit Assessment | Frontend | `handleSubmit` -> `service.submitAssessment` | MATCH |
| Frontend calls POST `/assessments/submit` | `AssessmentController` | `@PostMapping("/submit")` | MATCH |
| Controller calls service | `AssessmentService` | `submitAssessment(input)` | MATCH |
| Service checks authorization | `CurrentIdentityFacade` | `requireCurrentIdentity` + role check | MATCH |
| Service loads evidence | `PracticeService` | `getPendingEvidenceWithCriteria(evidenceId)` | MATCH |
| Service locks skill | `CompetencyAssessmentCatalog` | `protectForAssessment(skillId)` (`MANDATORY`) | MATCH |
| Service validates criteria | `AssessmentServiceImpl` | Compare expected vs submitted criterion IDs | MATCH |
| Service creates assessment | `AssessmentRepository` | `saveAndFlush(assessment)` | MATCH |
| Service creates criterion scores | `CriterionScoreRepository` | `save(criterionScore)` for each | MATCH |
| Service marks evidence assessed | `PracticeService` | `markAsAssessed(evidenceId)` | MATCH |
| Service recalculates analytics | `JdbcTemplate` | `AVG(total_score)` -> INSERT/UPDATE analytics | MATCH |
| Service returns assessment view | `AssessmentController` | `ApiResponse.success(assessmentView)` | MATCH |
| Frontend shows success | `AssessmentPage` | `setNotice` + close dialog + refresh list | MATCH |

## Pending Gates

- Other-member PR review (Bích).
- Hosted CI execution.
- Authorized merge.
- BR-02 Trainer scope validation (UC-03).
- BR-03 weighted scoring (approval pending).
- Notification mechanism (future work).
- Full academic diagram alignment.
