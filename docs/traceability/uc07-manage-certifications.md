# UC-07 implementation trace
Sources: owner UC-07 request; FR-07; report pages 15-16 (main, alternate,
exception flows); conceptual Class Diagram page 18 (Certificate entity);
sequence diagram (UC-07 tab).
Full external Class/Sequence sources remain unavailable; the following maps
implementation responsibilities, not fabricated academic diagram messages.

## Requirement and flow traceability
| Requirement / flow | Design and code | Verification |
|---|---|---|
| Main flow: View eligible baristas | `CertificateController.listEligibleBaristas` -> `CertificateService.listEligibleBaristas` -> `JdbcTemplate` query on `analytics` + `users` | Pending integration test |
| Main flow: Issue certificate | `CertificateController.issue` -> `CertificateService.issueCertificate` -> eligibility check + `Certificate` save | Pending integration test |
| Alternate flow: View issued certificates | `CertificateController.list` -> `CertificateService.listCertificates` -> `CertificateRepository.findAllViews` | Pending integration test |
| Exception: Barista not eligible | `CertificateServiceImpl` throws `CertificateFailure(400, "NOT_ELIGIBLE")` | Pending integration test |
| Authorization: Trainer/Manager only | `CurrentIdentityFacade.requireCurrentIdentity` + service role check + `SecurityConfig` | Pending security test |
| UI: Two-tab layout | `CertificationsPage` with Eligible Baristas and Issued Certificates tabs | Pending UI test |
| UI: Issue dialog | `Dialog` component with confirmation and comments field | Pending UI test |
| Database: V9 migration | `V9__certifications.sql` adds `certificates` + placeholder `analytics` | Pending migration test |
| Analytics integration | `analytics` table populated by UC-05 `AssessmentServiceImpl.recalculateBaristaScore()` | Verified via UC-05 testing |

## Sequence diagram alignment
| Sequence step | Lifeline | Code | Status |
|---|---|---|---|
| Manager opens Certifications | Frontend | `CertificationsPage` `useEffect` -> `service.listEligibleBaristas` | MATCH |
| Frontend calls GET /eligible | `CertificateController` | `@GetMapping("/eligible")` | MATCH |
| Controller calls service | `CertificateService` | `listEligibleBaristas()` | MATCH |
| Service checks authorization | `CurrentIdentityFacade` | `requireCurrentIdentity` + role check | MATCH |
| Service queries analytics | `JdbcTemplate` | `SELECT ... FROM analytics WHERE competency_score >= 80.0` | MATCH |
| Service returns eligible list | `CertificateController` | `ApiResponse.success(eligible)` | MATCH |
| Frontend renders table | `CertificationsPage` | Map eligible data to table rows | MATCH |
| Manager clicks Issue Certificate | Frontend | `setIssueDialog(barista)` | MATCH |
| Frontend calls POST /issue | `CertificateController` | `@PostMapping("/issue")` | MATCH |
| Controller calls service | `CertificateService` | `issueCertificate(issuerId, request)` | MATCH |
| Service checks eligibility | `JdbcTemplate` | `SELECT competency_score FROM analytics WHERE user_id = ?` | MATCH |
| Service throws if ineligible | `CertificateFailure` | 400 NOT_ELIGIBLE | MATCH |
| Service saves certificate | `CertificateRepository` | `saveAndFlush(certificate)` | MATCH |
| Service returns certificate view | `CertificateController` | `ApiResponse.success(certificateView)` | MATCH |
| Frontend shows success | `CertificationsPage` | `setNotice` + `refresh` | MATCH |

## Pending gates
- Other-member PR review (Bích).
- Hosted CI execution.
- Authorized merge.
- UC-06 real integration (weighted scoring, threshold configuration externalization).
- Full academic diagram alignment.
