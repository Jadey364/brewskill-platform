# Local development ADMIN and shared Profile

Use current source at http://localhost:8080. Preserve .env, signing keys and database
volumes. A previously observed PostgreSQL authentication failure is not solved by
changing code or deleting data: verify existing DB credentials and health first.
This task initially observed the current stack healthy with V1-V6; record actual
post-upgrade evidence separately. Never dump secrets with docker compose config;
use config --quiet.

## Explicit local bootstrap

Ignored root .env supplies SPRING_PROFILES_ACTIVE=dev, AUTH_BOOTSTRAP_ENABLED=true,
AUTH_BOOTSTRAP_USERNAME=admin123, AUTH_BOOTSTRAP_FULL_NAME=Vo Nguyen Ngoc Bich,
optional AUTH_BOOTSTRAP_EMAIL (blank allowed) and a privately supplied
AUTH_BOOTSTRAP_PASSWORD. The owner supplies the local initial password; no password
value belongs in this guide, Java, SQL, frontend, logs or tracked configuration.
Default examples keep bootstrap disabled. Production/mixed profiles cannot enable it.

Bootstrap validates new credentials with existing8-code-point/no-whitespace/72-byte
policy and BCrypt12. PostgreSQL advisory transaction lock serializes startups.
Username-first lookup creates an ACTIVE/COMPLETED ADMIN singleton only if absent.
Existing matching ADMIN is not rehashed/reset or overwritten, including after name,
email or password edits. Conflicting role/inactive/locked account fails safely; do
not promote/unlock/delete it automatically. Email collisions on a new identity fail.
No first-time public onboarding or Manager approval applies to the trusted ADMIN.
Disable bootstrap after local provisioning if not needed. Change the weak initial
development password via My Profile before any deployment beyond trusted local use.

## Configure safely

.env and private-assets are ignored; .env.example contains placeholders only. Google
credentials previously exposed in the tracked template have been removed; existing
ignored .env values are preserved. Provider-side secret rotation remains required;
removing a tracked working-tree value does not revoke it or erase prior exposure.
Do not post secrets in chat. Configure Google independently through existing GOOGLE_*
variables/public origin; no account-linking or OAuth protocol change is introduced.

With the intended .env/key pair configured, owner-authorized local startup uses:

```powershell
cd D:\HocTap\POSE\brewskill-platform
.\scripts\Initialize-LocalEnvironment.ps1
.\scripts\Initialize-Authentication.ps1
docker compose config --quiet
docker compose -p brewskill up -d --build
docker compose -p brewskill ps
Invoke-RestMethod http://localhost:8080/api/health
```

Initializers preserve existing settings/key pair; they do not rotate existing database
passwords. Review config before any upgrade; Flyway is forward-only. Avatar named volume
is persistent and separate from PostgreSQL. Use docker compose -p brewskill stop/start
for ordinary stops/restarts; do not remove volumes. Native startup maps AVATAR_* as
well as existing DB/AUTH/GOOGLE variables; use the same intended backend and origin.

## Manual verification

1. Sign in with the requested local ADMIN username and privately configured password.
   Confirm direct ADMIN workspace, one role, no public onboarding/Manager request.
2. Open the header account disclosure, My Profile. Verify actual name, optional email,
   role/status/member date and sign-in method. ADMIN can still review Manager requests.
3. Edit Full Name using Unicode, add/remove email. Save ->actual data/header update;
   Cancel ->no saved change. Duplicate email ->error with draft retained. Username,
   role/status/provider IDs/created time are never editable.
4. Upload JPEG/PNG/WebP<=2MiB/4MP; replace/remove custom avatar. SVG/wrong content/
   oversized images fail. Recreate only backend container with the existing volume,
   confirm image persists, bootstrap does not reset profile/password.
5. Change Password with current password/new confirmation. Expect sign-in required;
   old password and old JWT fail, new password succeeds. Google-only accounts show
   Google-managed credential notice, never a misleading local-password form.
6. Sign Out from header. Protected /profile requires login. Repeat with Barista,
   Trainer and approved Manager accounts: same profile route, no role switching.
   Restricted/pending account cannot use business-authenticated Profile APIs.
7. Verify mobile320/390, keyboard disclosure, Escape focus restore, outside-click
   dismissal, loading/recoverable errors and image fallback.

Live Google consent, Google picture delivery and production HTTPS remain independent
manual checks. Current automated/synthetic-vs-live results are in the Profile report.
