# Recommendation navigation simplification

Status: IN_REVIEW / 2026-12-08. Branch: `chore/demo-data` (owner-directed reuse).
Authority: current owner request; UC06 API/route design and current code.
UC06 owner: Cuong; shared navigation owner: Bich; other-member review pending.

Remove only Barista/Trainer Recommendation navigation entries and the now-unused
navigation icon. Dashboard shortcuts reuse that registry. Keep both legacy URLs,
their actual Barista/Trainer redirect guards, and all Recommendation components,
services, contracts, scoring and integrated Analytics panels. No dataset/backend/
permission/style changes. The owner authorizes this narrow cross-owner UI scope.

Affected: `app/workspace/navigation.js`, Recommendation regression tests/README,
and the UC06 route matrix where its Trainer legacy-route description is stale.
Tests cover dashboard/sidebar links, legacy redirects/denials and real API-backed
panel rendering/loading/error/retry/empty states. Run targeted frontend lint/tests/
build; rebuild frontend8080, preserving backend/volumes and current business data.
Record observed evidence here; no staging, commits, pushes or merges.

## Verification

Removed two navigation entries and their unused icon metadata. All Recommendation
components/route metadata remain referenced by legacy routes or integrated panels.
No runtime code outside navigation changed. Updated the stale Trainer legacy-route
documentation to match its preserved existing redirect behavior.

Lint,34 targeted tests across3 files (13 new recommendation regressions), production
build and diff checks pass. Frontend rebuilt on8080; all four containers healthy,
health HTTP200. Deployed JS: index-2OaM714W.js; CSS unchanged: index-B8yI4Xah.css.
Before/after row counts and fingerprints match for19 business/account/history tables.
Backend, API adapters, guards, scoring, integrated panels and dataset tooling are
unchanged. Existing bundle-size advisory remains. Index empty; no publication.
Operational logs/fingerprints: ignored `work/recommendation-navigation/`.
Codex authored the narrow owner-authorized navigation change and regression tests;
human other-member review and hosted CI remain pending.
