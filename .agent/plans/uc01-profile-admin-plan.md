# UC-01 shared profile and local ADMIN

Date:2026-11-25–26. UC01-P IN_REVIEW / UC01-I IN_PROGRESS. Owner:Bich; reviewer:Cuong pending.
Branch feature/uc01-authentication; previous work/index/history preserved.
Authority:owner attachment0552e11f, Tasks A/B, shared-file waiver remains effective.
Academic report/UML unchanged; unavailable external sequence remains a documented gap.
No other-member business modules, UC08 CRUD, refresh lifecycle or account linking.

## Audit and approved scope

Profile is currently a BARISTA-only fixed fixture. Existing JWT/current identity,
single-role onboarding, Manager approval, Google and dev bootstrap are reused.
No avatar storage/password-change implementation. localhost8080 stack currently
healthy with V1-V6; requested admin username not present. Root ignored .env exists;
bootstrap secret was initially absent. Owner subsequently supplied it in ignored .env, never through chat.
Tracked .env.example contains exposed OAuth material: clear template values while
preserving ignored .env, advise provider rotation, no unrelated OAuth protocol edits.

## File-level implementation / responsibility

| Path/layer | Owner | Planned change / authorization |
|---|---|---|
| identity User/DTO/mapper/services/controllers/security | Bich | Shared current-profile fields, permitted update/password/avatar APIs; authenticated self only |
| V7 profile metadata | Bich | Forward-only nullable legacy created_at + defaults for new users, Google/custom avatar metadata; V1-V6 immutable |
| identity avatar adapter/config, POM | Bich/coordinated waiver | Minimal ImageIO validation + WebP reader; fixed local storage, bounded decode/reencode |
| Compose/Dockerfile/Nginx/application config/native script | Coordinated waiver | Persistent avatar volume with nonroot write access; bounded raw upload; no DB reset |
| frontend/nginx.conf | Coordinated waiver | Permit private avatar blob images and backend-allowlisted Google image hosts in img-src only |
| DevelopmentAdminBootstrap/repository/tests | Bich | Optional email, username-first idempotence, no promotion/reset/overwrite, local secret only |
| frontend profile/auth/header/router/nav/shared transport/styles | Bich | One /profile page, actual data, dropdown/initials/avatar, edit/password/upload; header synchronization |
| users feature fixture declaration | Bich | Remove only obsolete profile fixture; no user-management implementation |
| tests/docs/trace/reports/tasks | Bich | Meaningful ownership/concurrency/security/persistence/UI/bootstrap regressions and honest live results |

## Contracts, state and security

Reuse GET /api/auth/me for real profile: identity fields plus optional email,
createdAt, signInMethods and safe avatar URL. No raw provider subject/hash or path.
PATCH /api/auth/me accepts only fullName/email. POST /api/auth/me/password verifies
current password then existing creation policy; returns notice and requires sign-in.
PUT /api/auth/me/avatar accepts bounded raw JPEG/PNG/WebP, DELETE removes custom
avatar, GET serves authenticated owner's canonical PNG only. No target ID accepted.
All endpoints remain JWT-protected, ACTIVE/COMPLETED single-role/version checks;
restricted onboarding/pending contexts receive no new access. Keep credential CSRF.

User @Version also protects profile changes. Lock current user, compare authenticated
version, update allowed fields, flush then return a replacement short JWT/current
identity for profile/avatar updates. Password change invalidates all old credentials
and clears frontend sign-in; no refresh/session lifecycle added. Recoverable update
errors keep draft form values. Unknown/read-only input fields rejected.

Avatar: <=2MiB raw input, actual content-type/decoder match, dimensions/pixels bounded,
reencode canonical PNG to remove active/trailing metadata; random internal name,
no user filename/path, no backend URL fetch. Custom files live on persistent volume;
replace/delete cleanup after DB commit, rollback removes new file. Google picture
only validated provider-owned HTTPS host, browser loads directly/no-referrer with
fallback; no account linking or email ownership inference.

Existing creation timestamp is unknown: do not fabricate migration time as join date.
V7 leaves legacy timestamps NULL and UI says Not recorded; genuinely new users get
persisted timestamp. Sign-in methods derived from actual password/provider fields.

## Provisioning and verification

Explicit dev-only bootstrap remains disabled by default. Configure requested identity
through ignored .env, owner enters secret locally. Username-first lookup preserves
personal/password edits across restart. Existing unrelated role/status conflicts fail
safely. No password value in tracked code, SQL, frontend, logs or reports.

Run JDK17 spotless/verify, npm ci/check, Compose config, real PG/Flyway and local
API/browser tests at localhost8080. Test all four roles, ownership/mass assignment,
duplicate email/concurrent stale updates, password changes/provider restrictions,
content validation/storage rollback/replacement, avatar persistence after recreation,
bootstrap fresh/existing/prod and Google/Manager/auth regressions. Preserve history,
account data/volumes; distinguish previous DB authentication issue from observed health.
Stop after report; no commit/push/merge/full UC DONE or live Google claim.
