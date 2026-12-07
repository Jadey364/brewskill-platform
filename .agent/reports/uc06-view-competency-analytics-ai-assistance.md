# UC-06 — AI assistance log

**Date:** 2026-12-07 · **Owner:** Trần Nguyễn Minh Cường · **Reviewer:** Bích (pending)

## Sources read
Report p14–15/p18; FR-06/BR-03; owner-locked scoring decisions 2026-12-05;
TEAM_ASSIGNMENTS; .agent rules/templates; UI Design System; current identity,
competency, training, practice, assessment, certification sources and tests;
UC-04 merge contents; Flyway history; actual console logs supplied by the owner.

## Assistance
Implementation design, Java/React code, 17 backend tests, merge-impact evaluation,
clock-skew diagnosis, test-setup repair, and this documentation set.

## Defects found by real checks (not assumed)
1. Docker VM clock +1.3–1.5 s vs host broke the 1-second registration fixture;
   proven by tight bracket + limiter source; resolved by Desktop restart, not by
   editing Bích's test. Two earlier hypotheses ("intermittent/load", "no skew")
   were explicitly withdrawn when evidence contradicted them.
2. Node-22 global storage shadowing jsdom → 33 cascading frontend failures;
   first plain-object adapter bypassed Storage.prototype spies (caught by an
   isolated run + source read); final prototype-based repair → 224/224.
3. UC-05 pending-list stale refresh: root cause confirmed from source (effect keyed
   on identical notice string). Recorded as O-3; **not** fixed inside UC-06.
4. Invalid-range manual observation inconsistent with a 400 (empty state implies
   200); flagged as O-1 with a precise repeat instead of being reported as passed.
5. Guide's stale program-filter expectation (77.5/1) corrected to post-re-assessment
   90.0/0; owner's observed values were right.

## Rejected suggestions / scope
Editing/disabling/widening identity tests; hiding the destructive reset or claiming
data preservation; asserting unobserved Manager/frontend passes; patching UC-05
inside the UC-06 diff; renumbering applied migrations; any commit/push/PR/merge.

## Validation
Backend 285/0/0/0; frontend lint/224/build; fresh V1–V14; manual light pass
reproduced 76.3→82.5, history 79.0, program 81.7, scope/denials, draft exclusion.
Open items O-1…O-8 in the verification report.
