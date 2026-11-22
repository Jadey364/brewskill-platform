# Requirements → Use Case → Design → Code → Tests → Evidence

The report is the source for business scope. All business rows below remain planned.
Technical health/security/render checks establish a foundation, not UC acceptance.

| Requirement | Use case | Sequence / Class design | Planned code boundaries | Tests / evidence | Status |
|---|---|---|---|---|---|
| FR-01 | UC-01 Authenticate User | Report p18; full sequence alignment pending | backend `identity`; frontend `auth` | Not implemented | Planned |
| FR-02 | UC-02 Manage Competency Models | Report p18; full sequence alignment pending | backend `competency`; frontend `competency` | Not implemented | Planned |
| FR-03 | UC-03 Manage Training Programs | Report p18; full sequence alignment pending | backend `training`; frontend `training` | Not implemented | Planned |
| FR-04 | UC-04 Submit Practice Evidence | Report p18; full sequence alignment pending | backend `practice`; frontend `practice` | Not implemented | Planned |
| FR-05 | UC-05 Assess Performance | Report p18; full sequence alignment pending | backend `assessment`; frontend `assessment` | Not implemented | Planned |
| FR-06 | UC-06 View Competency Analytics | Report p18; full sequence alignment pending | backend `analytics, recommendation`; frontend `analytics, recommendation` | Not implemented | Planned |
| FR-07 | UC-07 Manage Certifications | Report p18; full sequence alignment pending | backend `certification`; frontend `certification` | Not implemented | Planned |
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
transfer Cường's UC evidence or implementation responsibility. All business rows above
remain planned. Use the updated sequence-to-code and verification templates.
