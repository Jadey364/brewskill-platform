# UC-01 development assistance log

## Remembered identifier refinement — 2026-12-05

Authority: owner attachment "UC01 — Manual Acceptance Results and Remember Me
Refinement". Read current LoginPage/AuthProvider/service/menu/logout/restoration/tests,
workflow/team/context/design/rules and prior evidence. Owner-reported manual40 PASS/
1 NOT VERIFIED/0 FAIL is attributed to the owner, including real Google and UI checks;
no independent Codex browser restart or live Google claim. Planned before coding.

Implemented only LoginPage + feature-local preference adapter, existing checkbox,
successful save/failed preservation/immediate clear and safe storage errors. No
credential storage, backend/API/DDL/config/dependency/auth lifecycle/Google changes.
Added17 meaningful route/provider behavior cases and updated obsolete zero-storage
Remember assertion; full212 frontend tests/lint/build pass. Source ownership and
canonical hash/container checks prove only frontend recreated and all245 rows/25
tables unchanged. No Cuong module or infrastructure file edited in this refinement.

Rejected: storing auth/response/password/OTP/reset data, reading preference as proof,
new settings/checkbox/dependency/backend migration, editing V12, changing Google,
extra stack/branch/worktree and unsupported restart acceptance. npm ci initially
hits sandbox EPERM; approved retry succeeds with inherited6 advisories. Initial
sandbox Maven run fails Docker initialization and stalls; verified own Surefire
fork stopped, real PostgreSQL rerun outcome recorded in current report. Human review,
CI/merge, external SMTP and real browser restart remain gates; UC01 not DONE.
Final Maven retry:248 tests,0 failures/errors/skips, BUILD SUCCESS, Spotless and
JaCoCo pass. Served frontend bundle contains the refinement; health/Login/Mailpit
HTTP checks pass and all5 services healthy. Existing branch/uncommitted work retained.

Date: 2026-11-24. Feature: UC-01 Authenticate User, Slice 0.
Responsible human owner: Bich. Required human reviewer: Cuong; review pending.

Sources read: owner's attached master instructions; official assignments; root
and `.agent` instructions, five rules and four templates; current backend/frontend/
infrastructure/test source; requirements/design/UI/API/setup/trace indices;
actual source PDF p5-9 and p16-18 with embedded Class Diagram visually inspected.
PDF skill used for extraction/render inspection; original artifact unchanged.
External Class/Sequence links were attempted and inaccessible. Official Spring
Security 6.5 JWT and CSRF docs were checked for the proposed design.

Authorized scope: audit/technical plan, then Slice 1 only when prerequisites hold;
explicit stop on unapproved shared contracts; stop after Slice 1 before later work.
Generated artifacts: UC-01 feature plan, proposed source/responsibility trace,
audit verification report, this log and evidence-based UC-01 task status updates.
No application code or migration generated; no other member's business code edited.

Material AI contributions: classified placeholders versus runnable infrastructure,
identified stale no-remote/preview-route prose, proposed API/facade/schema/security/
bootstrap/test design and identified missing shared agreement/migration reservation.
The technical proposals are not human-approved contracts or observed behavior.

Rejected approaches: automatically starting JWT/schema work despite the retained
coordination requirement; treating owner role-policy approval as Cuong's contract
agreement; inventing an applied migration status or sequence messages; silently
adding later slices; publishing a PR or claiming test/CI/merge success.
AI self-review is not the required other-member human review.

Validation: read-only Git/source/PDF checks and remote lookup attempted; remote
lookup failed with `getaddrinfo() thread failed to start`. See
[audit verification](uc01-slice0-verification.md) for actual outcomes and limitations.
Local Markdown targets/code fences validated successfully; `git diff --check` passed.
Final tracked/untracked scope is four new UC-01 documents and the task register only.
No Maven/npm/Compose/auth acceptance run is claimed.

Pending: both-member contract/file-scope agreement and migration-number/shared-state
confirmation; external sequence alignment; actual Slice 1 coding and tests; owner
review checkpoint; later authorized slices; Cuong PR review and merged CI evidence.
See [plan](../plans/uc01-authentication-plan.md) and
[trace](uc01-slice0-traceability.md). No UC is DONE.

## Owner-authorized Slice 1 follow-up

The owner explicitly waived the initial coordination-only blockers. Generated the
focused identity/auth/security implementation, forward V2, React provider/guards,
ADMIN shell, setup configuration/scripts, tests and technical documentation.
Recovered applied V1 directly from the running JAR and verified checksum -1798850963;
kept BIGINT IDs/legacy grants to preserve existing data rather than using the draft UUID
schema. Corrected the inaccurate Google-origin statement as requested by the owner.
No human approval, review, commit, PR or merge was inferred.

