> Historical slice trace: current behavior and tests are mapped in [workflow revision](uc01-workflow-revision.md). Email verification has been removed by the newer owner decision.

# UC-01 Slice 1.5 trace

Date:2026-11-24. UC01-P/I; owner Bich; personal owner review after this slice.
Source: explicit owner Sign Up/email-verification extension; existing FR-01/UC-01
authentication context and Slice1 implementation. This extension is not retroactively
claimed to appear in the original report or UML. External sequence remains inaccessible.
Original academic artifacts unchanged. No Cường-owned business implementation changed.

| Approved behavior | Responsibility / actual code | Meaningful automated evidence | Status |
|---|---|---|---|
| Public Sign Up, strict input, exactly BARISTA | RegistrationRequest -> RegistrationController -> RegistrationServiceImpl -> User.publicRegistration | canonicalRegistrationCreatesOnlyPendingBaristaAndStoresOnlyHashes; required/privilege/duplicate/race tests | Implemented |
| Server password validation/hash, no trimming | PasswordPolicy.isRegistrationPassword, existing BCrypt12 | registrationAndSignInPreservePasswordWhitespaceExactly; frontend confirmation/length/show-hide tests | Implemented |
| Separate pending state, existing accounts compatible | EmailVerificationStatus, User, V3; AuthenticationServiceImpl and JWT converter | login rejection before verification; valid after; pending JWT rejection; original39 regression tests | Implemented |
| Hash-only secure expiring single-use token | VerificationTokens, EmailVerificationToken, EmailVerificationRepository | invalid/expired/replayed/concurrent consumption and hash assertions | Implemented |
| Explicit confirmation, no GET side effect | EmailVerificationPage -> authService CSRF POST -> RegistrationService.verify | page-open no POST, fragment stripped, explicit success redirect; actual scanner-safe browser GET | Implemented |
| Resend invalidation and safe cooldown | ID-only lookup then user lock and token replacement | resendReplacesOldLinkAndCooldownHasTheSameGenericAcknowledgment; concurrent resend/verify test | Implemented |
| Registration/resend throttling | RegistrationRateLimiter atomic PG counters; Nginx actual remote-IP zones | sequential/reset/independent rejection persistence; concurrentResendsCannotExceedTheRecipientBudget | Implemented |
| Real configurable delivery; predictable failure | VerificationEmailSender / SmtpVerificationEmailSender; commit-before-send workflow | actual Mailpit SMTP capture; transport error mapping; pending-account/retry integration tests | Implemented |
| CSRF/privilege/security compatibility | existing credentials chain exact new POSTs, unchanged bearer chain | new POST CSRF tests + originalJWT/roles/ADMIN tests; HTTP/browser regression | Implemented |
| UI registration, confirmation, feedback | RegistrationPage, EmailVerificationPage, LoginPage, routes, shared csrfPost |45 frontend tests including existing30 and new15 | Implemented |
| Academic reconciliation | source PDF/original diagrams | No changes; owner explicitly deferred | Deferred |
| Multi-role/refresh/Google/UC08 CRUD | No new implementation | Not claimed | Out of scope |

Backend paths are under identity except common SecurityConfig; tests are
RegistrationIntegrationTest / VerificationMailTest plus unchanged Slice1 cases.
[API and decisions](../api/uc01-registration.md),
[plan](../../.agent/plans/uc01-slice15-registration-plan.md),
[observed verification](../../.agent/reports/uc01-slice15-verification.md).
No invented sequence messages, human approval, hosted CI, commit, PR or merge.
