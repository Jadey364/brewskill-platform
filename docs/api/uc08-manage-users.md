# UC-08 - user management API

## User identification extension — 2026-12-08

Directory/details/actions and Manager request/history/decision UI use Avatar + Full
Name + @username; directory no longer displays email as an identity discriminator.
GET /auth/manager-requests adds optional `search` (<=254 characters), matching literal
case-insensitive full name/username before pagination for all existing status filters.
Existing no-search calls, reasons/current-state checks and request-ID decisions remain.
Audit rows append current actorUsername/targetUsername, retain immutable name snapshots,
and can search these usernames through Identity-owned joins. No audit history rewrite.
[Approved scope and verification](../../.agent/plans/user-identification-plan.md).

## Current enhancement contract - 2026-12-07

Owner-approved UC08.01-UC08.10 supersedes the historical contract below. The owner
explicitly reserved V16 and approved narrow shared contracts and downstream read-only
providers in the current chat. Owner: Vo Nguyen Ngoc Bich. Reviewer: Tran Nguyen Minh
Cuong, pending. Baseline: fetched main `8f0217c`, existing UC08 branch retained.

- All endpoints remain ADMIN-only at SecurityConfig and facade boundaries. Existing
  bearer/session/version, optional email, Google, onboarding and recovery behavior remain.
- `GET /api/users`: existing bounded search/role/status/page/size contract, plus `sort`:
  `id:asc` (default), `id:desc`, `fullName:asc|desc`, `username:asc|desc`,
  `createdAt:asc|desc`. Only allowlisted property/direction pairs are accepted; ID is
  a stable ascending tie-breaker for non-ID sorts. Search is a literal substring.
- Directory/details add `signInMethods` (actual PASSWORD/GOOGLE set, no provider ID)
  and nullable `lastLoginAt`. Successful password proof or validated Google handoff
  records the actual UTC time transactionally. Refresh and ordinary reads do not count
  as logins. Unknown historical values stay null. Telemetry never advances the
  authorization version. No credentials or private media/storage keys are returned.
- `GET /api/users/statistics`: retains totalUsers/activeUsers/lockedUsers; adds
  inactiveUsers and usersByRole with ADMIN/MANAGER/TRAINER/BARISTA/UNASSIGNED counts.
  Global counts ignore filters and use one repeatable-read database snapshot.

### Account administration

`POST /api/users/{id}/{lock|unlock|deactivate|reactivate}` requires exactly
`{ "version": 0, "reason": "Business reason" }`. Reason is mandatory, nonblank,
maximum 500 characters (normalized by stripping outer whitespace); version remains
required nonnegative integral numeric input. Unknown fields are rejected. Returns
fresh safe UserAccountView after flush.

| Action | Required state | Result |
|---|---|---|
| lock | ACTIVE | LOCKED |
| unlock | LOCKED | ACTIVE |
| deactivate | ACTIVE or LOCKED | INACTIVE |
| reactivate | INACTIVE | ACTIVE |

`POST /api/users/{id}/role` requires exactly
`{ "version": 0, "role": "TRAINER", "reason": "Appointment reason" }`.
Only BARISTA/TRAINER destinations are supported. Target must be ACTIVE, COMPLETED,
have one existing role and a different destination role. ADMIN/MANAGER assignment
is rejected; Manager access still requires the existing approval workflow. Any
historical Training/Practice/Assessment/Certification/analytics reference blocks
ordinary reassignment conservatively, without deleting or rewriting business data.
Provider adapters expose only a boolean under the existing identity-first transaction.
All four provider beans are required; a missing provider fails closed.

Every mutation locks actor/target in ascending ID order with NOWAIT, revalidates the
current Admin/version and target version/state, and rejects own access changes and
all ADMIN targets. Account/role writes flush the existing @Version aggregate so old
JWTs, refresh authorization and restricted contexts cannot regain access after restore.
Target must sign in again. Changes and audit append commit or roll back together.
Already-running requests retain existing UC01 semantics; retroactive cancellation
of an already executing request is not claimed.

