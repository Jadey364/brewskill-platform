# UC-06 — verification report

**Date:** 2026-12-07 (Asia/Saigon) · **Owner:** Trần Nguyễn Minh Cường
**Reviewer:** Võ Nguyễn Ngọc Bích — pending · **Status:** IN_REVIEW (not DONE)
**Identity:** working tree on `feature/uc06-competency-analytics` after the
owner-executed merge of `origin/feature/uc04-submit-practice-evidence`; at last
recorded `git status` the merge was staged but **unconcluded**.
**Environment:** Windows, Docker Desktop (engine 29.9.3 after update), PostgreSQL
17.12, Java 17.0.21.1, Node 22-line (experimental localStorage accessor), Vitest
4.1.12 / Vite 8.3.5, gateway http://localhost:8080.

## 1. Automated gates (post-merge, observed)
| Check | Command | Result |
|---|---|---|
| Backend full | `.\mvnw.cmd --batch-mode verify` | **285 run, 0 failures/errors/skipped**, BUILD SUCCESS 17:52:35+07. 261 baseline + 17 UC-06 + 7 UC-04 practice. Spotless 258 files clean; JaCoCo 222 classes; JAR repackaged. |
| UC-06 backend subset | (within above) | `CompetencyScoringTest` 5, `AnalyticsValidationTest` 4, `AnalyticsIntegrationTest` 8 — all green on merged code. |
| Frontend | `npm ci` + `npm run check` | ci: 220 packages (6 inherited audit findings: 4 mod/1 high/1 crit). lint 0 warnings; **224/224 tests, 18 files**; vite build 157 modules (`index-n7uBrhbz.js` 489.60 kB / gzip 143.60). |
| Compose / health | `config --quiet`; `up -d --build`; `/api/health` | pass; 4 services healthy; UP; fresh **V1–V14** applied incl. `14 practice evidence media`. |

**Correction (standing):** an earlier entry claimed "frontend PASS 224/0" before it
was observed; that claim was withdrawn. The first genuinely green frontend run is
18:39 after the setup repair below.

## 2. Environment incidents (honest record)
- **Clock skew:** Docker VM clock measured +1.313…+1.527 s ahead of host (5 tight
  `docker exec` samples). `RegistrationRateLimiter` compares the host `Clock` while
  the fixture wrote DB `now()−1s`, so `RegistrationIntegrationTest:204` failed
  deterministically. Docker Desktop update/restart (29.5.3→29.9.3) resynced the VM
  clock; focused 9/9 then full 285 green. **Fixture fragility escalated to Bích;
  no identity source/test edited.** An earlier "no measurable skew" probe was
  over-claimed (13.2 s bracket) and is superseded.
- **Destructive dev reset (owner-executed):** `docker compose down -v --rmi all`
  deleted the PostgreSQL/avatar volumes and images. All prior local accounts and
  pre-merge UC-06 manual data were lost; `.env`/keys/Git preserved. The live DB took
  the **fresh** V1–V14 path; retained-data upgrade coverage is via disposable
  Testcontainers tests only. Pre-merge Steps 8–18 remain valid historical evidence
  of the pre-merge build, not of this runtime. No data-preservation claim is made
  for this deployment.
- **Shared test-setup repair:** Node-22's experimental global storage shadowed
  jsdom's; hooks threw, cleanup aborted, DOM/providers leaked (33 failures).
  First plain-object adapter fixed 32 but bypassed `Storage.prototype` spies
  (blocked-storage test failed in isolation — adapter-introduced, confirmed from
  test+product source). Final repair aliases genuine Storage or installs fallback
  methods **on `Storage.prototype`** with per-instance WeakMap stores → 224/224.
  `frontend/src/test/setup.js` is Cường-owned shared infra; **Bích review required**;
  disclosed explicitly, not hidden in the UC-06 diff.

## 3. Manual acceptance — post-merge light pass (owner-observed, this build)
Data: cuong1/barista1, cuong2/barista2, cuong3/trainer1, cuong4/trainer2; groups
Espresso Preparation (Dosing, Extraction 0–100) and Milk Steaming (Latte Art 0–100,
Milk Texturing 1–5); program Espresso Foundations (trainer1; Dosing+Extraction;
both baristas). Evidence via the **new UC-04 upload form** (JPG/MP4); all media
rendered in History and inside the assessment dialog.

