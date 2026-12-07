# UC03 training enhancement business rules

## Integrated PR7 contract — 2026-12-07 (current)

Baseline `41b2dd967bcbce61e5ce41ca787b843c69114c9e`, owner-authorized PR7/UC03
integration. The current default schema is V13 Competency → immutable V14 Practice
→ V15 Training. Earlier dated V14 Training reservations and URL-write examples are
historical and superseded by this integration. No applied SQL history is rewritten.

Practice keeps the upstream managed JPEG/MP4 multipart workflow, private media,
Draft editing/replacement/deletion, own History and shared EvidenceMedia viewer.
Every multipart create (`POST /api/practice/evidence`, `POST /api/practice/drafts`)
requires scalar `programId`, `skillId`, optional `notes` and a `file`. Missing,
noninteger or nonpositive programId returns400. Unknown/duplicated scalar fields,
including forged participation references, return400. Draft edit accepts only
notes/file. Final `POST /api/practice/drafts/{id}/submit?programId={id}` explicitly
requires a valid programme; there is no JSON URL submission endpoint or fallback.

TrainingParticipationFacade derives programme/link/enrollment/activation references
from backend data in the existing transaction. New Drafts require an eligible ACTIVE
self-assigned programme but do not freeze unsubmitted references. Final submission
rechecks lifecycle, current enrollment activation, Skill availability and responsible
Trainer eligibility, then protects historical associations. A bound Draft cannot
silently change programme or activation; stale participation returns409. Legacy
unscoped Drafts can bind only during an explicit eligible new submission, never by
migration/inference. Owners may edit/delete their Draft after closure; cannot submit it.

Locks follow Programme → Evidence. Reused NOWAIT row locks plus refresh/rechecks
protect lifecycle and Draft mutation/submit/delete/assessment races. Only PENDING and
ASSESSED evidence contributes to submitted progress. Valid evidence submitted while
ACTIVE stays assessable after COMPLETED/CANCELLED/ARCHIVED by the current authorized
Trainer; all other scope/reference/privacy checks still apply. Its assessment updates
progress without changing lifecycle or issuing a certificate. Persisted legacy submitted
evidence/assessments keep null participation, retain prior authorized assessment/media
access and never contribute to programme progress. Scoped Trainer media/pending reads
require Training scope; non-owner Barista media remains403, unrelated Trainer404.

Practice reuses Training's actual paged ACTIVE self catalogue, required Skills and
validated deep links, with an empty state when no eligible programme exists. Drafts/
History load only when their tab is selected. Auth/transport/UI/storage/scoring remain
the existing implementations. Details and evidence are recorded in the
[integration verification](../../../.agent/reports/uc03-enhancements-verification.md).

Authority: owner-approved EN01–EN09 request/design on 2026-12-06, explicit
cross-module/private-storage/V14 authorization and the intentional UC04 mandatory
program contract decision on 2026-12-07. This extends FR03/report p11 and p18 and
BR01/BR02 without changing scoring, analytics or certification policies.

| Rule | Approved behavior |
|---|---|
| EN01 | DRAFT -> ACTIVE; ACTIVE -> COMPLETED/CANCELLED; COMPLETED/CANCELLED -> ARCHIVED. Backend validates every transition/version. Drafts are private and create no assignment notices. Archive preserves identities/history. |
| EN02 | Training materials contain theoretical knowledge and supplementary references only. Practical instruction is face-to-face. No lessons/quizzes/progression tracking. Notes are plain text; references are validated HTTPS; PDFs are private/authorized and validated as static documents. |
| EN03 | Progress = distinct required active Skill links with completed assessments / required Skill links. Repeated evidence/assessments never double-count. Scores, pass/fail and certification eligibility are separate. Unavailable required references produce unavailable percentages rather than false completion. |
| EN04 | Start/target are calendar dates; target >= start. UTC calendar days use the existing server Clock. Due Soon includes today through today+3. Deadline status never changes lifecycle or automatically rejects otherwise eligible evidence. Completion records actual completion date. Published deadline changes notify enrolled Baristas atomically. |
| EN05 | Duplicate into a new Draft identity with description/eligible Skills/theory materials and independent private document ownership. No enrollments, dates, evidence, assessments, scores, progress, certificates, notices, association IDs or versions are copied. Revalidate Trainer before publication. |
| EN06 | Preserve eligible account rules, Trainer scope, stable enrollment IDs, retirement/reactivation, reference protection and atomic notices. Selection spans supported pages/searches; select-all affects only the current eligible page. Counts expose only authorized active-program totals, never private outcomes. |
| EN07 | Apply actor scope before database search/filter/count/page. Sort and filters are allowlisted; ties use stable IDs. Manager-only Trainer filtering cannot broaden Trainer scope. Empty results remain real empty results. |
| EN08 | A Barista sees only current own published assignments and their authorized history/materials/progress. Drafts and peers remain inaccessible. Continue/Submit Evidence uses the real UC04 route with validated program/Skill context. |
| EN09 | In-app ASSIGNED/PUBLISHED/DEADLINE_UPDATED/COMPLETED/CANCELLED/TRAINER_REASSIGNED events commit atomically with their business write. One initial publication event per enrollment, no duplicate assignment event. Preserve immutable event timestamps and historical activations; suppress inaccessible destinations. |

Every NEW UC04 submission/resubmission requires a positive integer programId, an
ACTIVE program, current self enrollment, a currently linked available Skill and
eligible responsible Trainer. Missing programId returns400. Server derives and
persists program/Skill-link/enrollment/activation references in the same transaction
as protection and evidence. No unscoped fallback or client-supplied reference flags.
The Practice UI uses actual ACTIVE self-assigned programs and required Skills; no
eligible program means an empty state and no submission controls. Recheck the scope
at write time, including concurrent lifecycle changes.

Evidence validly submitted while ACTIVE remains assessable after COMPLETED,
CANCELLED or ARCHIVED by the currently authorized responsible Trainer. Retain every
role/reference/activation/privacy guard; the historical Barista need not remain
login-eligible for assessment of prior evidence. Its real assessment contributes to
progress, without automatic program transition or certificate issuance. Unsubmitted
drafts have no historical submission permission after closure.

Persisted legacy evidence/assessments retain null participation references and their
existing assessment workflow. Never infer or backfill a Training Program using
Barista+Skill, and never count that legacy data in a program's progress. The new
mandatory program request is an intentional owner-approved UC04 contract change,
not an authorization to rewrite old records or alter scoring rules.

[Implementation plan](../../../.agent/plans/uc03-manage-training-programs-plan.md),
[API](../../api/uc03-manage-training-programs.md),
[traceability](../../traceability/uc03-manage-training-programs.md).