| HTTP/code | Added behavior |
|---|---|
| 400 VALIDATION_ERROR | Missing/blank/oversized reason or malformed filter/body/version |
| 403 ADMIN_PROTECTED | Target has ADMIN role; use controlled provisioning |
| 409 SELF_MODIFICATION_PROHIBITED | Actor attempted to change their own access |
| 409 ROLE_PROHIBITED | Destination ADMIN/MANAGER prohibited |
| 409 ROLE_DEPENDENCIES | Historical references or incomplete dependency-provider wiring |
| 409 ACCOUNT_CONFLICT | Stale version, invalid/no-op state/role, or NOWAIT contention |

### Existing Manager Requests

`GET /api/auth/manager-requests?page=0&status=PENDING` retains the existing list
shape/page size 50. New status values PROCESSED, APPROVED and REJECTED read processed
history, newest reviewedAt/ID first. Rows expose existing applicant identity, request
status, creation/review times, reviewerId and reason. Unknown historical reasons
remain unavailable. Invalid/overflowing pages and unknown statuses return 400.

Both existing `/approve` and `/reject` POSTs now require
`{ "reason": "Decision reason" }` (nonblank, max 500). Current ACTIVE/PENDING_APPROVAL
and unprocessed request checks remain serialized under the target identity lock.
Record reviewer/time/reason, preserve onboarding policy, flush authorization version
and append APPROVE_MANAGER/REJECT_MANAGER audit in the same transaction. Repeated or
concurrent contradictory decisions cannot both succeed. No new Manager-grant API.

### Read-only administrative audit

`GET /api/users/audit-logs?page=0&size=50&search=&action=&actor=&target=&from=&to=`.
Page/size/search bounds match the directory. Actor/target must be positive IDs;
from/to must be ISO-8601 instants with from <= to (inclusive). Search is an escaped,
case-insensitive literal substring over actor/target name snapshots and reason.
Action is one of LOCK, UNLOCK, DEACTIVATE, REACTIVATE, CHANGE_ROLE, APPROVE_MANAGER,
REJECT_MANAGER. Invalid filters return 400. Newest occurredAt/ID first.

Response data: `{ items, page, size, totalElements, totalPages }`. Each item contains
id, actorId, actorName, targetId, targetName, action, occurredAt, reason, beforeValue,
afterValue. Before/after are only allowlisted state/role/request-outcome values.
Audit snapshots do not fabricate activity predating V16. Details reuse this endpoint
with target fixed; the standalone Audit Logs area supports all filters. There are no
normal write/delete APIs, and V16 rejects database UPDATE/DELETE of audit rows.

V16 only adds nullable users.last_login_at, the audit table/indexes/immutability
trigger. V1-V15 remain byte-exact. Rollout requires normal Flyway migration and
backup/retained-data verification. Never reset/repair/rewrite applied history.

## Historical 2026-11-27 contract (superseded where extended above)

Status: S0 contract approved by the project/UC-08 owner, 2026-11-27; implemented and
locally verified. [Evidence](../../.agent/reports/uc08-manage-users-verification.md).
Owner: Bich/identity and users. Reviewer: Cuong; implementation review pending.
The owner explicitly waived UC-08 pre-coding coordination for this contract and the
listed shared changes (attachment 1c6eb3b6). No Cuong approval is claimed. Other-member
PR review, applicable CI and authorized merge remain mandatory.
[Plan and approval gate](../../.agent/plans/uc08-manage-users-plan.md).
Baseline: `1caa6cd6234414b8ff8dbc02a83258e6be68c514`.

## Compatibility and authorization

Keep existing `/api` context, ApiResponse/ErrorResponse, bearer authorization and
UC-01 CSRF/session/version mechanisms. ADMIN is required by both server matchers
and UserManagementService. Manager/Trainer/Barista receive403; missing/expired/invalid
bearer identity receives401 (anonymous unsafe requests retain existing CSRF rejection
semantics). ADMIN receives no new permission to competency/training/other modules.

## Reads

