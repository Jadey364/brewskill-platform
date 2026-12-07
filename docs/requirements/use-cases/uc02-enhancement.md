# UC02 approved enhancement requirements

Owner-authorized extension dated2026-12-05, attachment75668519; FR02/UC02 report
pages9-10. Owner: Vo Nguyen Ngoc Bich; reviewer: Tran Nguyen Minh Cuong, pending.
The original report and conceptual diagrams remain unchanged.

| ID | Acceptance behavior |
|---|---|
| E01 | Trimmed case-insensitive Group/Skill search retains parent context; combined effective status/scale filters, name/date sorting, reset, stable selection, meaningful no-results |
| E02 | Active/Archived Group/Skill lifecycle; new links require effective Active; history retained; block active program/pending Evidence dependencies; parent restoration preserves child state |
| E03 | Versioned server-authorized Group delete only with zero children including archived; no cascade; referenced Skill deletion remains protected |
| E04 | Real batch usage counts and blocking reasons without personal data, scores or Evidence contents |
| E05 | Reuse optional persisted Criterion descriptions in forms, details and copies, limits2000 |
| E06 | Optional complete per-Criterion descriptive guides, valid for1-5 or continuous0-100, no gaps/overlaps, independent of passing/scoring policy |
| E07 | Atomic same-Group Skill definition copy, new IDs, valid new name, no usage/history/protection |
| E08 | Atomic deep Group definition copy, new IDs, individually Active Skills only, no usage/history/protection |
| E09 | Accessible Move Up/Down, persisted contiguous order, stable IDs, protected historical rubric retained |
| E10 | Required/length/name/scale/guide/version/dependency/server-authority validation; pending suppression; preserved retry input; dirty-close confirmation |
| E11 | Existing responsive two-column design system, global real totals, compact filters, action disclosure, readable guides and feedback |

Main flow: authenticated Trainer/Manager opens workspace, navigates definitions,
creates/edits eligible rubric, saves and reloads, checks usage, duplicates or changes
lifecycle with confirmation. Existing Group/Skill CRUD remains available.
Alternate: reset search; duplicate protected Skill for an editable independent rubric;
restore Group then eligible Skill; permanently delete an unused empty Group.
Exceptions: unauthorized/revoked caller, stale/missing ID/version, invalid input,
protected rubric, active dependency, nonempty/referenced deletion, unavailable parent,
network failure and duplicate submission. These must not partially mutate records.

No scoring/threshold recalculation, weights, new scale, rubric versioning, unrelated
UC or shared-infrastructure redesign. Current owner scoring decisions supersede
older configurable-weight text, with the implementation discrepancy recorded in
[design](../../design/uc02-competency-workspace.md#scoring-policy-discrepancy).
