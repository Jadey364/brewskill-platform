# UC-08 - user management API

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