GET `/api/users?page=0&size=50&search=&role=&status=` returns:

```json
{
  "items": [],
  "page": 0,
  "size": 50,
  "totalElements": 0,
  "totalPages": 0
}
```

This is the `data` inside existing ApiResponse. Page is zero-based and nonnegative;
size1-100, default50. An out-of-range page returns an empty items array with accurate
totals. Offsets above2147483647 (`page * size`) are invalid to prevent integer overflow.
Order by ID ascending. Strip search whitespace, maximum254 characters;
case-insensitive literal substring over fullName, username and email (OR), combined
with role/status filters (AND). Empty filters mean all. Unknown role/status or invalid
numeric input returns400 VALIDATION_ERROR. No unbounded list or arbitrary sort input.
No-role users remain included unless a concrete role filter excludes them.

GET `/api/users/statistics` returns `data`:

```json
{ "totalUsers": 0, "activeUsers": 0, "lockedUsers": 0 }
```

Counts include all database accounts, independent of filters/pages/onboarding.
INACTIVE counts toward total only; status and onboarding are distinct dimensions.

GET `/api/users/{id}` returns a UserAccountView in `data`:

```json
{
  "id": 123,
  "fullName": "Example User",
  "username": "example.user",
  "email": null,
  "role": "BARISTA",
  "status": "ACTIVE",
  "onboardingStatus": "COMPLETED",
  "createdAt": null,
  "version": 0
}
```

The example is a schema illustration, not seeded/mock runtime data. Directory items
use the same safe shape. role is null before onboarding; username/email/createdAt
may be null according to current identity data. No Last Login field is invented.
`version` is the Admin's optimistic write precondition, backed by the existing
aggregate version. Do not include persistence objects, password hashes, tokens,
provider subjects, private storage keys or other authentication internals.

## Status actions

POST `/api/users/{id}/lock` and `/unlock` accept exactly:

```json
{ "version": 0 }
```

Require nonnegative integral version. Reject unknown fields, including role/status,
profile fields and caller-supplied actor identity. Return200 with the freshly flushed
UserAccountView. No creation/deletion/general editing or arbitrary status setter API.

Lock only ACTIVE accounts, never the acting Admin. Unlock only LOCKED accounts.
INACTIVE has no supported action. Preserve role/default/onboarding/approval data.
Acquire actor/target row locks in ascending ID order with NOWAIT; reload and revalidate actor
ACTIVE/COMPLETED/ADMIN/version and target version/status in the same transaction.
Flush advances existing authorization_version, so old JWTs and restricted contexts
remain invalid even after unlocking. Require a fresh sign-in; existing approval or
onboarding requirements still apply. Do not issue target credentials in the result.

Lock contention also returns 409 ACCOUNT_CONFLICT and rolls back; the client must
reload rather than automatically retry. Nonblocking acquisition prevents a wait
cycle with existing actor-first Manager approval transactions, without changing
their implementation.

UC-08 errors use existing ErrorResponse:

| HTTP/code | Meaning |
|---|---|
| 400 VALIDATION_ERROR | Malformed ID/page/size/search/filter/body/version or unknown write fields |
| 401 UNAUTHORIZED | Missing/expired/revoked identity or stale acting Admin |
| 403 FORBIDDEN | Authenticated non-Admin |
| 404 USER_NOT_FOUND | Target account does not exist |
| 409 SELF_LOCK_PROHIBITED | Acting Admin attempted to lock their own account |
| 409 ACCOUNT_CONFLICT | Version/status changed, repeated/invalid transition, or an account row is being updated |

Translate request/query conversion failures locally, following the competency
controller's scoped exception-handler convention. Do not refactor global exceptions.
Never silently replay a conflicted write. All failures roll back the transaction.

## Manager Requests

Reuse existing `/api/auth/manager-requests` and approve/reject endpoints and the
existing `/workspace/admin/manager-requests` page/navigation. No duplicate approval
API or workflow. Locked pending accounts cannot be approved; unlocking leaves them
pending and requires fresh authentication/context. Existing audit rows remain intact.
