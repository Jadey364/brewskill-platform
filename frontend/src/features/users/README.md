# Users (UC08)

Owner: Vo Nguyen Ngoc Bich. Reviewer: Tran Nguyen Minh Cuong (pending).
ADMIN-only directory/details with actual sign-in metadata, global role/status counts,
bounded search/filter/sort/pages, versioned and reasoned access/role administration.
Reuse the existing shell, tokens, UI primitives and auth transport. Manager Requests
and processed history stay in the existing auth page. AuditLogsPage provides the
read-only Audit Logs area and fixed-target details activity panel.

Backend authorization is authoritative. ADMIN/self targets are protected; ordinary
role destinations are BARISTA/TRAINER only and historical references block changes.
No invite/delete/password reset/session management. Unknown dates/activity remain
explicitly unavailable. See [API](../../../../docs/api/uc08-manage-users.md),
[plan](../../../../.agent/plans/uc08-manage-users-plan.md) and
[trace](../../../../docs/traceability/uc08-manage-users.md).
