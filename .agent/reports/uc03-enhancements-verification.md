# UC03 enhancement integration verification

## Canonical deployment completed — 2026-12-07 (current)

Owner request d749e3e4-67a8-44bf-98bc-07beef0aeb42 explicitly authorizes local
canonical deployment and necessary migration/backup/verification, superseding the
earlier8080 preservation-only restriction for this deployment. It authorizes no Git
staging/commit/push/PR/merge, new business scope or official DONE. UC03 stays IN_REVIEW.
Older integration-only statements about canonical V13 below are dated history.

### A. Actual application status

http://localhost:8080 now serves integrated baseline
41b2dd967bcbce61e5ce41ca787b843c69114c9e plus the unchanged verified unpublished
UC03 EN01–EN09 working tree. Same feature branch; no Git publication. The existing
brewskill Compose project was used; this is not a remapped8096 stack. New frontend
and backend were built from this source. Only backend/frontend were replaced;
gateway restarted to resolve new service IPs/load bounded routes. Original PostgreSQL
container7d2f23240981 and original volume remain mounted unchanged. All4 canonical
containers are healthy; database connectivity and same-origin gateway pass.

Backend image: `sha256:ad739f89b7ad4358ae78315eb51ed3d4117086b9c053976c26bde4e9e4e35480`.
Frontend image: `sha256:afee5e5a78df01bf0f5296c205c1f72b43be353fbddcfbda08299b3314c9295c`.
Actual deployed JS `/assets/index-DakyVau3.js` SHA256:
2a649583a07173ad3d31a21159a420ad2ee38653018651a8ca1ef239c155d8aa.
Application code/config/SQL hashes match the previously verified source; no new
enhancement, refactoring, dependency or production configuration edit was introduced.

### B. Database, verified backup and rollback

Actual pre-upgrade state was re-read: V1–V13,25 tables/324rows, including27 users,
4 Competency Groups,7 Skills and11 Training Programmes. Existing Practice evidence,
Assessments and Certificates each had0 rows; no preservation of nonexistent evidence
is claimed. Canonical had0 persistent avatar files and no managed Practice/PDF files.

Canonical gateway/backend writers were stopped for consistent database/file capture.
The backup includes custom PostgreSQL dump90513bytes, schema/history/data audits,
original persistent file-volume tar, old immutable images272658944bytes, actual full
container/Compose/environment/mount settings, .env and signing keys. Secrets/dumps/
media and helpers remain ignored, never copied into publication evidence.

Backup: `D:\HocTap\POSE\brewskill-platform\work\uc03-canonical-deploy\backup-20261207T123222Z`.
Final SHA256 manifest: `f69c67e8f4148d066bd35edb4b7f93b56e4d1a335546f9f1d1ccc2e672af1288`.
All manifest entries were reverified. Restoring into a NEW isolated volume reproduced
all25 tables/324rows and complete V1–V13 history exactly; file archives restored with
matching contents. The pinned previous backend started healthy against restored V13.
The old image archive's54 OCI blob digests/4 original image IDs were verified and the
archive actually loaded without altering the new canonical image tag. Private
`ROLLBACK.md` and `rollback.private.json` were recorded before canonical upgrade.

Rehearsal on the current canonical snapshot, separate project8098, applied normal
V13→V14 Practice→V15 Training with the exact new backend image. Original columns and
V1–V13 full history matched before accepting canonical upgrade. Normal canonical
Flyway then applied exactly2 migrations:

| History | Before | After | Checksum |
|---|---|---|---:|
| V1–V13 | Applied | Original full rows/history unchanged | All original values retained |
| V14 Practice | Absent | Applied successfully | -334316823 |
| V15 Training | Absent | Applied successfully | 438649592 |

Immediately after migration, before opening gateway/auth smoke, ALL original25-table
columns/rows and complete V1–V13 history matched. Expected additions include managed
media metadata/updated_date, Training lifecycle/material/event/participation fields
and constraints/indexes. Legacy participation is not inferred. No old Training14 was
active, no review database imported, no UC03 review accounts/programme fixtures imported.
No reset/delete/repair/out-of-order/manual history edit occurred. Existing account,
model, programme/assignment, criterion/score/certificate identities remain unchanged.

After normal login/browser smoke, business records still match. Only auth_request_limits,
identity_refresh_sessions and identity_refresh_tokens changed as expected for normal
login/refresh/logout; these are explicitly distinguished from business mutations.
Rollback was not needed/executed. Recovery would retain the upgraded original volume,
restore verified V13 into a NEW recovery volume and use pinned previous images/settings.
Any post-backup business writes must be reconciled before recovery switching, never
silently discarded. No existing volume is overwritten/deleted by that procedure.

### C. Storage, configuration and preserved reviews

| Canonical persistent volume | Path / result |
|---|---|
| brewskill_brewskill_postgres_data | Original PostgreSQL volume/container preserved |
| brewskill_brewskill_avatar_data | Original avatar volume,0 files preserved; nonroot writable |
| brewskill_brewskill_practice_media_data | New approved private Practice path,0 files; nonroot writable |
| brewskill_brewskill_training_document_data | New approved private Training PDF path,0 files; nonroot writable |

Backend runs UID100/GID101. Nginx config test passes: Practice52MiB route, exact
Training PDF11MiB route, generic API3MiB; Spring50MiB file/52MiB multipart bound and
CSP blob media remain. Existing DB/AUTH/Google/session/cookie/registration/bootstrap/
public-origin settings, .env and signing keys were preserved; normal CSRF/refresh
cookies were verified. Existing local HTTP cookie policy is unchanged; this is not
a TLS/production-provider deployment.

