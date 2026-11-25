# UC-01 shared Profile and local ADMIN verification

Date:2026-11-25–26 (Asia/Saigon). Owner:Bich; other-member reviewer:Cuong pending.
Branch:feature/uc01-authentication. No commit/push/PR/merge. Scope authority:
owner attachment0552e11f; approved single-role policy and shared-file coordination
waiver retained. This is local implementation evidence, not full UC acceptance.

## 1. Repository audit

Read team assignments, AGENTS/context/tasks/design/rules, existing requirements and
design register, Git workflow, Identity/React/tests/Flyway/Compose/bootstrap/OIDC.
Preserved earlier uncommitted slices and history. Full external Class/Sequence sources
remain unavailable; no diagram facts invented. Initial current brewskill stack8080
was healthy on V1-V6 with requested ADMIN absent. Historical18080 review stack is
stopped and is not the current target. Previous PostgreSQL authentication failure
did not recur in the observed current upgrade; no credential/data reset was used.

## 2. Original Profile limitations

BARISTA-only profile was a fixed foundation fixture with no real persisted edit,
password-change or avatar service. Header showed passive username/role with a direct
clear-sign-in action. Existing JWT/current-user/bootstrap/single-role/Manager/Google
infrastructure was reusable. Only obsolete Profile fixture/navigation was removed;
no other business module was implemented.

## 3. Shared architecture

One /profile under ProtectedRoute/WorkspaceLayout for ACTIVE/COMPLETED singleton
BARISTA/TRAINER/MANAGER/ADMIN. Legacy workspace Profile redirects to /profile.
One IdentityMapper assembles current identity for existing login/me/onboarding flows.
ProfileService resolves authenticated owner and locks/checks authorization version;
no caller-supplied target ID. Controller->service interface->implementation/domain/DAO
layering retained. No separate authentication or account-settings subsystem.

## 4. UI functionality

SharedUserMenu shows authoritative avatar/full name/read-only role, My Profile and
Sign Out. Native disclosure supports keyboard Enter, Escape restoring focus and
outside dismissal. Profile fetches actual persisted identity, displays real join
date or Not recorded for legacy unknown dates, permitted name/contact editing,
Save/Cancel, draft preservation after duplicate/validation errors, header sync,
avatar management and actual credential methods. Tested desktop1440 and mobile390/320
without horizontal overflow. Five actual local screenshots linked below were visually
inspected. Loading/errors/Google-only/stale-response paths also have automated tests.

## 5. Backend contracts

GET /api/auth/me is the existing current-profile read, extended with email/createdAt/
signInMethods/avatarUrl. PATCH /api/auth/me accepts only fullName/email; POST
/api/auth/me/password verifies current/new credentials; PUT/DELETE/GET
/api/auth/me/avatar operate on the authenticated owner only. Unknown/read-only fields
are rejected. Profile/avatar mutations return LoginResult with replacement JWT;
password change returns a notice and requires fresh sign-in. JSON envelopes and
credential/OAuth CSRF chains retained. See [API](../../docs/api/uc01-profile.md).

## 6. Avatar persistence/security

Allow JPEG/PNG/WebP<=2MiB, actual format/type match, decoder-warning/malformed rejection,
max4096 dimensions/4MP, canonical PNG<=8MiB strips metadata/trailing active content.
Random internal UUID filename, fixed private directory, no user paths/URL fetching.
Read is authenticated/no-store. New file cleaned on rollback, replaced/deleted file
cleaned after commit. WebP uses only new TwelveMonkeys ImageIO3.15.3 dependency.
Compose volume brewskill_brewskill_avatar_data mounts /var/lib/brewskill/avatars,
writable by nonroot backend. Actual PNG upload/WebP replacement/PNG response, SVG
rejection, exact byte persistence across backend recreation and UI remove/fallback
all passed. Final volume file count0 after removing the temporary ADMIN avatar.
Live browser initially exposed CSP img-src blocking blob images; fixed by permitting
blob and backend-allowlisted Google image hosts only. Retested rendered images and
policy. Other CSP directives remain unchanged.

## 7. Password behavior

