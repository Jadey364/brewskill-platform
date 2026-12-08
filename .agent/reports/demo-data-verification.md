# Professional demo dataset verification

2026-12-08 / `chore/demo-data`, base merged main144c180. Owner explicitly authorizes
canonical local replacement and preservation of every immutable audit record.

## Result

- Protected IDs2/3/13 match original database values: Google email account BARISTA,
  admin123 ADMIN, thaonhi123 MANAGER. Profile/credential/OAuth/role fingerprints match
  the first backup; normal login telemetry may advance. Exactly one Administrator.
- Final21 accounts: protected3 + new18; totals ADMIN1/MANAGER2/TRAINER3/BARISTA12,
  plus2 pending applicants and1 rejected applicant. All18 new passwords authenticate
  through the actual existing password/onboarding flow; restricted applicants receive
  no business token. No controlled password/role validation was bypassed.
- Groups7, skills21, criteria63; programs7 with Active3/Completed2/Archived1/Draft1;
  materials21 (notes7, links7, PDFs7); evidence50 (Assessed37/Pending7/Draft6);
  assessments37, criterion scores111, certificates6, Manager requests4.
- Existing three audit records have no FK to users and remain byte-exact. All target
  users outside the protected set were removed. Audit count11 includes8 authentic
  preparation events from two passes; none was fabricated, edited or removed.
- Derived values were produced by existing services. Verification compares historical
  means, submitted criterion means, latest Skill/Group/Overall results, gaps,
  recommendations, progress categories and eligibility. Eligible IDs match exactly
  the six strong fictional scenarios. Management progress intentionally omits self-only
  skill rows; its aggregate counts/percentages were verified using the actual contract.

## Safety and reproducibility

Original backup: `work/demo-data/backups/20261208T064416709549Z/`.
Pre-final replacement backup: `work/demo-data/backups/20261208T070913054350Z/`.
Both contain custom pg_dump, catalog, media tar, SHA256 hashes and protected/system
snapshots. pg_restore listing/full decompression and media archive reads pass. No
other database was touched or restored. Actual canonical restore was not performed.

Original removal counts and the intermediate replacement ledger are in
`docs/demo/LOCAL_DEMO_GUIDE.md` and the ignored backup/journal. The first pass removed
30 obsolete accounts; the verified replacement removed18 intermediate demo accounts
and57 managed files after backup, to update the obsolete SCA hostname/PDF. Final
dataset contains only the specified protected accounts plus the18 manifest accounts.
No migration/schema/volume/trigger/FK/security configuration changes. Sequence values
were not reset, so retained audit IDs cannot be reassigned to new users.

`scripts/Prepare-DemoData.ps1` previews by default; Apply requires an exact destructive
confirmation and verifies project/database/dev profile/loopback/mounts/protected IDs.
Cleanup uses a transaction in FK order. Only recorded, validated media keys are
removed after commit. HTTP429 honors Retry-After; a registration-only interruption
resumes without repeating accounts or approvals. Ambiguous network writes are never
automatically replayed. Matching complete datasets are verified without reinsertion.

## Sources, UI and checks

Original English content is mapped to verified SCA courses/CVA, WCR, Hario and La
Marzocco in `docs/demo/COFFEE_CONTENT_SOURCES.md`. All seven selected reference URLs
return HTTPS200. Old education.sca.coffee TLS failure was resolved by using the
current official SCA courses page, never by disabling certificate checks.
Three CC JPEGs and one licensed Pexels MP4 are genuine, unchanged and attributed;
video frames decode successfully. All50 owner media downloads match source hashes.
Foreign Barista, unrelated Trainer and anonymous reads are rejected; the responsible
Trainer can read scoped evidence. All7 private PDF downloads match the rendered and
inspected original two-page reference brief.

Dashboard reads existing authorized APIs, preserves the approved layout/CSS and uses
unavailable/retry states instead of fixture values. Manager user-total and deferred
task-summary contracts were not invented. Existing fixtures remain untouched.
Role-denial tests now distinguish legitimate dashboard reads from forbidden training
management/detail reads; authorization assertions remain enforced.

- Frontend lint,271 tests across27 files and production build pass in the existing
  container toolchain. Four new dashboard read-composition tests cover actual counts,
  self-only reads, partial failure and malformed queue data.
- Eight Python safety tests pass: confirmation, protected account change, transaction/
  history retention, unsafe media keys, rate-limit waiting, no ambiguous replay and
  account-resume idempotency. Python compilation and git diff checks pass.
- Backend source/tests/manifests are unchanged; its prior336-test Maven verification
  remains applicable. No redundant backend suite was run for data/JS-only changes.
- New frontend deployed; backend/frontend/gateway/PostgreSQL healthy. Health and all
  four workspace SPA entry paths return200; deployed JS is index-BwsMSyKG.js and CSS
  remains index-B8yI4Xah.css. No fresh live-browser visual/OAuth acceptance is claimed.

Limits: rounds use real same-day timestamps; no fabricated cross-month history.
Existing JavaScript bundle size advisory remains. Source changes stay unstaged and
uncommitted; human cross-review/hosted CI remain pending. No business UC status changed.

AI assistance: Codex prepared original rubrics, scripts, scoped dashboard bindings and
evidence from repository/verified sources. Rejected proposals include audit removal,
security/rate-limit bypass, direct derived-score insertion, synthetic backdating,
unverified coffee parameters and new dashboard APIs.