Both8094 and8096 retain all original container IDs/images/mounts, original DB and
storage volumes, business data hashes and full Flyway history; all8 containers healthy.
8094 remains old Training14 checksum786730326;8096 remains Practice14/Training15.
An already-open8096 browser session automatically rotated refresh-token history
(identity_refresh_tokens131→133 at comparison); every business table/history remained
identical. No review business write/deploy operation was performed. Existing188
verification-evidence files remained byte-exact. Temporary8098 rehearsal performed
all synthetic mutations; its containers/volumes are retained, then stopped for resources.

### D. Actual verification matrix

| Feature/check | Result | Evidence | Remaining issue |
|---|---|---|---|
| Build and actual8080 health/frontend/API/DB | PASS,4 healthy | Deployment JSON; source/image/JS hashes; private build log | Local runtime only |
| Backup/restore/old-image recovery readiness | PASS exact25-table restore + old backend healthy; archive load | Private manifest/ROLLBACK/rehearsal records | Actual rollback unnecessary |
| Normal V13→14→15 and original data | PASS both rehearsal/canonical | Full original-column/history comparison | No history repair used |
| UC01 existing ADMIN/MANAGER/TRAINER/BARISTA | PASS login, original IDs/roles, refresh/logout, CSRF and cookie flags |85 canonical smoke checks | External Google/SMTP live flows not exercised |
| UC02 models/catalogue | PASS authorized real workspace/groups/skills reads | Canonical smoke | No canonical model edit |
| UC03 EN01–EN09 | PASS real list/filter/sort/details/materials/progress/own-assignment/notices reads and UI | Canonical API/browser + full same-image isolated flow | No canonical lifecycle/material/assignment mutations |
| UC04 PR7 and mandatory participation | PASS own Draft/History/eligible selector reads and empty-state UI; JPEG/MP4/Draft replacement/submit/delete/privacy | Canonical smoke/UI plus311 isolated API checks | Canonical upload deliberately excluded |
| UC05 closed/legacy assessment and progress | PASS same-image isolated all3 closures, legacy null refs, scopes/locks and real progress |311+78 isolated API checks | Canonical had0 evidence/assessments; no synthetic submissions |
| Existing analytics/certification behavior | PASS unchanged actual AVG and explicit certificate eligibility/issue on isolated copy; canonical authorized reads | Extended78 checks and canonical smoke | No full unmerged UC06 claim; no canonical certificate writes |
| UC08 existing accounts | PASS Admin directory/statistics/details, other roles403 | Canonical smoke | No canonical account mutation |
| Browser canonical | PASS14 observed checks, real existing-role login/navigation/materials/progress/Practice states/logout | Canonical browser JSON/screenshots;0 console errors | Full mutating browser flow remains prior8096 evidence |
| Storage/gateway/logs | PASS nonroot writable, Nginx test,0 backend ERROR logs | Deployment JSON/private backend log | No canonical files existed for round-trip download |
| Review preservation | PASS business/history/container/mount identities | Deployment JSON | Natural8096 token rotation recorded separately |
| Unchanged-source quality gates | Prior306 backend/241 frontend pass; source hashes reverified | Existing integration quality evidence | Not rerun for deployment/docs-only work |

Rehearsal initially attempted API before its gateway was started and received connection
refused; after starting the separate frontend/gateway, complete311+78 checks passed.
No application fix or test assertion weakening was involved. Docker mount arrays were
compared by destination rather than unstable return order; identities remain exact.

Canonical evidence: [deployment/preservation](evidence/uc03-canonical-deployment.json),
[85-check smoke](evidence/uc03-canonical-deploy-smoke.json),
[browser](evidence/uc03-canonical-browser.json),
[Practice empty state](evidence/uc03-canonical-practice-empty.jpg),
[login page](evidence/uc03-canonical-login.jpg).
Same-image isolated mutating evidence: [311 checks](evidence/uc03-canonical-deploy-rehearsal-api.json)
and [78 checks](evidence/uc03-canonical-deploy-rehearsal-extended.json).

### E. Open gates and honest limits

No remaining local deployment failure, schema conflict or owner business decision.
Current production dependency audit still reports2 affected packages (1high/1moderate)
on unchanged React Router7.18.3, as documented in the earlier security analysis; no
unrelated dependency update was performed. Other-member review, hosted CI, owner-
authorized Git publication/merge and official DoD remain open. UC03 stays IN_REVIEW.
UC06 analytics/recommendation UI remains the source's foundation placeholder, not
an unmerged feature. Existing whole-object media/magic-byte/single-node limits remain.
Google OAuth/SMTP provider transactions, production HTTPS and canonical synthetic
upload/assessment/certificate mutations are not claimed as verified.

### F. Manual acceptance

Open http://localhost:8080 and sign in with existing authorized credentials. Do not
use the new8096 review usernames on canonical; they were not imported. Manager/Trainer:
Training Programs→existing programme→Training Materials/Progress; inspect lifecycle,
deadline and duplication controls. Barista: My Training Programs/Notifications/Submit
Evidence; only real eligible ACTIVE assignments populate the selector. An unassigned
Barista correctly has no submission form. Admin: existing user directory. Use8094/8096
for experiments; avoid changing canonical business data merely to demonstrate a feature.
The original8080 programmes remain; no ENH PR7 rehearsal programmes were imported.

## Integration-only verification before canonical deployment — 2026-12-07

Local integration and verification are complete; UC03 and UC03-UPSTREAM are IN_REVIEW.
Required reviewers remain Tran Nguyen Minh Cuong for cross-module/shared changes and
the project owner. No human approval, hosted CI, commit, push, new PR or merge is claimed.
The dated pre-PR7 report retained below is historical; its V14 reservation, test counts
and incomplete browser PDF steps do not describe this final baseline.

### A. Repository status and recoverability