Current BCrypt credential verified, including existing-login compatibility. New
password policy remains8Unicode code points/no whitespace/72UTF8-byte max, without
trimming/normalization/category rules. BCrypt12 and authorization-version revocation
retained. Actual disposable BARISTA UI change returned sign-in notice, old password
and JWT401, new credential200; new password survived backend recreation. Synthetic
requested-ADMIN integration proves its own standard password change and bootstrap
preservation after password/name/email edits. Real requested ADMIN password was
never changed by this task. No values/hashes/private token fingerprints exported.

## 8. Google compatibility

Methods derive from real credential fields, never presence of contact email.
Google-only users see managed-credential notice and cannot create/change local
password through this API. Validated OIDC photo is optional HTTPS googleusercontent
host, no userinfo/custom port; custom avatar takes precedence, removal falls back.
No backend fetch/account linking/unlinking/custom email verification/recovery.
Seven existing signed-provider Google regression tests and new photo-allowlist test
pass. Live Google consent and external photo delivery were not performed. Existing
ignored local Google settings preserved; exposed tracked template was sanitized
without repeating secrets. Provider-side rotation remains required.

## 9. ADMIN provisioning

Reuses explicit dev-only bootstrap, disabled by default/exclusive dev-profile gate,
advisory transaction lock and BCrypt. Optional email permitted. Immutable username
lookup avoids profile-email changes causing duplicate/conflict resets. Existing
ACTIVE singleton ADMIN returns unchanged; unrelated role/status or new-email conflict
fails safely, never promotes/unlocks/overwrites. Owner supplied secret privately in
ignored .env. No real default password in tracked configuration/source/SQL/frontend.

## 10. Actual ADMIN verification

Requested username admin123, full name Vo Nguyen Ngoc Bich was created and directly
signed in at localhost8080 as ACTIVE/COMPLETED, exactlyADMIN, actual persisted join
date and PASSWORD method; no public onboarding/Manager approval. ADMIN pending-list
endpoint200 and real test Manager approval succeeded. All-role profile integration
checks authorization; unrelated unfinished endpoints remain denied. Actual ADMIN
Unicode name/email edits survived backend recreation/bootstrap rerun with original
credential unchanged. Restored requested name, NULLemail, no custom avatar at finish.
UI Sign Out clears memory and protected Profile redirects to sign-in.

## 11. Database migration

V7__self_service_profile.sql appends created_at/google_picture_url/avatar_key only.
Legacy created_at remainsNULL; new accounts get DB-generated timestamp. Local
Flyway metadata shows all seven successful versions, V7 checksum-338196088.
V1-V6 checksums unchanged: -1798850963,-869936802,-1307840543,517140516,2056508622,
1136320066. Snapshot comparison confirms their source files unchanged. Fresh/upgrade
tests preserve identity/role/hash data and unknown legacy dates. No repair/clean,
user deletion, DB recreation or volume removal.

## 12. File scope

[Incremental file manifest](uc01-profile-admin-changes.md) compares against the task
start snapshot, not Git main (which includes previous uncommitted UC01 slices).
Changes are Identity/profile/bootstrap, shared auth UI/router/transport, avatar
deployment/CSP, tests and required docs. .env.example sanitized separately without
printing removed secret material. Ignored .env/private keys/uploads/work are excluded.
No unrelated UC02–UC08 business implementation or academic PDF/UML edit.

## 13. Backend verification

JDK17: .\mvnw.cmd --batch-mode verify ->BUILD SUCCESS,88tests,0failures/0errors/
0skipped, Spotless clean, JaCoCo generated. ProfileIntegrationTest16 includes four-role
EnumSource and12other cases: persisted fields/safe DTO, Unicode/null/duplicate/
mass assignment, unauthenticated/restricted/ownership, credentials/Google-only,
media validation/canonical replace/remove/WebP/trailing data, real concurrent
updates one200/one401, ADMIN lifecycle, forced DB rollback cleanup and Google photo
allowlist. Architecture test passes. Raw local log work/uc01-profile/maven-final.log
is ignored; summary is durable here. Historic stale build XML is not a new result.

## 14. Frontend verification

