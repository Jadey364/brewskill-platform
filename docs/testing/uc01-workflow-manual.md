# UC-01 revised workflow - local manual verification

The workflow below is historical. For the current approved enhancement use the
[canonical8080/Mailpit acceptance checklist](../development/UC01_ACCOUNT_SECURITY.md#manual-acceptance)
and [observed results](../../.agent/reports/uc01-account-enhancement-verification.md).
Do not start the old isolated18080 stack for current acceptance.

## Historical workflow

Use the current isolated review build at http://127.0.0.1:18080. Old8080 stack is
preserved and does not represent this build. Existing private ADMIN credentials are
unchanged; do not publish them. Email is optional and stored NULL when omitted. No email inbox or Mailpit is needed.

1. Open /register; submit a fresh name/username/email and matching password such as
   a private8+ character value without whitespace, <=72 UTF8 bytes. A7-character,
   space/tab/nonbreaking-space password must fail; no uppercase/digit/symbol rule.
   After success confirm Sign In notice, no automatic login and no verification UI.
2. Sign In with the new username or email. Choose Your Role appears, no ADMIN option.
   Empty selection fails. Select BARISTA ->workspace; clear sign-in then sign in again:
   workspace directly, no repeated onboarding.
3. Register another fresh account. Choose TRAINER ->Trainer workspace. Training scope
   is not expanded by this role; business pages remain foundation previews.
4. Radio options must allow only one choice. Selecting TRAINER unchecks BARISTA.
   No role-switch links/combobox may exist. A payload with BARISTA+TRAINER must400;
   current identity/JWT must contain one role. Direct other-role workspace must deny.
   Header shows username plus a passive role label, including on mobile.
5. Register Manager candidate. Select MANAGER: other choices uncheck. Submit request,
   see Manager Approval Pending, no Manager workspace. Attempting /workspace/manager
   returns to restricted onboarding. Repeat Sign In: same pending request, no duplicate.
6. In a separate browser/private window sign in as existing ADMIN. Open Manager Role
   Requests (dashboard action/sidebar). Review candidate, approve. In candidate tab,
   Refresh status should require a fresh Sign In after state change; it must never
   promote an old restricted context. Return to Sign In then authenticate again:
   Manager workspace, no role selection. ADMIN remains exclusive.
7. Repeat with a fresh Manager candidate; ADMIN optionally enters a rejection reason
   and rejects. Candidate signs in anew: see rejection reason and Choose Your Role;
   select training roles or submit a new Manager request. Rejection audit remains.
8. Non-ADMIN access to /workspace/.../manager-requests must be denied. Actual approval
   API with non-ADMIN JWT403, anonymous401, restricted challenge cannot approve.
   Double review409; reused/forged onboarding401. Missing CSRF on credential/role
   POST403. Pending credentials cannot GET /api/auth/me or business APIs.
9. Reload any authenticated tab: memory sign-in lost as documented. Access JWT expiry
   also requires Sign In; refresh/Remember Me/server logout intentionally deferred.
   Clear sign-in clears browser memory, not server revocation of a stolen JWT.
10. Google button is disabled with an explanation until private credentials exist.
    Follow [Google setup](../api/uc01-google.md), register the exact redirect URI,
    rebuild/restart only the intended project, then test real consent. New Google
    account ->same role selection; returning ->saved roles; pending ->pending screen.
    Use an unlinked matching-email password account to verify safe collision with no
    merge. Cancel provider consent to see safe error. Never share callback URLs/codes.
    Provider-simulated integration is not proof of live Google delivery/consent.

For native Vite use the matching localhost5173 origin and callback. For deployed
HTTPS use Secure cookies, real public origin/provider allowlist, protected secrets
and redacted callback access/APM logs. Do not reset DB/volumes or use Flyway repair.
