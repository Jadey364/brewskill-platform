# UC-01 shared My Profile and account self-service

Current 2026-12-04 enhancement: [Account security contract](uc01-account-security.md).
Email changes/removal now require the optional verified-email workflow and sensitive
reauthentication. PATCH changes fullName; unchanged legacy email input is accepted,
omitted/null input preserves email, and a different address requires verification.
Current identity adds nullable emailVerifiedAt. Sessions now refresh and log out on
the backend. The older extension details below remain historical design/evidence.

## Earlier profile extension (historical)

Owner-approved extension0552e11f, implemented inside identity. One /profile page
serves BARISTA/TRAINER/MANAGER/ADMIN after ACTIVE/COMPLETED single-role authentication.
Restricted onboarding/Manager-pending contexts retain their existing restrictions.
No generic user CRUD, role switching, account linking or new authentication system.

## Current identity and HTTP contracts

Existing GET /api/auth/me remains the only current-user read endpoint. It now adds
email (nullable), createdAt (nullable for historical accounts), signInMethods
(PASSWORD/GOOGLE derived from actual stored credentials) and avatarUrl (nullable).
Existing identity/role/status fields remain compatible. No provider subject, password
hash, filesystem path, internal avatar key or authorization version is serialized.

| Method/path | Input | Success |
|---|---|---|
| GET /api/auth/me | Bearer JWT | Existing CurrentIdentity plus profile fields |
| PATCH /api/auth/me | {fullName,email:null or address} | LoginResult replacement JWT/current identity |
| POST /api/auth/me/password | {currentPassword,newPassword} | Notice; client clears sign-in and requires new login |
| PUT /api/auth/me/avatar | Raw image bytes; image/jpeg,png,webp | LoginResult replacement JWT/current identity |
| DELETE /api/auth/me/avatar | None | LoginResult; custom image removed, provider/initials fallback |
| GET /api/auth/me/avatar | Bearer JWT | Owner's canonical image/png bytes; no-store |

Resolve user ID/version only from authenticated CurrentIdentityFacade. No target ID
accepted; DTOs reject all unknown/read-only fields (username/roles/status/createdAt/
provider IDs/avatar key/hash). Existing JwtDecoder/role/account/version enforcement
and resource-server bearer CSRF semantics retained. Credential/OAuth/onboarding CSRF
chain unchanged; a cookie-only Google session or restricted token cannot use Profile.
All successful and error JSON use existing ApiResponse/ErrorResponse contracts.

Full name required/max200, Unicode supported. Optional email stripped/lowercased,
blank becomes NULL; format/max254/non-null uniqueness enforced. Email is contact/
login identifier, never provider verification/recovery/account-linking proof.
Current password must match existing BCrypt hash; new creation policy remains8+
Unicode code points/no whitespace/<=72 UTF8 bytes with no normalization/truncation.
Google-only accounts return409 GOOGLE_MANAGED_CREDENTIAL; no local password created.

## Concurrency and credentials

Self-service transactions lock current user, compare authenticated version, apply
only allowed mutation and flush. Stale state returns401. Unique email conflict409
EMAIL_UNAVAILABLE rolls back. Profile/avatar updates participate in existing @Version
invalidation, returning a replacement short JWT so UI/header stays signed in. Other
old tokens become stale. Frontend confirms new identity and guards canceled/out-of-order
requests; concurrent UI account mutations are serialized. Password change updates
hash/version, invalidates existing tokens and returns no replacement session.

Frontend uses loading/error/save states, retains draft on recoverable errors, and
Cancel discards it without mutation. Shared disclosure menu supports keyboard,
Escape/focus restore/outside click. Sign Out preserves existing behavior: memory
credential cleanup, not a new server-side logout/refresh lifecycle.

## Avatar storage and validation

2MiB raw input cap, bounded stream read and3m gateway cap. Allow only JPEG/PNG/WebP,
check actual ImageIO decoder format against declared type, reject malformed/decoder
warning/dimension violations. Maximum4096 per dimension/4million pixels protects
memory. Reencode PNG, strip metadata/trailing active content; processed cap8MiB.
WebP support uses pinned TwelveMonkeys ImageIO reader3.15.3. No SVG or URL upload.

Random UUID.png internal keys only, fixed storage root, no client filename/path,
no generic file access. Owner-only GET reads metadata from current account. New
files are removed on DB rollback; old files removed after successful replacement/
removal commit. Cleanup failures log a generic warning and may leave an unreachable
orphan, not public file access. No automatic broad cleanup job introduced.

Compose mounts named brewskill_avatar_data at /var/lib/brewskill/avatars, initialized
writable by the nonroot backend user. Recreating a container retains the volume.
Native AVATAR_STORAGE_DIRECTORY defaults ../private-assets/avatars (ignored).
Provider pictures are accepted only from validated Google identity HTTPS
*.googleusercontent.com hosts, no userinfo/custom port; browser loads directly with
no-referrer and fallback. Frontend CSP img-src permits blob: and only these Google image hosts
in addition to existing self/data; script/connect restrictions remain unchanged.
Server never fetches user-supplied external URLs. Custom
upload takes precedence; removal returns provider picture/initials as applicable.

## Persistence and limits

V7 appends created_at, google_picture_url, avatar_key without changing V1-V6. Existing
creation timestamps are genuinely unknown: NULL retained, UI says Not recorded.
New accounts persist DB-generated creation time. No date fabricated from migration.
Profile cannot edit role/status/provider IDs/username or creation time.

Short access-token/memory-only constraints and existing deployment/key/login-limit
caveats remain. Google live consent/profile-photo delivery and production TLS are
separate from simulated provider regression. API tests, UI evidence and actual local
provisioning are recorded in .agent/reports/uc01-profile-admin-verification.md.

Dependency source: [TwelveMonkeys official releases](https://github.com/haraldk/TwelveMonkeys/releases),
[official ImageIO/WebP format support](https://haraldk.github.io/TwelveMonkeys/).