npm ci succeeded; npm run check ->lint pass,7test files/68tests pass, production
build pass. No frontend manifest/lock update. Profile tests16 include four-role
shared routing/data, edit/header, Cancel, validation/duplicate/load errors, Google/
unknown date, password confirmation/notice, avatar transport/fallback, disclosure/
keyboard/outside/Sign Out and late-save cancellation. Existing three moderate
development-tool advisories remain; no unrelated forced dependency upgrade.
Local log work/uc01-profile/frontend-final.log is ignored.

## 15. Regression/integration

Existing authentication18, bootstrap7, Google7, Manager6, registration9, password
policy8, role3, JWT2, onboarding/single-role migration and health/architecture checks
remain passing in the88total. Existing frontend registration/onboarding/routes remain
passing in68total. Docker Compose config --quiet and final backend/frontend image
builds pass; current four services healthy, GET /api/health200 with DB readinessUP.
Real Chrome flows passed: ADMIN login/authorization, all four shared profiles,
role-free registration, single-role onboarding, restricted/pending denial, ADMIN
Manager approval, Unicode edit/header/Cancel/duplicate draft, avatar display/replace/
remove, desktop/mobile, keyboard/outside/focus, password/JWT revocation and Sign Out.
No browser runtime exceptions on the successful full run. Nine synthetic profile_*
accounts were created across initial browser setup retries and final run; retained
without deleting user data. No existing account was deleted.

## 16. Code/security review

Reviewed controller boundaries/DTO allowlist, facade ownership, transactional row
locking/version matching, unique races, canonical image/media bounds, filesystem
lifecycle, protected blob transport, session-generation cancellation, email trust,
bootstrap conflict/idempotence and config/secret handling. Fixed CSP rendering defect,
password notice redirect race and stale async session hazards; no test disabled.
Snapshot verifies old migrations/evidence unchanged except append-only AI log.
No new role-switch/publicADMIN/other business endpoint. No security-critical known
in-scope blocker remains after tests; human review still pending.

## 17. Limits

Live Google consent/photo delivery, production TLS/cookies/secret rotation, hosted
CI and other-member acceptance remain unverified. Refresh/RememberMe/server logout
remain deferred; Sign Out only discards client memory and shortJWT expires/version
revokes normally. No new login throttle/compromised-password screening. Legacy join
dates unknown; contact email unverified and not ownership proof. Local avatar volume
needs operational backup; DB/file crash windows or failed postcommit cleanup can
leave unreachable orphan files (no public path exposure), no cleanup job introduced.
Full UC01 DoD/academic reconciliation/mergedPR not claimed.

## 18. Local configuration

[Guide](../../docs/development/LOCAL_ADMIN_PROFILE.md) documents private .env fields,
bootstrap disabled-by-default/dev-only behavior, optional email and conflicts,
Compose/native avatar config and safe startup. Owner confirmed local bootstrap
password configured. Ignored .env, existing Google settings/signing keys and DB
volumes preserved. Tracked template now has blank Google credentials and disabled
Google flag; deleting exposed template content does not revoke prior exposure.
Change initial weak development credential before deployment beyond trusted local
use; no secret value appears here. No public/production default credential.

## 19. Manual check / handoff

Open http://localhost:8080, sign in using admin123 and privately configured password.
Verify ADMIN workspace/Manager requests, header My Profile, name/email Save/Cancel,
optional contact removal, photo upload/replace/remove and password management.
Password change signs out; sign in with new credential. Repeat shared route for
Barista/Trainer/approvedManager, mobile and keyboard. Use existing environment/key
initializers, docker compose config --quiet and docker compose -p brewskill up -d
--build when rebuilding; preserve volumes. Full numbered manual steps in local guide.
Stop here for owner/other-member review; no commit, push or merge.

## Actual local screenshots

- [ADMIN restored desktop](evidence/uc01-profile-admin-restored-desktop.png)
- [ADMIN restored mobile](evidence/uc01-profile-admin-restored-mobile.png)
- [Edited profile desktop](evidence/uc01-profile-admin-desktop.png)
- [Edited profile / uploaded avatar mobile](evidence/uc01-profile-admin-mobile.png)
- [Shared account disclosure mobile](evidence/uc01-profile-menu-mobile.png)

Synthetic contact/name/photo were temporary live test inputs, restored afterward.
No screenshots contain password values, JWTs, provider IDs or OAuth secrets.
