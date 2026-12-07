# Approved use-case index

Current owner-approved [UC08.01-UC08.10 enhancement](uc08-enhancement.md) is ADMIN-only
and supersedes the historical Manager/limited-scope wording below. Review/CI/merge
remain separate gates.

The owner-approved UC03 EN01–EN09 extension and intentional UC04 participation
contract are recorded in the [business rules](../business-rules/uc03-training-enhancements.md),
[plan](../../../.agent/plans/uc03-manage-training-programs-plan.md) and
[trace](../../traceability/uc03-manage-training-programs.md). They extend the current
implementation without declaring academic diagram alignment or official DONE.

Current UC02 owner-approved E01-E11 extension is specified in
[UC02 enhancement](uc02-enhancement.md), with
[integrity rules](../business-rules/uc02-competency-workspace.md).
Historical planned-state text below does not supersede current TASKS/evidence.

All rows are **planned, not implemented**. Report page references point to the
[source PDF](../sources/POSE%20Report_Group%2006.pdf).

| ID | Approved name | Actors | PDF pages | Backend | Frontend | Primary owner |
|---|---|---|---|---|---|---|
| UC-01 | Authenticate User | BARISTA, TRAINER, MANAGER | 8–9 | identity | auth | Võ Nguyễn Ngọc Bích |
| UC-02 | Manage Competency Models | TRAINER, MANAGER | 9–10 | competency | competency | Võ Nguyễn Ngọc Bích |
| UC-03 | Manage Training Programs | TRAINER, MANAGER | 11 | training | training | Võ Nguyễn Ngọc Bích |
| UC-04 | Submit Practice Evidence | BARISTA | 12–13 | practice | practice | Trần Nguyễn Minh Cường | Full implementation locally verified; IN_REVIEW (BR-01/UC-03 gap) |
| UC-05 | Assess Performance | TRAINER | 13–14 | assessment | assessment | Trần Nguyễn Minh Cường | Implemented locally; review pending (BR-02/BR-03 gaps) |
| UC-06 | View Competency Analytics | BARISTA, TRAINER, MANAGER | 14–15 | analytics, recommendation | analytics, recommendation | Trần Nguyễn Minh Cường | Implemented locally (read-side); IN_REVIEW
| UC-07 | Manage Certifications | TRAINER, MANAGER | 15–16 | certification | certification | Trần Nguyễn Minh Cường | Implemented locally; uses real UC-05 analytics; review pending |
| UC-08 | Manage Users | MANAGER | 16–17 | identity | users | Võ Nguyễn Ngọc Bích |

FR-01–FR-07 correspond to UC-01–UC-07. User administration is explicitly described
by UC-08; the report has no separately numbered FR-08, so none is invented here.
Implement all approved main, alternate and exception flows for a selected slice;
do not treat a package README as implementation evidence.

Ownership follows [official team assignments](../../TEAM_ASSIGNMENTS.md); each owner
delivers frontend/backend/database/tests/docs/evidence end to end, with other-member
PR review. Assignment is not implementation. Recommendations remain Cường-owned UC-06 support.
