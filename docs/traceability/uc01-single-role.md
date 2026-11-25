# UC-01 final single-role traceability

Owner sources30560664/e9056ecb and explicit deletion answer,2026-11-25. Academic
UC01/User sources unchanged, full external Sequence unavailable. No invented diagrams.

| Requirement | Code / schema | Evidence |
|---|---|---|
| Role-free registration, optional email NULL | RegistrationRequest/User/explicit repository query, V5 | RegistrationIntegrationTest missing/null/blank/multiple username-only, format and uniqueness |
| Exactly one approved role | RolePolicy, RoleSelection, User; V6 singleton/deferred constraints | Exhaustive16 role subsets, HTTP invalid sets, one role after onboarding |
| Singleton JWT and authoritative identity | AccessClaimsValidator, converter, shared completion | AuthenticationIntegrationTest actual single-role claim/me, version revocation/API denial |
| Native single-choice UI and passive header | OnboardingPage/AuthProvider/WorkspaceLayout | Frontend radio exclusivity, invalid server multi-role rejection, no role links, protected route tests |
| Manager/Admin boundaries unchanged | Existing ManagerApprovalService and requests | ManagerApprovalIntegrationTest6 cases including race/rejection/fresh sign-in |
| Google same policy | Existing OIDC and completion | GoogleOAuthIntegrationTest7 signed-provider cases adapted to singleton returning role |
| Safe legacy upgrade | V5/V6 preflight; operator Resolve-LegacyRoles.sql | SingleRoleMigrationTest blocked upgrade, rollback, audit and ID/hash/status preservation |
| Existing conflict resolution | Explicit owner deletion of IDs10,14,15,16 only | Scoped live preflight/deletion and subsequent migration report |

[Plan](../../.agent/plans/uc01-single-role-plan.md),
[verification](../../.agent/reports/uc01-single-role-verification.md),
[API](../api/uc01-onboarding.md), [remediation](../development/SINGLE_ROLE_REMEDIATION.md).
Historical multi-role reports remain evidence of prior builds, not current policy.