Self-review covered facade/controller boundaries, domain role sets, BCrypt input
limits, signed claims, immediate version/state checks, two-chain CSRF isolation,
bootstrap concurrency/idempotence, token memory lifetime and mobile layout. Added
version-addition/config/key-failure cases after review; fixed test-helper CSRF state
contamination using actual cookie/header exchanges rather than weakening security.
Initial frontend test label queries were corrected to account for the shared required
marker. Initial Java test syntax was corrected; all final gates were rerun successfully.

Final local Maven verify: 39 passed, zero failures/errors/skips, PostgreSQL 17.11.
Frontend: npm ci/lint, 30 passed, production build. Compose config/build/health and
actual gateway API/desktop/mobile Edge checks passed on an isolated review stack.
Three inherited moderate dev-tool advisories remain; no frontend lockfile upgrade.
See [Slice 1 report](uc01-slice1-verification.md) for actual commands/limitations.
Human owner review is pending. STOP after Slice 1; do not implement Slice 2 yet.

## Owner-authorized Slice 1.5 follow-up

Source: explicit Sign Up/email-verification extension, with owner-confirmed working
Slice 1. Re-read root/agent rules and actual code; kept the existing feature branch
and uncommitted work. Created the focused Slice 1.5 plan before application edits.
Generated registration/verification DTO/controller/service, separate email state,
hash-only token persistence, real Spring Mail adapter, atomic DB request limiter,
V3, exact CSRF allowlist, React signup/confirmation/resend, dev Mailpit/SMTP and edge
limits, tests and engineering docs. No original report/UML or other business module.

Self-review addressed raw-password whitespace, untrusted role/status JSON, trusted
legacy compatibility, single-use/replaced/expired tokens, row-lock ordering, scalar
lookup before locking to avoid stale JPA aggregates, concurrent resend budgets,
rate-counter commits on rejection, SMTP outside DB locks, explicit transport errors,
fragment/no-referrer handling and newly opened links on the same page. Cooldown sends
are suppressed with the same generic202 as unknown addresses; explicit SMTP failure
and synchronous timing remain a documented enumeration tradeoff. No fake delivery,
auto-login, raw-token persistence, queue/broker, new state library or later slice.

Observed final automation:61 Maven tests passed on actual PostgreSQL17 and Mailpit
SMTP containers;45 frontend tests, lint and production build passed. Actual gateway/
browser checks proved signup -> SMTP capture -> GET without mutation -> explicit
verification -> BARISTA login, cooldown/resend/replay, and real unavailable SMTP503
with preserved pending account and successful retry after restoration. No raw tokens
or generated passwords were printed. Initial browser locator ambiguity was corrected
in the smoke harness, not hidden by weakening app behavior or tests.

See [report](uc01-slice15-verification.md) and [trace](../../docs/traceability/uc01-registration.md).
Owner review pending; no commit/push/merge/PR or hosted CI. Stop before Slice 2.

## Owner workflow revision - 2026-11-24

Authority:attachment55054012, Phases A-E, Bich accountable/Cuong review pending.
AI inspected actual Slice1/1.5 Git/code/schema/history and generated focused plan,
forward V4, role-free registration, explicit Unicode password policy, restricted
onboarding, minimal Manager review, shared Google OIDC completion, tests and internal
contracts/traceability. Historical reports/PDF/UML preserved. Human review pending.
Sources:Spring official OAuth2 login/PKCE docs and Google official OIDC claims reference
linked in docs/api/uc01-google.md. Rejected automatic email linking, public ADMIN,
JWT URLs, promoting pending challenges, migration rewriting and custom OAuth.
Self-review corrected missing-subject handling, multi-role JWT claim validation,
saved-default tests, callback query logging and legacy-password/new-creation separation.
Automatic approval rejected optional live credential export/fingerprint; neither ran,
no workaround used. Existing account preservation uses synthetic V3 upgrade tests and
actual ADMIN sign-in. Full local gates and evidence are in the revision report;
provider simulation is explicitly distinct from unverified live Google.
No commits/PR/merge/full UC acceptance or other-member business implementation claimed.

## Final single-role recovery - 2026-11-25

Owner30560664/e9056ecb superseded simultaneous roles; Bich accountable/Cuong review
pending. Actual interrupted work was plan-only, not assumed complete. AI completed
single-role domain/DTO/JWT/React guards, radio onboarding/passive username-role header,
optional email with null-safe uniqueness query, V5/V6 and safe operator remediation,
meaningful regression/migration tests and current documentation. Existing Google,
Manager approval and CSRF architecture preserved. No new dependencies/business UCs.
Preflight found exactly10,14,15,16. Owner explicitly chose deletion; guarded transaction
returned only those IDs, committed and preserved other accounts. Rejected suggestions:
arbitrary role choice, silent role removal, historic migration rewriting, private hash
export and broad database reset. Synthetic test sequence and bounded-deletion array
cast were corrected; no negative test disabled. Actual final72backend/52frontend
quality results and live/browser evidence are in the single-role report. Prior reports
and academic sources retained. Live Google/human review/merge remain unclaimed.

