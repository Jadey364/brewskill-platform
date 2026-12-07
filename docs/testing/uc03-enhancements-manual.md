# UC03 EN01–EN09 manual verification

## Current integrated review8096 — 2026-12-07

Use http://localhost:8096, never reset/reuse8094 or8080. Local review credentials are
kept in ignored `work/uc03-upstream/credentials.json`; do not publish them. Use synthetic
Review Manager/Trainer/Barista/Peer. Filter programmes by `ENH PR7 Final` or
`ENH PR7 Review Espresso` (the latter includes the completed browser media workflow).

1. Manager: filter/sort/list, inspect Draft privacy, publish/close/archive confirmations,
   duplicate as a new empty Draft, extend deadline and check version conflict handling.
2. Inspect protected Skill/Trainer/enrollment changes in Edit; search Assign Baristas
   before capturing screenshots to exclude real cloned identities.
3. Add a static theory PDF through the file chooser; download it from the saved card
   and compare bytes. Browser upload/download now passed on integrated main41b2dd9.
4. Barista: own cards, 320px layout, Notifications and Required Skills. Follow Submit
   Evidence; Programme and Skill must preselect from the current ACTIVE assignment.
5. Upload JPEG, Save Draft, edit/replace with a real MP4, submit explicit programme,
   inspect own History/shared video. Check390px/768px layouts and no eligible programme.
6. Trainer: Pending Assessments, shared media, submit all existing criteria/score fields.
   Training progress updates without automatic programme closure or certificate.
7. Inspect Completed/Cancelled/Archived fixture programmes: old submitted evidence may
   still be reviewed; unsubmitted Drafts and all new submissions are rejected.
8. Test peer/unrelated Trainer/anonymous access via API; role navigation is not security.
9. Certification uses the existing explicit issue workflow and threshold80. The analytics/
   recommendations pages remain upstream placeholders; no full UC06 acceptance is claimed.

Current automated/browser details and limitations are in the existing
[verification report](../../.agent/reports/uc03-enhancements-verification.md).
The older8094 checklist below is historical and must not be run as a migration recipe.

Use the actual integrated gateway identified in the current verification report.
Run the owner-approved deployment only after backup/restore verification and normal
forward Flyway validation. Never repair/reset/out-of-order or rewrite migrations.
Use synthetic Manager, responsible Trainer, other Trainer, enrolled Barista and peer
Barista accounts. Do not place passwords/tokens/private evidence in reports.
Required source: current UC03 plan/API/business rules/traceability. This checklist
is an instruction set, not a claim that every case has already passed.

1. **EN01 lifecycle.** Create a named Draft with a responsible Trainer, optionally
   no dates/Skills/Baristas. Confirm no Barista visibility or notice. Edit it, enter
   Start/Target dates, select available Skills and eligible Baristas, then publish
   through confirmation. Verify one publication notice per initial enrollment.
   Complete/cancel/archive only through valid actions. Invalid/stale transitions
   must fail safely. IDs, evidence, assessments and historical associations remain.
2. **EN02 materials.** In Training Materials add/edit plain theory, an HTTPS
   reference and a static PDF. Test program-wide and linked-Skill scopes. Confirm
   HTML-like theory displays literally. Reject unsafe URLs, corrupt/encrypted/active
   PDFs, oversized files and unrelated/retired Skill links. Enrolled Barista can
   read/download published material; peer/Draft access is denied. Remove only after
   confirmation. File access always requires authentication and current scope.
3. **EN03 real progress.** Use two required Skills. Submit repeated evidence for one
   Skill and record an assessment through UC05. Progress is50%, not a duplicate
   count, regardless of its competency score. Completed assessment overrides pending
   evidence of that same required Skill. Assess the second Skill for100%. Compare
   Manager/assigned Trainer overview with Barista self-only rows. Check unavailable
   competency and no-data states; no certificate or program status changes.
4. **EN04 dates.** Reject target before start. Verify today/today+3 Due Soon,
   today+4 On schedule and yesterday Overdue using UTC dates. Extend only to a later
   deadline; compare the durable event snapshot/time. Complete and inspect actual
   completion date. Passing a deadline alone must not close the program or reject
   an otherwise eligible submission.
5. **EN05 duplication.** Duplicate a program with theory/PDFs. Review/edit the new
   name and open its new Draft. Confirm copied description/eligible Skills/materials,
   new IDs, no Baristas/dates/history/progress/notices. Remove a source PDF material
   and verify the duplicate's independent document still downloads.
6. **EN06 assignments.** Search, select multiple Baristas, select the current page,
   change page/search and confirm selections survive. Check selected count and active
   program counts within role scope. Review additions/removals before Save Changes.
   Referenced assignments cannot be removed; retirement/reactivation keeps stable
   enrollment identity and creates only the new activation notice. Test stale saves.
7. **EN07 full-result query.** Combine name/description search, status, competency,
   deadline and (Manager only) Trainer filters. Sort by name/creation/deadline in both
   directions and paginate. Counts and results cover all authorized records, not the
   displayed page. Reset criteria/page, test no matches and invalid query allowlists.
   Another Trainer's data must remain inaccessible even with a forged trainerId.
8. **EN08 Barista/Practice.** Inspect My Training Programs, trainer/dates/indicators,
   personal progress and material counts. Open Overview/Required Skills/Materials.
   Continue Training/Submit Evidence must open the real Practice route and preselect
   valid Program/Skill. Practice lists only actual eligible ACTIVE self assignments.
   With none, show an empty state and no submit controls. Missing programId returns
   400; peer/invalid association fails. Close the program in another session just
   before submit and verify the authoritative rejection and no false success.
9. **EN09 notices.** Observe publication, new active assignment, deadline update,
   completion, cancellation and permitted Trainer reassignment. Check recipient
   isolation, immutable timestamps, event-specific text, no duplicate initial
   assignment/publication, no draft notices, accessible closed history and disabled
   navigation after retirement. Failed/rolled-back business changes create no notice.

Test valid pre-closure pending evidence after COMPLETED/CANCELLED/ARCHIVED: the
current responsible Trainer can still assess it, progress updates, and new evidence
is rejected. A different Trainer remains denied. Previously stored legacy evidence
stays unassigned and follows its earlier assessment workflow without entering any
program progress. New legacy-style requests without programId must fail400.

Repeat representative flows at320,390,768,1440px, including long names, loading,
empty/error/retry states, keyboard tab/dialog focus/Escape and narrow action/table
layouts. Use two sessions to check stale versions and contested program/evidence
locks. Regression-check authentication/profile, competency creation, actual evidence
submission, assessment/scoring and existing analytics/certification behavior.

Record actual observations/screenshots/environment/commands in the verification
report. Owner acceptance, Cuong review, hosted CI and an authorized merged PR remain
separate official Definition-of-Done gates.
