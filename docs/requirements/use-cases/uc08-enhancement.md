# UC08 - Manage Users enhancement

Approved by the project owner, 2026-12-07, attachment a8382771 and the explicit
V16/shared-contract/read-only-provider replies in the same chat. Owner: Vo Nguyen
Ngoc Bich. Reviewer: Tran Nguyen Minh Cuong (pending). This supersedes the historical
Manager/read-only-only scope; original academic report wording is preserved.

Actor: authenticated ACTIVE/COMPLETED ADMIN. Backend authorization is mandatory.

| ID | Required behavior |
|---|---|
| UC08.01 | Directory shows username/name/optional email/single role/status/authentication methods/registration date/actual nullable last login |
| UC08.02 | Accurate global role and ACTIVE/LOCKED/INACTIVE counts |
| UC08.03 | Literal name/username/email search, relevant filters, allowlisted stable sorting and bounded pagination |
| UC08.04 | Safe details, auth methods, onboarding and actual recorded administrative activity |
| UC08.05 | Reasoned/versioned role changes with dependency checks and outdated authorization invalidation |
| UC08.06 | Confirmed, reasoned lock/unlock with transactional audit and access revocation |
| UC08.07 | Reasoned deactivate/reactivate without deleting historical business data |
| UC08.08 | Existing Manager workflow, current-state validation and recorded decisions |
| UC08.09 | Processed outcomes with reviewer, processing time and reason |
| UC08.10 | Read-only administrative audit: actor/target/time/reason/allowlisted before-after, search and filters |

Prevent self-role/status changes; protect ADMIN targets; never assign ADMIN through
ordinary management or grant MANAGER outside approval. Preserve Single Role,
optional email, UC01/Google/onboarding/recovery and all training/evidence/assessment/
competency/certification history. Reject unsafe dependency transitions. Missing
historical login/activity data remains unavailable. Use transactions and concurrency
preconditions. No credentials/token/provider subject in APIs/audit/logs.

Exclude invite, standalone force logout, hard deletion, multiple/custom roles,
impersonation, direct password reset, session/device management and unrelated modules.
No dependency upgrades or applied migration edits. The owner explicitly reserves
V16 (nullable login telemetry and append-only audit) and authorizes only read-only
role-dependency providers in Training/Practice/Assessment/Certification.

[Implementation plan](../../../.agent/plans/uc08-manage-users-plan.md),
[API and transitions](../../api/uc08-manage-users.md),
[sequence/class/code/test trace](../../traceability/uc08-manage-users.md),
[actual verification](../../../.agent/reports/uc08-manage-users-verification.md).
Hosted CI, Cuong approval and an authorized merged PR are required for official DONE.
