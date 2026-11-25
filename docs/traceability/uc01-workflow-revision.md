> Historical workflow-revision trace. Current singleton policy and optional email: [single-role trace](uc01-single-role.md).

# UC-01 workflow revision traceability

Source: owner master revision attachment55054012,2026-11-24; supersedes conflicting
prior registration/role/password deferrals. Academic FR01/UC01 p8-9/User p18 are
historical, external full Sequence remains unavailable; no invented diagram messages.
Owner Bich, reviewer Cuong pending; [file plan](../../.agent/plans/uc01-workflow-revision-plan.md).

| Owner requirement / flow | Implemented boundary | Meaningful automated evidence |
|---|---|---|
| Account-only role-free Sign Up, no verification | RegistrationController/Service, User.publicRegistration, V4 | RegistrationIntegrationTest registration/validation/duplicates/races/budget/obsolete-route denial |
| Final password policy, old hashes valid | Java PasswordPolicy + JS passwordPolicy | PasswordPolicyTest all Unicode whitespace/length/UTF8 boundaries; frontend registration test; old whitespace Sign In regression |
| Authoritative one-time role setup | User state methods, OnboardingServiceImpl, IdentityContexts | role sets, forged/expired/replayed/replaced challenge, concurrent selection, locked/inactive rejection |
| Saved assigned/default/active roles | user_roles/user_default_roles, completion, JWT converter | subsequent login, actual two-role JWT/me, saved subset and stale-token invalidation |
| Pending Manager, no privileged token | ManagerRoleRequest + partial pending uniqueness | ManagerApprovalIntegrationTest pending access/repeated login |
| ADMIN-only audit approval/rejection | ManagerApprovalServiceImpl, ManagerApprovalController | non-ADMIN denied, decision/replay/race, lock, new login after approval, rejection resumption |
| Real Google OIDC and secure collision | GoogleOAuthConfiguration, GoogleLoginHandlers, GoogleIdentityServiceImpl | GoogleOAuthIntegrationTest real signed simulated JWKS/token/UserInfo: state,nonce,PKCE,subject,email conflict,unverified/missing identity,provider denial |
| One-time cookie handoff, no JWT URL | IdentityContexts GOOGLE_HANDOFF + exchange | cookie/CSRF, expiry/replay/version, shared role-free/completed/pending outcomes |
| Forward preservation | Immutable V1-V3, V4 | OnboardingMigrationTest fresh/V3 upgrade preserves IDs/names/emails/hashes/status/roles/versions, schema cleanup and constraints |
| Shared responsive UI and restricted routes | AuthProvider, registration/onboarding/Google/admin pages | frontend registration/onboarding/routes/service/shared component tests; real review browser evidence in report |

Current contracts: [authentication](../api/uc01-authentication.md),
[registration](../api/uc01-registration.md), [onboarding/approval](../api/uc01-onboarding.md),
[Google](../api/uc01-google.md). [Observed results](../../.agent/reports/uc01-workflow-revision-verification.md).
Legacy [Slice1](../../.agent/reports/uc01-slice1-verification.md) and
[Slice1.5](../../.agent/reports/uc01-slice15-verification.md) remain historical evidence,
not current acceptance counts. No full UC DONE, live Google, hosted CI or merge claimed.
