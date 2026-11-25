# UC-01 one-time role onboarding and Manager approval

Owner-approved state machine: ACTIVE AccountStatus is independent of onboarding.
NOT_SELECTED and PENDING_APPROVAL have zero roles; COMPLETED has exactly one
assigned role and identical singleton active/default role. Supported roles BARISTA,
TRAINER, MANAGER, ADMIN cannot combine. ADMIN is never publicly selected. Existing
valid singleton accounts stay completed; legacy multi-role conflicts require an
explicit owner decision before strict migration. See [remediation](../development/SINGLE_ROLE_REMEDIATION.md).

After password/Google identity verification a five-minute SecureRandom32-byte
challenge is stored as SHA256 only with user ID/version/purpose/expiry. New restricted
login replaces the previous challenge. No business access. GET state is read-only;
POST role selection requires CSRF plus X-Onboarding-Token. User ID is never trusted
from client. User row lock -> reload/recheck challenge, account/version/state ->
consume once -> transition -> flush version -> issue outcome, all one transaction.
Bad selection rolls back consumption. Forged/expired/replayed/stale context401
CONTEXT_EXPIRED; invalid role400 INVALID_ROLE_SELECTION/VALIDATION_ERROR; invalid
state409 ONBOARDING_CONFLICT. Concurrent decisions have exactly one winner.

Public role payload remains {roles:["BARISTA"]} for wire compatibility, with exact
cardinality one. BARISTA or TRAINER completes immediately; MANAGER needs approval.
All multi-role sets, public ADMIN, empty/unknown/null roles are rejected server-side.
The UI uses a native radio group, no multi-select checkbox. Assigned/active/default
array fields remain identical singletons; no simultaneous activation or switching
behavior exists. Subsequent Sign In skips role selection and uses the saved role.
Header displays username (Google display name fallback) plus a passive authoritative
role label; no workspace-switch buttons/dropdown. Trainer scope remains mandatory.

MANAGER selection consumes challenge, records one pending manager_role_requests row,
changes status PENDING_APPROVAL, keeps roles empty and issues a new restricted context.
Requests survive restarts; a partial unique index prevents duplicate pending requests.
Repeated Sign In reads pending state without inserting another request.

ADMIN APIs list pending rows,50/page ordered createdAt/id; views include id,userId,
fullName,username,optional email,status,createdAt,reviewedAt,reviewerId,reason. Only ADMIN may review.
Lock/reload ADMIN, resolve requester scalarID, lock/reload requester, recheck PENDING
request and ACTIVE/PENDING_APPROVAL account. Approval assigns only MANAGER and default,
COMPLETED plus APPROVED audit. Rejection leaves no roles, NOT_SELECTED and REJECTED
audit. Reviewer FK/time and optional bounded reason persist. Opposite concurrent
decisions serialize, loser409 REQUEST_CONFLICT. Missing request404 REQUEST_NOT_FOUND;
non-ADMIN403 FORBIDDEN, anonymous401.

Version changes invalidate all old restricted contexts; the status page instructs
fresh Sign In. Approval never upgrades an old challenge. Rejected users must get a
new valid challenge, see last rejection and choose again; no fallback BARISTA grant.
Locked/inactive accounts cannot transition. Existing ADMIN remains exclusive.
Frontend /onboarding is memory-session protected; manager-requests lives in existing
ADMIN shell. Full UC08 CRUD is outside scope.
