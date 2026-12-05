# UC01 account-security traceability

Authority: owner's 2026-12-04 enhancement attachment plus in-chat shared-scope/V12
approval and explicit local Mailpit authorization. Owner Bich; Cuong review pending.
Academic FR01/NFR01, UC01 p8–9 and conceptual User p18 are historical references;
full external Sequence alignment remains unavailable. [Plan](../../.agent/plans/uc01-account-enhancement-plan.md),
[API](../api/uc01-account-security.md), [implementation design](../design/uc01-account-security.md),
[actual verification](../../.agent/reports/uc01-account-enhancement-verification.md).

| Approved requirement | Code/responsibility | Meaningful evidence |
|---|---|---|
| Username-based registration; email optional; no verification gate | Existing RegistrationService, User, DTO and RegistrationPage | Existing RegistrationIntegrationTest; registration/onboarding frontend regressions; duplicate-submission test |
| Exactly one role; Manager approval unchanged | Existing completion/onboarding/Manager services and radio UI | Existing authentication/onboarding/Manager suites; signed-provider Google regressions |
| Keep passwords/roles/status/JWT/CSRF | Existing PasswordPolicy/BCrypt/claims/converter plus session check | Existing authentication18/password8/Manager6/Profile16/Google7 and consumer suites retained |
| Remember Me and reload restoration | LoginRequest, context remember metadata, SessionCookies, AuthProvider/ProtectedRoute | SessionIntegrationTest cookie lifetime; UI restoration/remember tests; runtime browser evidence separately |
| Owner2026-12-05 remembered successful identifier | LoginPage + rememberedLogin adapter only; existing checkbox controls both policies | rememberedLogin.test.jsx: username/email success, logout/remount, immediate clear, no failed overwrite, account replacement, expired/protected rejection, Google unchanged, blocked/corrupt storage; real restart remains unverified |
| Rotation/replay/concurrency/internal revocation | RefreshSessions, SessionServiceImpl, AccessTokenService sid, converter | SessionIntegrationTest8 real PostgreSQL/HTTP cases: hashes, one-winner/replay commit, logout, version/status/expiry/CSRF |
| No refresh/reset/OTP browser persistence or URLs | HttpOnly cookies; private LoginResult ticket; memory-only AuthProvider/recovery form | JSON secrecy/cookie tests; frontend storage assertions; runtime inspection separately |
| Optional verified email/link/change/remove | AccountSecurityService, User verification transitions, own-only controller, RecoveryEmail | AccountSecurityIntegrationTest13: proof, wrong/expired/replayed/superseded codes, cooldown recipient binding, concurrency, duplicate/IDOR, preserved old address and access |
| One secure OTP/email mechanism | IdentityOtp, IdentityEmailSender, SMTP adapter | HMAC/attempt/cooldown tests, failure persistence; local actual Mailpit SMTP acceptance separately |
| Generic recovery; verified local accounts only | Uniform challenge metadata, async public mail, eligibility and restricted grants | Unknown/legacy/Google-only responses, purpose mismatch, grant expiry/reuse, locked account, old/new password and revoked refresh tests |
| Fresh Google-only reauthentication; no local password | Existing state/nonce/PKCE flow, fresh subject-bound GOOGLE_REAUTH proof | Constructed-provider identity proof integration and existing signed OIDC protocol tests; live Google explicitly separate |
| Login/email/OTP/reset abuse protection | Reused durable hashed RegistrationRateLimiter, independent transactions | AccountSecurityRateLimitTest2 plus existing registration limits; 429/Retry-After and committed attempts |
| Profile personal/security UX; show/hide/strength/errors | Existing primitives, PasswordStrength, OtpVerification, Login/Registration/Profile/Recovery pages | Frontend account-security10 plus existing profile/registration/onboarding/routes; no new acceptance policy |
| Forward data/ownership compatibility | Owner-allocated V12, no SQL V1-V11 edits, nullable verification provenance | AccountSecurityMigrationTest retained V11 identity/history; historical V3->V7; existing fresh/V8/V9/V10->V12 and V11-first failure tests |
| Canonical retained data | Existing brewskill project, backup/restore, minimal approved services | Actual backup:18 tables/156 rows/full hash equality; post-upgrade/runtime evidence in report |
| Cross-UC boundaries | Same CurrentIdentityFacade/BIGINT/singleton arrays, untouched protected business modules | Full backend/frontend existing suites; known inherited UC04/05 scope/reference gaps are not certified by these passing tests |

No human approval, hosted CI, merged PR, external mail delivery, inaccessible diagram
alignment or full UC DONE is inferred from local implementation/mocked transport.
