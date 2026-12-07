# Requirements → Use Case → Design → Code → Tests → Evidence

The report and explicit owner decisions are the source for business scope. Full
business UC acceptance remains pending; implemented slices are linked below.
Technical health/security/render checks establish a foundation, not UC acceptance.
UC-01 now has a [Slice 1 implementation trace](uc01-authentication.md); later slices
and full UC acceptance remain pending. Other business rows remain planned.
The separately approved [Slice 1.5 extension trace](uc01-registration.md) covers
public email/password registration and verification; academic artifacts are unchanged.

| Requirement | Use case | Sequence / Class design | Planned code boundaries | Tests / evidence | Status |
|---|---|---|---|---|---|
| FR-01 | UC-01 Authenticate User | Report p18; external sequence alignment pending | backend `identity`; frontend `auth` | [Slice 1 trace and evidence](uc01-authentication.md) | Slice 1 implemented; full UC in progress |
| FR-02 | UC-02 Manage Competency Models | Report p18 and owner layout; full sequence alignment pending | backend `competency`; frontend `competency`; V8 | [Implementation trace](uc02-competency-models.md) | Implemented locally; review/CI/merge and downstream integration pending |
| FR-03 | UC-03 Manage Training Programs | Report p18; full sequence alignment pending | backend `training`; frontend `training` | Not implemented | Planned |
| FR-04 | UC-04 Submit Practice Evidence | Report p12–13 and p18; main flow adapted to skill-based scope; full sequence alignment pending | backend `practice` (+ media storage); frontend `practice`, `assessment`; V11 + V12 | [Implementation trace](uc04-submit-practice-evidence.md) | Full implementation locally verified (upload/drafts/history/media); automated suites, notes-length check, API/mobile evidence, screenshots, V12 constraint reconciliation, review/CI/merge pending; BR-01 (UC-03) outstanding |
| FR-05 | UC-05 Assess Performance | Report p18; full sequence alignment pending | backend `assessment`; frontend `assessment`, V11 | [Implementation trace](uc05-assess-performance.md) | Implemented locally; review/CI/merge, BR-02 (UC-03), BR-03 pending |
| FR-06 | UC-06 View Competency Analytics | Report p14–15, p18; locked scoring 2026-12-05; full sequence alignment pending | backend `analytics, recommendation`; frontend `analytics, recommendation`; no migration | [Implementation trace](uc06-view-competency-analytics.md) | Implemented locally; review/CI/merge, Manager manual case and O-1 repeat pending |
| FR-07 | UC-07 Manage Certifications | Report p18; external sequence alignment pending | backend `certification`; frontend `certification`; V9 | [Implementation trace](uc07-manage-certifications.md) | Implemented locally; now uses real analytics from UC-05; review/CI/merge pending |
| UC-08 report specification | UC-08 Manage Users | Report p18; full sequence alignment pending | backend `identity`; frontend `users` | Not implemented | Planned |
| Foundation task | Technical readiness | [Architecture](../architecture/README.md) | common health/config/response; app/shared | Backend context/health/security/ArchUnit; frontend render/client; [verification](../../.agent/reports/foundation-verification.md) | Foundation only |

For a future slice, copy `.agent/templates/sequence-to-code-trace.md`. Record exact
source page/message, class/facade responsibility, file/method, test case and observed
evidence. Resolve missing design before claiming alignment. Keep the requirement ID
and UC ID intact; recommendations remain support for UC-06.

## UI foundation trace

| Requirement | Scope | Design | Code | Tests / evidence | Status |
|---|---|---|---|---|---|
| UI foundation task §7.1 | Design system only | [UI system](../design/UI_DESIGN_SYSTEM.md) | styles, components/ui, app/layouts, app/workspace | Interaction tests and [verification](../../.agent/reports/ui-design-system-verification.md) | UI foundation only |

## Ownership and review coordination

Use [official assignments](../TEAM_ASSIGNMENTS.md) and the [task register](../../.agent/TASKS.md)
for the responsible member. Each UC owner maintains their requirement → UC → design →
code → tests → evidence row, approved provider/consumer contracts and migration impact.
The other member reviews the PR. Link authorization for any cross-owner business edit,
actual approval and merged PR before UC DONE. Bích coordinates the index; this does not
transfer Cường's UC evidence or implementation responsibility. Only UC-01 Slice 1 has
new implementation evidence; all other UCs remain planned. Use the sequence-to-code
and verification templates without inferring full UC completion from a slice.

Current owner-approved [UC-01 workflow revision](uc01-workflow-revision.md) supersedes conflicting earlier slice traces.

Current final single-role implementation and actual rerun results: [report](../../.agent/reports/uc01-single-role-verification.md). Earlier counts/multi-role evidence are historical.

[Shared Profile and local ADMIN trace](uc01-profile-admin.md) maps the current owner
request to Identity/UI implementation and automated/live evidence. Historical UC-01
slice traces remain unchanged.
