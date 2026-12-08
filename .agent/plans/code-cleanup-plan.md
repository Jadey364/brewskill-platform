# Final code cleanup

Status: IN_REVIEW / 2026-12-08 (local cleanup and verification complete)
Branch: `refactor/code-cleanup`, based on fetched `origin/main` d24291b (UI PR14).

## Approved sources and scope

The project owner's current repository-wide cleanup request explicitly authorizes
maintenance across both members' modules and shared infrastructure. Preserve all
implemented UCs, routes, guards, validation, contracts, approved UI and stored data.
Use current code, official assignments, UC catalogue, design register and the
2026-12-08 UI design system. External academic diagram gaps stay unresolved; this
maintenance introduces no new sequence, business policy or acceptance claim.

## Ownership and affected files

| Paths | Owner | Change | Review |
|---|---|---|---|
| Frontend shared hooks, router, navigation, workspace CSS | Bich | Consolidate equivalent keyed reads; remove unreachable scaffold and its exclusive styles | Cuong |
| Frontend assessment/practice/certification/recommendation fixtures | Cuong | Remove unused sample implementations after checking routes/imports/config/tests | Bich |
| Frontend dashboard service and shared conceptual types | Bich/shared | Remove disconnected, unused scaffold; preserve visible dashboard samples | Cuong |
| Backend source | Respective module owner | Confirm unused code; simplify only equivalent implementation details | Other member |
| Module README files and this plan/report | Respective module owner | Correct references to removed scaffold; preserve historical evidence | Other member |

Owner authorization is the current task, not recorded reviewer approval. No stage,
commit, push, merge or discard is authorized. Initial working tree was clean.

## Cross-module agreement, security and data

Training and Analytics keyed reads have identical request, stale-response, error
and retry semantics. Move that implementation to a shared hook while preserving
feature exports. Keep existing service factories and validation boundaries.
All eight registered modules dispatch to real pages; the generic fixture renderer
is unreachable. Retain every registered URL, including recommendation redirects
and deferred training pages. No migration/schema/environment/volume edits.
Framework-discovered backend components and entity fields are not dead code.
Retain uncertain dependencies, storage/security and distinct scoring policies.

## Verification and evidence

Run npm ci/lint/test:run/build, Maven verify, Compose validation and diff checks.
Exercise hook request changes, late responses, errors and retry. Review repository
references and asset URLs. Rebuild affected containers; compare persistent mounts,
database history/data fingerprints and environment hashes before/after; verify
gateway health and SPA routes at localhost:8080. Record actual results and limits
in `.agent/reports/code-cleanup-verification.md`. Human cross-review/CI remain pending.
