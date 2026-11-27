# Users module

Owner: Vo Nguyen Ngoc Bich (UC-08). Reviewer: Tran Nguyen Minh Cuong, pending.

Admin-only `/workspace/admin/users` and `users/:recordId` use the existing protected
WorkspaceLayout/DashboardLayout, shared UI primitives and semantic tokens. Directory
and summary values come from the real identity APIs; there are no runtime fixtures.
Search/role/status/page state lives in the URL and survives a details round trip.
Apply filters runs bounded backend search; Reset also clears unsubmitted drafts.

Details are read-only, with initials and honest nullable/legacy date presentation.
Lock/unlock uses a safe-focus shared Dialog, an explicit account version, duplicate
request protection and explicit reload after409. A successful mutation stays
successful if its subsequent details refresh fails. Returning to the directory
refetches both rows and overall statistics; no stale directory cache is retained.
Self-lock and INACTIVE actions are disabled in the UI and enforced by the backend.
Manager Requests remains the existing UC-01 page/API, accessible in Admin navigation.

No creation, deletion, profile editing, role assignment or Last Login is added.
See [API](../../../../docs/api/uc08-manage-users.md),
[plan](../../../../.agent/plans/uc08-manage-users-plan.md) and
[trace](../../../../docs/traceability/uc08-manage-users.md).

Checks: `npm ci`, `npm run lint`, `npm run test:run`, `npm run build`.
The feature tests cover real service contracts with test doubles; PostgreSQL and
real gateway/browser evidence are separate backend/local verification gates.
