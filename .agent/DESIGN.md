# Design boundary

Root package `edu.hcmute.brewskill`; modules identity, competency, training, practice,
assessment, analytics, recommendation, certification and technical common.
Business flow: Controller → Service interface/facade → ServiceImpl → Domain/DAO → DB.
Future module layers: controller, service, service/impl, dto, entity, dao, mapper, domain.
Create Java types only when an approved feature requires them.

React app/router and shared layout/API infrastructure are runnable. UC-01 Slice 1
adds real password authentication, protected role-aware workspace entry and a minimal
ADMIN shell. Existing business screens remain fixture previews, not implemented UCs.
Identity keeps recovered immutable V1 (BIGINT IDs, legacy grants) and forward V2
(ADMIN assignment and authorization_version). No academic diagram was changed.
V3 is immutable historical verification schema. V4 removes its email-only tables/
columns, retains budgets, migrates legacy roles/defaults to COMPLETED and introduces
role-free onboarding, hash-only purpose/version contexts and audited Manager requests.
User owns state transitions; shared completion service issues JWT only for completed
accounts. Restricted contexts and transient Google sessions never authorize business
APIs. See [current single-role design](plans/uc01-single-role-plan.md).
Read `docs/design/README.md` for inspected sources and unresolved role, lifecycle,
weight/threshold, assignment and sequence alignment. Keep conceptual diagrams separate
from approved physical DDL and observed implementation evidence.

## Frontend design system

Follow `docs/design/UI_DESIGN_SYSTEM.md` for all frontend work unless the owner approves
a design change. Tokens live in frontend/src/styles/tokens.css. Use the single
components/ui primitive library and app/layouts PublicLayout/DashboardLayout.
`/ui` and `/ui/dashboard` are not routes in the current foundation. `/login` is real;
`/workspace/:role` requires the backend-confirmed active role. Completed identities have exactly one assigned/active/default role. The header
shows username and a passive role label; no role-switching controls. V5/V6 evolve
only forward, preserving the applied V1-V4 checksums.

## Shared Profile extension

One protected /profile uses GET /api/auth/me and one IdentityMapper for actual profile
data/sign-in methods. ProfileService resolves the authenticated owner, locks and checks
the authorization version, accepts only fullName/email, validates credentials and
coordinates local avatar lifecycle. Profile/avatar changes return a replacement JWT;
password change requires sign-in again. No arbitrary target ID or business permissions.
LocalAvatarStorage bounds actual image decode, reencodes PNG, uses random private keys
and a persistent Compose volume. Transaction rollback removes new files; commit
removes replaced files. Crash-orphan cleanup is deferred. Google provider picture
is allowlisted HTTPS without server fetch. V7 leaves historical join dates unknown.
Username-first dev bootstrap preserves existing ADMIN personal data/password and
rejects unrelated conflicts. See [profile API](../docs/api/uc01-profile.md).