- Previous baseline:09ba50e0363eb91101a7a7a91b2b5b93c51a90be.
- Fetched and final remotely rechecked main:`41b2dd967bcbce61e5ce41ca787b843c69114c9e`.
- Official origin:`https://github.com/Jadey364/brewskill-platform`.
- Merged upstream [PR7](https://github.com/Jadey364/brewskill-platform/pull/7):
  “feat: implement full UC-04 secure media upload, drafts, history and trainer media review”.
- Current branch:`feature/uc03-manage-training-programs`; HEAD is main41b2dd9 with
  all unpublished UC03/integration edits unstaged. No unfinished Git operation.
  Final file-level status:92 tracked modifications and89 untracked files (181 total),
  zero staged files; directory-collapsed porcelain counts are not file counts.
- Recoverable ignored backup:`work/uc03-enhancements/upstream-20261207T105024Z`:
 153 exact files (86 tracked/67 untracked), binary diff, empty staged patch, Git state,
 per-file SHA256s. Manifest SHA256:
 `ef54982d148fdd1d2a138e334385441544abc0d6fa364a2dfaf318cf657fb5e4`.
 Backup files were reverified. Three-way merges were prepared separately; advancing
 the ancestor feature ref/index changed none of814 checked working-file hashes.
 No reset/clean/stash, blind pull, checkpoint commit or live-file checkout overwrite.

### B. Actual upstream scope

Actual09ba50e→41b2dd9 diff:52 paths,2896 additions/968 deletions. Cuong adds managed
JPEG/MP4 up to50MiB, streamed private media storage and authenticated blob viewing,
Draft save/edit/replace/submit/delete, own submitted History, shared EvidenceMedia in
Practice and Trainer Assessment, multipart error translation, V14 media/status/source
schema, nonroot Docker directory/volume, Spring/Tomcat/gateway limits and CSP blob media.
Old JSON URL-write DTO/endpoint was removed upstream and stays retired. Existing URL
records remain readable/assessable. Upstream includes tests, operations and API docs.

The actual PR does not change scoring, criteria, analytics/certification implementation,
POM/npm lockfiles, CI or agent rules. UC06's separate remote branch is unmerged and
was not imported. Existing Assessment AVG analytics and explicit UC07 APIs are tested;
full analytics/recommendations UI/API remains foundation scope, not new UC06 acceptance.

### C. Conflict resolutions

The [plan](../plans/uc03-manage-training-programs-plan.md) contains all52 incoming paths
with upstream/local change, classification, resolution and required verification.
Three-way results:39 clean paths,12 textual-conflict paths (23 regions),1 modify/delete.
Clean merges also received semantic review; all conflict markers are resolved.

| File/module | Actual textual conflict | Upstream behavior | UC03 behavior | Final resolution/evidence |
|---|---|---|---|---|
| Practice entity/repository/service/advice | Yes | Media/Draft/History/cleanup | Mandatory active programme, participation, scoped review | One managed multipart workflow, combined DTOs/finders, authoritative refs, common NOWAIT lock; original7 Practice tests plus Training tests and API |
| PracticeEvidenceInput | Modify/delete | Removes JSON URL input | Old required programme deserializer | Retire obsolete DTO/local deserializer; every current API consumer uses multipart/query; no bypass |
| PracticePage/README, routes.test | Yes | Three tabs and shared media | ACTIVE self catalogue/deep links | Compose existing hooks/controls/shared Table; preserve all Draft/history actions;25 focused and241 full FE tests |
| Dockerfile/Compose/Nginx/Start-Backend | Yes | Private Practice media and52MiB chain | Private static PDF and11MiB route | Both private stores/config/limits, existing nonroot ownership; isolated8096 build/runtime |
| UC04 API | Yes | Multipart and Draft contract | Required programme scope | Explicit programme on create/final Draft submit; internal refs rejected; legacy preserved |
| V14 migration | Schema/version conflict, not a textual merge | Immutable Practice14 | Already-applied Training14 on8094 | Owner-approved archive + adapted Training15; actual checksums and retained data verified |
| Progress/Draft lifecycle | Semantic | Draft shares evidence table | Submitted-assessed progress only | Filter/index PENDING/ASSESSED; never count Draft, never silently rebind activation; closed Draft cannot submit |
| Assessment pending/media | Semantic | Reviewer roles and shared media | Current Training Trainer scope | Public facade guards for scoped records; prior submitted/legacy policy retained; scoring unchanged |
| application.yml | Clean textual merge required semantic repair | New multipart limits displaced session nesting | Existing valid servlet session security | Retain server.servlet.session; preserve both multipart/media limits and session config |
| Storage rollback | Semantic | Write then cleanup registration | Lifecycle/validation can fail | Validate notes first and register cleanup immediately after storage; orphan regression |
| Tests/docs/trace | Textual and semantic | Old V12/BR-gap snapshot, unscoped media fixtures | New programme/historical tests | Keep all assertions, real programme/media fixtures, supersede obsolete current claims and retain dated history |

### D. Preserved integrated functionality and schema

EN01 lifecycle/private Drafts; EN02 theory-only note/link/private PDF; EN03 actual
distinct assessed progress; EN04 UTC deadline/extension events; EN05 new empty-batch
duplicates with independent PDF ownership; EN06 paged assignment/protected history;
EN07 scoped filter/sort/full counts; EN08 self cards/required Skills/Practice navigation;
EN09 immutable typed notices remain in one consistent application. Practice keeps
all new upstream media/Draft/History/Trainer viewing. No score/criteria/analytics formula,
certification threshold or automatic status/certificate behavior changed.

All new evidence/Draft creation and final submission require eligible ACTIVE programme,
self enrollment and linked available Skill. Backend derives references; final submit
rechecks current activation and protects history. Bound Drafts cannot switch scope;
unsubmitted Drafts do not freeze assignments or count as progress. Personal Draft
edit/delete stays available after closure, submission does not. Explicit new submission
can bind a pre-existing unscoped Draft; no migration/background attribution occurs.
Persisted legacy PENDING/ASSESSED retains null refs and original authorized review.
Valid pre-closure submissions remain assessable after all3 closed states and update
progress; closure never grants unrelated reviewer access.

| Environment / migration | Observed result |
|---|---|
| Canonical8080 | V13,25 tables/324rows; all table row hashes unchanged after this integration |
| Old review8094 | Original Training14 checksum786730326; original containers/volumes retained, no new chain applied |
| New8096 | Separate project/PG5546/backend8097/private volumes; verified V13 restore then normal14→15 |
| V14 Practice | Exact main bytes and checksum-334316823, all4 media/source/status/submission checks present |
| V15 Training | Checksum438649592; reuses media columns/checks, excludes Drafts from progress partial index |
| Original Training14 | Archived outside Flyway locations, SHA256587BE54679E14FAD291983D745367B654297AB0816F17A1C851CD4C8102C72E0 |
| Retained V13 clone | Original25 tables/324rows equal after restore; original columns plus V1–13 history equal after migration |
| Fresh/other upgrades |10 real PostgreSQL migration tests, including fresh and0/8/9/10/12/13/14 targets, populated V13 and media Draft14 retention |

No existing migration was edited, no duplicate media schema/storage was introduced,
and no reset/repair/out-of-order/clean/schema-history modification was used. Original
V13 dump90513bytes SHA2562313D472A23CF3A2F6E09CE7BFBC6E0ED287A150D693EF1476B0461268A5A4E4.
See [archive history](evidence/migration-history/uc03-review-v14/README.md) and
[preservation evidence](evidence/uc03-pr7-preservation.json).

### E. Verification results on main41b2dd9

| Command / observation | Result |
|---|---|
| Java17 `mvnw.cmd spotless:apply verify` | BUILD SUCCESS;306 tests,0 failures/errors/skips;267 clean Java files; architecture tests and JaCoCo report |
| `npm ci` | Exact lock install passed; no dependency/lockfile upgrade |
| `npm run lint` | Passed,0 warnings |
| `npm run test:run -- --maxWorkers=2` |20 files/241 tests passed; unchanged assertions/timeouts |
| `npm run build` | Passed, production assets built |
| Isolated Compose config/build/up | Passed; four8096 containers healthy, separate private volumes |
| Main actual API acceptance |311 checks passed, including envelopes/roles, EN01–09, media/Drafts, all3 closed states |
| Extended actual API/DB acceptance |78 checks passed: legacy nulls, actual analytics AVG, manual certificate/threshold/roles, Programme and Evidence row-lock409 with Draft preserved, reference copy |
| Browser acceptance |21 recorded observations on real8096: JPEG→Draft→MP4 replace→submit→History→Trainer Assessment→50→100% progress, ACTIVE unchanged; scoped navigation/notices/confirmations |
| Previously incomplete PDF browser steps |PASS: file chooser upload then actual UI download,624bytes/SHA256 match; separate authenticated download also matched |
| Responsive |320px self/notifications;390px Practice/media;768px materials;1440px list/progress/assessment; observed page widths do not overflow |
| Browser console |No error logs on inspected integrated flow |
| Git diff/markers/docs |No unresolved operation/markers; final checks recorded with current quality evidence |

First unconstrained full frontend run under concurrent Java/Docker load had5 timeouts/
async-wait failures (236pass). Full2-worker rerun passed241 without weakening tests.
First actual API run passed287 checks before short-lived bearer expiry caused401;
IPv4 loopback avoided Windows localhost delay. A fixture-search name mismatch was
corrected; the complete fresh311-check run passed. These failed attempts remain in
ignored logs and are not counted as passing acceptance.

Raw sanitized evidence: [main API](evidence/uc03-enhancement-pr7-api.json),
[extended API](evidence/uc03-pr7-extended-api.json), [browser](evidence/uc03-pr7-browser.json),
[preservation](evidence/uc03-pr7-preservation.json), [quality](evidence/uc03-pr7-quality.json),
[dependency audit](evidence/uc03-pr7-npm-audit.json). Private dumps, credentials, tokens,
uploaded media and test-tool packages remain ignored under work/; no such data is published.

Screenshots: [PDF upload](evidence/uc03-pr7-browser-pdf-upload.jpg),
[Practice deep link390](evidence/uc03-pr7-practice-deep-link-390.jpg),
[shared video390](evidence/uc03-pr7-history-media-390.jpg),
[Trainer media review](evidence/uc03-pr7-assessment-media-1440.jpg),
[100% progress](evidence/uc03-pr7-progress-after-assessment.jpg),
[own programmes320](evidence/uc03-pr7-my-programs-320.jpg),
[materials768](evidence/uc03-pr7-materials-768.jpg).

Reused existing aggregate/version/locks, public identity/competency/Training ports,
downstream-owned progress adapters, auth/transport/hooks, shared UI and managed stores.
No duplicate upload stack or parallel programme-scoring pipeline. Upstream history/
Draft lists remain unpaginated with per-record label reads; very large media uses a
whole-object blob rather than Range streaming. Those existing scale limits are not
silently presented as solved by this integration.

Security reassessment on unchanged react-router-dom7.18.3 graph: `npm audit --omit=dev
--json` still reports2 affected packages (1high/1moderate), containing3 underlying
advisories. Reviewed2026-12-07 primary sources:
[SSR discovery DoS](https://github.com/advisories/GHSA-2rq8-3rm6-2w8f),
[Framework deserializer pollution](https://github.com/advisories/GHSA-qhgm-jj2j-75wj),
[RSC redirect XSS](https://github.com/advisories/GHSA-mjj8-rxh9-q8f5).
The deployed Vite client-side data router/static Nginx uses none of these server
Framework/RSC processing paths; no reachable exploit was demonstrated. The graph still
matches vulnerable ranges and audit is NOT clean. Audit proposes7.18.7; maintenance
upgrade/review remains a separate action. No unrelated upgrade or audit fix --force.

### F. Open gates and limits

No unresolved textual/schema/business integration conflict or missing owner decision.
Required Cuong review covers Practice/Assessment contracts, migrations/volumes/shared
configuration and protected historical associations. Hosted CI and owner-authorized
commit/push/PR/merge are not performed; publication is pending these gates. UC03 is
IN_REVIEW, never DONE. External full-resolution Class/Sequence approvals remain absent.
No full UC06 feature/analytics/recommendation UI is claimed; upstream placeholders
remain. Media validation remains magic-byte based, playback whole-file/no Range;
native Play was not clicked, though decoded video first frame/1-second duration were
visible. Browser verified confirmation surfaces; API/backend verify persistence and
race/closure/privacy branches. Dependency findings above remain recorded.

### G. Manual review

Open http://localhost:8096. Synthetic role credentials are in ignored
`work/uc03-upstream/credentials.json` (not copied into this report). Review Manager:
filter `ENH PR7 Final`; inspect lifecycle, duplication, assignment and materials.
`ENH PR7 Review Espresso` has real browser PDF and completed MP4 Assessment,100%
progress while ACTIVE. Review Barista: My Training Programs→Required Skills→Submit
Evidence; upload JPEG/MP4 or Save Draft, inspect History/notices. Review Trainer:
Pending Assessments→media→assessment, then Training progress. Closed fixtures retain
old evidence and reject new/Draft submissions. Keep8094/8080 intact. Follow the
[updated manual guide](../../docs/testing/uc03-enhancements-manual.md).

## Historical pre-PR7 verification snapshot (baseline09ba50e)

# UC03 EN01–EN09 implementation verification

Date: 2026-12-07 (Asia/Saigon). Owner: Vo Nguyen Ngoc Bich. Required reviewer:
Tran Nguyen Minh Cuong. Status: implementation review; official UC DoD is open.
This report describes uncommitted working-tree changes, not a published release.

## A. Repository and authority

Final baseline: `09ba50e0363eb91101a7a7a91b2b5b93c51a90be`, main after upstream
UC02 PR9. Initial implementation baseline was freshly fetched
`eb34ff7d04e3aee196446dbc9a1fad600083d93a`. The final remote recheck found main's
advance and the existing `feature/uc03-manage-training-programs` was safely
fast-forwarded again, preserving all upstream UC02 code. Original UC02 `dd9ac9a`
remains intact. Its exact V13 is now part of main, unchanged; main has no V14.
V14 remains the owner-reserved UC03 forward migration. No commit, push, PR creation,
PR merge, stash or reset was performed. The working tree is intentionally dirty.

Before synchronization, all151 changed/untracked files were copied with verified
SHA256s into ignored `work/uc03-enhancements/pre-main-09ba50e`; a binary diff and
manifest were retained. Only this task's84 tracked edits were temporarily restored;
the identical untracked V13 was held safely, then supplied by main. A three-way apply
recovered UC03. Nine tracked paths overlapped: seven conflict regions preserved both
documentation additions and the forward migration14 expectation; SkillRepository
and TASKS merged cleanly.141 nonoverlapping files matched their backup contents.
The index is unstaged, no conflict markers/unfinished operation remain. This was a
safe fast-forward synchronization, not an extra publication/merge commit.

The owner's request in attachment `21b62ebd-b58b-4722-97d3-324abc2d6040`, subsequent
scope approvals and mandatory-program UC04 decision authorize this implementation.
The HTML prototype supplies design reference only. Project instructions, report-derived
academic sources and current code informed the
[plan](../plans/uc03-manage-training-programs-plan.md). Original full-resolution
external Class/Sequence sources remain unavailable; no new academic approval is claimed.
The [business rules](../../docs/requirements/business-rules/uc03-training-enhancements.md),
[API](../../docs/api/uc03-manage-training-programs.md) and
[traceability](../../docs/traceability/uc03-manage-training-programs.md) record the adaptations.

## B. Enhancement matrix

“Implemented and verified” below means local functional evidence. It does not close
hosted CI, Cuong review, merged-PR or deployment acceptance gates.

| ID | Enhancement | Implementation status | Frontend | Backend | Database | Tests | Remaining issues |
|---|---|---|---|---|---|---|---|
| EN01 | Lifecycle | IMPLEMENTED AND VERIFIED locally | Draft/publication/close confirmations, valid actions | Versioned graph, transaction locks, closed submission denial, historical assessment | V14 lifecycle/date constraints | Real API all three closed states; DB lock/rollback tests; official review open | Cuong review, hosted CI and merge remain |
| EN02 | Theory materials | IMPLEMENTED; BROWSER PDF CHECKS PENDING | Real note/link/PDF editor, read-only Barista view | Scoped metadata, bounded structural PDF validation, private download, rollback/file ownership | V14 materials, restrictive refs | Real API upload/download and independent copies; browser chooser/download completion unavailable | Browser PDF completion; Cuong review/CI/merge |
| EN03 | Real progress | IMPLEMENTED AND VERIFIED locally | Management aggregates and self Skill states, batch card progress | Distinct assessed participation links; no inferred legacy attribution, scores or certificates | Nullable evidence/assessment participation refs, indexes | Actual50% from real assessment, duplicate submissions count once, closed evidence updates100%; self privacy | Cuong review, hosted CI and merge remain |
| EN04 | Dates/deadlines | IMPLEMENTED AND VERIFIED locally | Start/target/actual dates, indicators and extension confirmation | UTC calendar days, inclusive3-day Due Soon, versioned extension/notice | V14 start/actual dates; existing target retained | Browser extension persisted; overdue ACTIVE still submits; boundary/rollback tests | Cuong review, hosted CI and merge remain |
| EN05 | Duplicate | IMPLEMENTED AND VERIFIED locally | Contextual copy dialog, new Draft edit route | New identity, independent private PDF copies; no enrollment/dates/history | Existing aggregate/material tables | Browser Draft20, API source-document removal leaves copied bytes intact | Cuong review, hosted CI and merge remain |
| EN06 | Bulk selection | IMPLEMENTED AND VERIFIED locally | Paged Map selection, current-page select-all/mixed state, additions/removals confirmation | Eligible identities, batch scoped assignment counts; stable retirement/reactivation | Existing protected associations retained | Actual selection/save/publish UI; API retained enrollment ID; frontend cross-page tests | Cuong review, hosted CI and merge remain |
| EN07 | Search/filter/sort | IMPLEMENTED AND VERIFIED locally | Existing list with filters/reset/allowlisted sort | Full-result scoped query/count/statistics before pagination | Status/deadline index | Real API filters/sort/counts/Trainer denial; integration and frontend coverage | Cuong review, hosted CI and merge remain |
| EN08 | Barista experience | IMPLEMENTED AND VERIFIED locally | Self cards/history, theory/Skill tabs, actual Practice deep links | ACTIVE/current enrollment/available Skill rechecked at submission | Server-derived immutable participation refs | Actual UI program12/Skill18 preselection and successful submit; no unscoped fallback | Cuong review, hosted CI and merge remain |
| EN09 | Notifications | IMPLEMENTED AND VERIFIED locally | Recipient event list, stable times and scoped destinations | Six persisted event types, transaction/event uniqueness | V14 typed event/version/target snapshot | Actual recipient API/UI; no Draft notice; retired destination unavailable; rollback coverage | Cuong review, hosted CI and merge remain |

## C. Reuse and architecture review

Reused the existing Training aggregate, ORM version, lock order, stable enrollment/
Skill associations, retirement/activation history, participation facade, identity and
competency catalogs, Clock, notice repository, pagination, frontend auth/transport,
read hook, form, list/details pages, selectors and shared UI primitives/design tokens.
No new global state, transport, auth/session infrastructure, score formula, analytics
pipeline, certificate issuance, media evidence upload system or parallel prototype.

New feature components have distinct responsibilities: ProgramActions coordinates
versioned confirmations; MaterialsPanel owns theory/PDF editing; ProgressPanel renders
aggregate/self states; Filters and Notifications extend existing lists/dialogs. All
reuse shared Button/Card/Input/Select/Dialog/Table/etc. Existing form/dialog placement
avoids nested forms. The Practice page uses the existing UC04 submit service with an
authoritative Training selector instead of the old global Skill selector.

Training owns progress provider ports; Practice/Assessment implement queries against
their own persistence. Training never imports their DAO/entity/implementation packages.
Management payloads contain aggregate rows rather than Barista-by-Skill detail; self
cards are loaded through one batched read. Identity/competency reads and selector
counts are batched on the backend. The pre-existing management competency dictionary
still performs one group request plus a request per group; the new UC02 workspace
includes global usage/rubric data beyond a Training selector's needs, so it was not
substituted silently. This existing frontend fanout remains a scale limitation.
Detail progress traverses required links in memory; its maximum
1000-by1000 bounds are not a production load-test result.

PrivateTrainingDocuments is new because the project has private avatar storage but
no reusable private training-document service. It follows existing local private-file
configuration/ownership patterns. PDFBox3.0.8 parses structure; it is not a malware
scanner. Files are bounded10MiB/100pages; encryption/forms/scripts/actions/attachments
are rejected. Random private keys never appear in transport. New files are deleted
on rollback; replaced/removed files after commit; duplicate owns separate bytes.
Filesystem and DB cannot be crash-atomic; an OS/process crash can leave an unused
file requiring operational cleanup. This does not expose a public document route.

The final scoped self-review covered API fanout, authorization, locks, N+1 risks,
duplicate infrastructure, imports, dead code, prototype/sample business data,
navigation, styling, private storage, migrations and regression scope. Existing
Practice native identity/competency lookups were preserved without unrelated refactoring.
One misleading shared footer now identifies the real Practice page as Practice Evidence.
See the [exact changed-file inventory](uc03-enhancements-file-inventory.md).

## D. UI evidence

Actual browser: isolated gateway8094, real login/API/PostgreSQL, synthetic review
accounts and business fixtures. No mocked browser responses. Full-page screenshots
of fixed dialogs can show different background scroll positions; viewport screenshots
are supplied for representative tablet/mobile layouts.

| Screen / flow | Actual evidence |
|---|---|
| Manager list | [1440px list](evidence/uc03-enhancement-manager-list-1440.jpg) |
| Create Program | [Trainer create form](evidence/uc03-enhancement-create-1440.jpg); actual minimal Draft21 created |
| Edit Program | [Assignment confirmation](evidence/uc03-enhancement-edit-confirmation.jpg); Draft20 saved/published |
| Program Details | [Overview](evidence/uc03-enhancement-details-1440.jpg) |
| Lifecycle | [Confirmation dialog](evidence/uc03-enhancement-lifecycle-dialog.jpg); actual Draft20 publication; all closed transitions through API |
| Materials | [Management](evidence/uc03-enhancement-materials-manager.jpg), [Barista768px](evidence/uc03-enhancement-materials-768.jpg), [Trainer390px](evidence/uc03-enhancement-trainer-materials-390.jpg); actual theory save on Draft21 |
| Deadline | [Extension dialog](evidence/uc03-enhancement-deadline-dialog.jpg); later actual confirmation persisted target2026-12-18 |
| Duplicate | [New Draft dialog](evidence/uc03-enhancement-duplicate-dialog.jpg); actual Draft20 |
| Assignment | [Mixed selection/counts](evidence/uc03-enhancement-assignment-dialog.jpg) |
| Progress | [Actual management50%](evidence/uc03-enhancement-progress-1440.jpg), [self Skill states](evidence/uc03-enhancement-required-skills.jpg) |
| My Programs | [Desktop](evidence/uc03-enhancement-my-programs-1440.jpg), [320px](evidence/uc03-enhancement-my-programs-320.jpg) |
| Notifications | [Persisted events](evidence/uc03-enhancement-notifications.jpg) |
| Practice integration | [Preselected context](evidence/uc03-enhancement-practice-deep-link.jpg), [390px success](evidence/uc03-enhancement-practice-390.jpg) |
| Theory reader | [320px literal markup](evidence/uc03-enhancement-theory-dialog-320.jpg) |

[Browser observations](evidence/uc03-enhancement-browser.json) distinguish11 passed
observations from2 unavailable PDF browser steps. No document horizontal overflow
was observed at320px My Programs,390px Practice/Trainer materials or768px Barista
materials. Native date inputs required committed keyboard changes in the browser
automation; their displayed/submitted dates were checked before confirming.

The HTML file URL was blocked by browser security; its supplied source was inspected
as design reference. It was not served elsewhere to bypass the block. Pixel-identical
visual comparison is not claimed. A full assistive-technology/device matrix is pending.

## E. Verification and retained data

Java17, Maven wrapper, PostgreSQL17/Testcontainers, Node/npm/Vite/Vitest, Docker Desktop.
Initial baseline evidence was278/225/284. Final09ba50e verification passed all291
backend tests,237 frontend tests and315 real API checks. The full backend run then
reported only CRLF formatting in TrainingMigrationTest; Spotless normalized that
one file without a logical change (verified against the previously passing source).
The post-format migration8-test Maven verify completed BUILD SUCCESS with all gates.
Local logs/dumps/credentials are ignored under `work/uc03-enhancements`; none are
publication artifacts. Final quality-gate results and retained-data checks are also captured in the
[sanitized machine-readable summary](evidence/uc03-enhancement-quality.json).

| Command / check | Observed result | Nature / limitation |
|---|---|---|
| `npm ci` | PASS; existing dependency audit findings | Lockfile unchanged |
| `npm run lint` | PASS on09ba50e | No disabled ESLint rules |
| `npm run build` | PASS,145modules on09ba50e | Existing UC02 UI and final Practice footer included |
| `npm run test:run -- --maxWorkers=1 --testTimeout=15000` | PASS,237/237 across20files |275.61seconds; existing business assertions preserved |
| Java17 `mvnw.cmd verify` |291/291 tests PASS,0skipped; subsequent CRLF-only Spotless failure | Real PostgreSQL/Testcontainers; architecture passed; formatting fixed as described below |
| `mvnw.cmd -Dtest=TrainingMigrationTest verify` | BUILD SUCCESS,8/8 after newline normalization | No skipTests; Spotless263files clean; JaCoCo report generated; package verified |
| `docker compose config --quiet` | PASS | Configuration only, no canonical deployment |
| `git diff --check` | PASS | Existing CRLF normalization notices are not whitespace failures |
| Real gateway API harness | [PASS,315 checks on09ba50e](evidence/uc03-enhancement-main09-api.json) | HTTP/envelope/domain assertions, not315 independent use cases; initial284-check evidence retained |
| Browser acceptance |11 PASS observations,2 NOT VERIFIED PDF steps | Actual integration, no full browser/device matrix |
| Fresh and retained migrations | Real clone V13→V14 PASS | All original columns/25tables and V1–V13 history identical before/after migration |
| Source DB before/after |25tables/324rows: no count/hash difference | Read-only audit; canonical stillV13 |
| `npm audit --omit=dev --json` |2 findings:1high/1moderate | Existing React Router7.18.3 graph; no dependency upgrade in this scope |

The first final Maven attempt inside sandbox could not access Docker pipe and was
stopped; it is not a passing integration run. The authorized rerun uses real Docker.
The API harness initially checked all six notice types in one recipient; the original
Barista correctly had no new ASSIGNED event. Corrected coverage combines the two
authorized recipient lists, where the newly reactivated peer received ASSIGNED.
It did not create a duplicate event or change product behavior to satisfy the harness.

Post-sync main09 initially ran290/291 backend and236/237 frontend successfully.
The UC02-specific V12→V13 test accidentally applied all future migrations, so its
history assertion included V14. It now targets13 explicitly, preserving every
old-row/checksum assertion; TrainingMigrationTest covers retained13→14 independently.
The shared profile test dispatched Escape before routed React effects were committed;
async act now completes the opening click before unchanged open/Escape/outside-click
assertions. The isolated16-test profile file and final full237-test suite passed. Neither change alters auth,
scoring, applied SQL, expectations, skips or test-file timeouts. Final full291/237 suites passed; the only
remaining full-verify formatting failure was repaired with the successful8-test
post-format verify. The normalized migration test equals its earlier passing source.
The main09 API harness's fresh fixture prefix also required a matching encoded search;
it resumed after117 successful checks without replaying business writes.

The source database was dumped read-only, restored into separate review volumes,
and compared across every table before fixtures. Backup SHA256:
`24595E4793FB7873F84C3271FC96A28861178FEFE71DB88AD3C7EFB539AA74B7`.
Normal Flyway then applied V14; original25tables/columns and V1–V13 history remained
equal. V13 checksum `-1581042531`; exact SQL SHA256
`CE03B34BFA282237B632C266BE11C22F64D7983894FDECC60298AB41B758B97B`.
V14 clone checksum `786730326`. No reset/repair/out-of-order/history rewrite.
Canonical8080 and its database/volumes were preserved; review8094 has separate volumes.

Real tests cover submission/closure contention, stale versions, invalid transitions,
Draft privacy, current Trainer/Barista scope, safe PDF and file/DB rollback, notice
rollback, distinct progress, unavailable competencies, legacy assessment retention,
enrollment reactivation and full-result query filters/counts. New scoring input still
flows through existing criteria/scoring logic; totalScore0 can complete an assessment
without implying competency achievement. Legacy evidence remains unassigned and is
excluded from program progress; valid program evidence assessed after closure updates
progress without changing status or creating a certificate.

## F. Contracts, migrations and shared files

- UC04 `POST /api/practice/submit`: valid integer positive programId is required.
  Missing/malformed/nonpositive/forged reference inputs fail400. Training resolves
  current enrollment/link/activation itself within the write transaction. No fallback.
  Existing stored evidence/public response remains preserved; nullable references are
  authoritative only when persisted by the backend.
- Practice/Assessment participation snapshots and Training-owned progress ports are
  the narrowly authorized Cuong-module changes. Assessment replaces evidence discovery
  with the locking scope guard and records refs; scoring/criteria/analytics/certification
  algorithms remain unchanged. Legacy assessment retains its previous authorization.
- Training adds versioned lifecycle/deadline/duplicate/material/progress routes and
  compatible expanded DTOs, scoped filters/statistics/assignment counts, self card
  progress and typed notices. Exact API/security/error semantics are in the contracts.
- V13 exact carry-forward plus V14 forward schema only. Existing V1–V12 SQL untouched.
  V14 adds material/date/lifecycle/event fields and nullable participation references
  with restrictive FKs/checks/indexes. No inferred legacy backfill or destructive delete.
- Shared SecurityConfig has exact route matchers. POM adds PDFBox; existing transport/
  package lock remain. Application/env/start script/Dockerfile/Compose configure a
  private document directory/volume. Only exact Nginx PDF routes allow11MiB bodies;
  existing generic API limit remains3MiB, application document limit10MiB.
- Frontend shared layout change labels the actual Practice route correctly. No global
  styling, auth, analytics or unrelated UC behavior changes. Detailed file reasons
  are in the inventory.

## G. Remaining gates and decisions

No unresolved product decision remains for mandatory new program participation or
post-closure assessment: the owner answered both explicitly. UTC calendar-day policy,
inclusive3-day Due Soon, static bounded PDFs, an operational cap200materials/program
and snapshot-based progress are documented implementation choices. The200 cap is
a bounded-resource choice without a separate numeric owner requirement. No automatic
certificate/status decision was invented.

Required before official DoD/rollout: Cuong review of Practice/Assessment/shared
contracts, storage/volume/PDF parser and V13/V14 sequencing; hosted CI; approved PR
and merge; canonical deployment authorization/backup rehearsal; original academic
diagram review. Existing V13 environments need the exact V13 file in the deployment
chain. An environment with a different already-applied V14 must stop for coordination.

The earlier frontend cold async lookup failure is retained as a test-run observation;
the initial full225-test suite passed without modifying the Competency test or timeout.
The final main09 suite subsequently passed237/237 with the disclosed profile-harness fix.
Browser PDF chooser/download completion and complete keyboard/screen-reader/device
matrix remain explicitly unverified. Production load/large PDF fuzzing, antivirus,
power-loss orphan cleanup and external-storage deployment were not claimed. Existing
React Router audit findings require maintainer disposition; no blanket security-clear
claim. The final frontend is rebuilt separately for review8094 after its production
build and237-test pass. Temporary fixtures exist only in the isolated clone.
The post-sync browser reconnection timed out; initial-phase screenshots remain valid
UC03 evidence because its UI source was preserved, but a complete final-baseline
browser replay is not claimed. Main09 uses a freshly built real gateway/API runtime.

## H. Manual review

Use `http://localhost:8094` for this isolated implementation. `http://localhost:8080`
is the preserved earlier runtime. Review credentials are local-only in ignored
`work/uc03-enhancements/credentials.json`; never paste them into reports or Git.
Accounts: `uc03.review.manager`, `.trainer`, `.other-trainer`, `.barista`, `.peer`.
All existing UI login rules still apply; this is not fake role switching.

Use the [EN01–EN09 checklist](../../docs/testing/uc03-enhancements-manual.md).
Start with Manager Training Programs and filter ENH Review. Espresso12 has real50%
progress, source theory/PDF and enrolled Review Barista. Completed15/Cancelled16/
Archived17 each have100% post-closure assessment and no new-submission permission.
Draft13 is private/empty; Duplicate14 has independent documents; Overdue18 remains
ACTIVE. Browser Batch20 was copied/assigned/published through real UI; Trainer Draft21
was created and received a real theory note through UI. These are review fixtures.

The complete post-sync API replay uses a distinct `ENH Main09 Review` cohort:
Espresso22, private Draft23, duplicate24, Completed25, Cancelled26, Archived27,
Overdue28 and Coach Update29. It passed315 HTTP/envelope/domain checks on the
freshly built09ba50e runtime. Use this cohort for final-baseline API/manual checks;
the earlier cohort remains available to correlate the actual screenshots.

As Barista open My Training Programs → Continue Training → Required Skills → Submit
Evidence, confirm preselected Program/Skill and submit a new synthetic URL. As current
Trainer assess existing pending evidence with the original Assessment UI, then inspect
real progress. Other Trainer/peer must not gain source-program access. Check notification
history, filters/reset/pagination, bulk selection and mobile layouts. Specifically
repeat PDF upload/download in a normal browser to close the two automation limitations.
Do not point review helpers at canonical volumes or remove source data.