| Check | Observed |
|---|---|
| Initial profile | Overall **76.3**, target 80.0, assessed 4, gaps 2, assessments 4; groups 77.5/75.0; gaps Milk 20.0 then Extraction 15.0; history 2026-12 **76.3** (4); recommendations Milk HIGH / Extraction MEDIUM with exact reason/action text |
| Latest wins | Extraction re-assessed 90 → overall **82.5**, gaps **1**, assessments **5**, Espresso **90.0**, history **79.0**, only Milk recommended |
| today/today | 82.5 / 5 unchanged |
| future-from (12/08) | exact empty state; recommendations still shown with unfiltered notice |
| Program filter | **90.0 / 2 skills / 0 gaps / 3 assessments / history 81.7**; radar text fallback (<3). (Guide's earlier 77.5/1 expectation was stale pre-re-assessment; observed values correct.) |
| Reset | 82.5 / 1 / 5 restored |
| Trainer scope | trainer1: 2 in scope, 1 assessed, avg 82.5, 1 open gap; cuong1 82.5 **Needs practice** (gap-based status), cuong2 No data. trainer2: 0 / “No Barista in scope” |
| URL denials | barista→baristas denied; trainer→analytics root denied; cross-role denied; barista /recommendations → own analytics; trainer /recommendations denied |
| Draft | Latte Art JPG draft saved; assessments stayed 5; scores unchanged |

## 4. Open items
- **O-1 invalid-range manual:** From 12/06→To 12/01 displayed the *empty state*,
  which only renders on HTTP 200 — the applied pair was therefore valid-but-empty
  (likely swapped/typo), not the from>to rejection. Backend 400 is proven by
  `dateFiltersSelectAssessmentsByUtcCalendarBounds`. **Repeat once with Network
  open** (manual guide Part 5) and record the actual query/status.
- **O-2 Manager browser:** not run (no ADMIN provisioned). Automated
  `managerSeesTheSingleStoreDataset` green; manual steps in guide Part 7.
- **O-3 UC-05 stale pending list (found this pass, root cause confirmed):**
  `AssessmentPage` refetch is keyed on `notice`; identical success text for the same
  Barista ⇒ no state change ⇒ no refetch until the alert is dismissed. Same-owner
  UC-05 defect; fix (refreshKey counter, as in PracticePage) is a separate scoped
  change — **not** patched inside UC-06.
- **O-4** peer-trainer direct-profile 404 and search/pagination not re-exercised
  manually this pass (automated + pre-merge evidence stands).
- **O-5** no frontend analytics/recommendation unit-test file yet; only the
  routes.test.jsx navigation assertion guards UC-06 on the frontend.
- **O-6** merge documentation drift: migration README has two "V12" sections;
  UC-04 docs still say V12 and propose "V13" (taken; future practice migration ≥V15).
  Fix before concluding the merge.
- **O-7** merge commit unconcluded at last observation; incoming
  AccountSecurity/GoogleOAuth test edits must be flagged for Bích in the PR.
- **O-8** no screenshots captured this pass; responsive/keyboard evidence carried
  from pre-merge (no UC-06 frontend file changed by the merge); one 390px spot
  re-check recommended.

## 5. Known limitations (documented, not defects)
Read-side only; UC-05 `analytics.competency_score` (avg of totals; here 79.0 by
arithmetic) vs UC-06 82.5 divergence feeds UC-07 eligibility until separately
authorized reconciliation. Program filter by skill set (no evidence→program FK,
INT-03). BR-01/BR-02 submission/assessment gating remain UC-04/05 gaps.
Recommendations: unpersisted heuristic priorities, always unfiltered. History
capped at 24 UTC months. Radar label clipping cosmetic; <3-skill text fallback.
Legacy URL-row rendering retained in code but not live-exercisable after the reset.
Manager scope = single store dataset (reviewer to confirm).

## 6. Remaining DoD gates
Bích PR review (incl. SecurityConfig, routes.jsx, setup.js, incoming identity-test
edits) · hosted CI · authorized merge · O-1/O-2 closure · O-3 disposition ·
screenshots. **No UC DONE claimed.**