## Shared Profile and dev ADMIN — 2026-11-25–26

Owner0552e11f requested the coordinated Identity extension; Bich accountable, Cuong
review pending. AI audited existing fixture/header/JWT/bootstrap/schema/config and
created the feature plan before code. Implemented owner-only profile/password/avatar
services, central identity mapper, V7, safe image decoder/persistent volume, shared
React Profile/menu and username-first optional-email bootstrap. Owner supplied secret
in ignored .env; no password value in reports/code. Sanitized exposed OAuth template
without printing/removing working local credentials; provider rotation remains needed.
Official TwelveMonkeys release/support sources informed the WebP-only dependency.
Rejected unrelated UC refactors, default-password hardcoding, automatic promotion/reset,
fabricated join dates, server-side URL fetching and broad cleanup/data resets.
Tests found/fixed password-notice redirect race, stale-response/session races and
transaction rollback cleanup; none disabled. Final88backend/68frontend checks passed.
Live API/Chrome and container persistence evidence is recorded in the current report,
separate from simulated Google tests. No commit/push/merge/full-UC acceptance claimed.

## CI Flyway lifecycle root cause — 2026-11-26

Owner requested focused/full comparison and original V6 SQL evidence, no commit/push.
Bich accountable; Cuong review pending. AI independently reproduced application-test
PASS alone and default88-test PASS, then reversed migration/application order using
actual default datasource to reproduce exactly7pending migrations/1failure.
Diagnostics showed PostgreSQL (no shared H2/DB_CLOSE_DELAY), dropped test schema
left in pooled search_path, public history1–7success. Local installed Hikari6.3.3
and Flyway11.7.2 source confirmed schema reset/default lookup behavior. Original V6
SQLSTATE23514/accountIDs3,4 is the intentional fixture conflict guard, not production
migration failure. Fixed test helper finally restoration of original schema/full
search_path, strengthened rollback/success/public-history regressions and useful
migration logging without weakening assertions. Ordered2-test regression and isolated application test pass; full Maven verify
passes88tests/0failures/0errors/0skipped plus Spotless/JaCoCo. Details are in the
current CI lifecycle report.
Rejected immutable SQL edits/checksum changes, skipping migrations/assertions, forced
context isolation or persistent database resets. Diagnostic pool-size1 trial exhausted
Flyway's connection needs and was discarded; no datasource/config change retained.
No other business/module changes or hosted CI success claimed; no commit/push.

## UC01 account-security enhancement — 2026-12-04

Sources: current owner attachment, explicit shared-contract/V12 approval and explicit
Mailpit local authorization; latest main921c55f; AGENTS/team/rules/plans/source/API/
trace and historical verification. Generated/edited: scoped identity session/OTP/
email/recovery/provider proof, auth/profile UI, tests, approved shared wiring and
forward V12, SMTP environment/local-only catcher, design/trace/setup/evidence.

Review: source ownership/security/locking/version/cookie/CSRF/OTP/privacy/legacy
compatibility and stale-response behavior were examined. Required human/Cuong review
remains pending. Rejected: mandatory registration verification, automatic Google
linking/local-password creation, device/session UI, business-module edits, destructive
Git/database/migration repair, second application stack and unrelated dependency fixes.

Observed baseline224 backend/185 frontend pass. Corrected full verification248 backend
and195 frontend pass, lint/build/Spotless/JaCoCo pass. Initial failures and corrections
are recorded honestly in the current report; no test was skipped or hidden. Final
focused security21 and frontend195 pass after targeted refinements. Restore-verified
canonical backup18 tables/156 rows matches all original hashes; Mailpit starts in
existing brewskill. New application rollout/runtime/browser acceptance is recorded
separately when observed. No live Google/external SMTP/hosted CI/approval/publication
is inferred, no branch/worktree/commit/push/PR is created, and whole UC is not DONE.

Final local checkpoint: canonical8080 upgraded to V12; original156 rows/18 tables,
old checksums and PostgreSQL container/mounts preserved. Actual Mailpit/API run
passes49 functional checks (70 including CSRF exchanges),0 failed. Actual browser
registration/login/onboarding/reload/email-link OTP/name update pass. Computer Use
then stopped because Windows browser URL confidence was insufficient for policy;
no full responsive/browser-reset/avatar/restart acceptance is claimed. Latest
Profile spacing/heading refinement passes lint/build and26 targeted frontend tests.
See the current report for open review/CI/external-provider/academic gates.
