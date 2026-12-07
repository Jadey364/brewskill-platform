# UC-06 — manual verification guide (post-UC-04-merge build)

Target: http://localhost:8080 (Compose `brewskill`). Preserve `.env`, keys and volumes.
**Never `down -v`.** Record results in the
[verification report](../../.agent/reports/uc06-view-competency-analytics-verification.md).

## Part 0 — stack
```powershell
docker compose -p brewskill ps
Invoke-RestMethod http://localhost:8080/api/health
```
Expect 4 healthy services, `status : UP`, Flyway V1–V14.

## Part 1 — data (once)
Accounts: barista1/barista2 (BARISTA), trainer1/trainer2 (TRAINER).
Groups: **Espresso Preparation** (Dosing 0–100: Dose accuracy, Distribution;
Extraction 0–100: Shot timing) and **Milk Steaming** (Latte Art 0–100: Pattern
symmetry; Milk Texturing 1–5: Texture).
Program **Espresso Foundations**: trainer1 responsible; Dosing+Extraction linked;
both baristas enrolled.

## Part 2 — submit + assess (upload form, not URL)
barista1 submits Dosing(JPG), Extraction(MP4), Latte Art(MP4), Milk Texturing(JPG).
trainer1 assesses: Dosing 90/90 total 90; Extraction 65; Latte Art 90;
Milk Texturing 3, **total 60**. Media must render inside the assessment dialog.
> Known UC-05 bug (O-3): dismissing the success alert is currently required between
> assessments of the same Barista, otherwise the pending table does not refresh.

## Part 3 — headline numbers (barista1 → Competency Overview)
Overall **76.3** (stored 76.25), target 80.0, assessed 4, gaps 2, assessments 4.
Groups: Espresso **77.5**, Milk **75.0**. Gaps: Milk 20.0 (High), Extraction 15.0
(Medium). History 2026-12: **76.3**, 4 assessments.

## Part 4 — latest wins
Submit Extraction again (JPG); assess 90. Expect overall **82.5**, gaps **1**,
assessments **5**, Espresso group **90.0**, history **79.0**, only Milk recommended.

## Part 5 — filters
| Case | Expect |
|---|---|
| From=today, To=today | unchanged 82.5 / 5 |
| From=tomorrow | “No assessment data available yet”; recommendations still shown with the unfiltered notice |
| **From=2026-12-06, To=2026-12-01** | **400** error Alert “The start date must not be after the end date.” — open DevTools → Network, apply, and confirm the request query is exactly `from=2026-12-06&to=2026-12-01` and the response is 400. An empty state means a valid-but-empty pair was actually applied (O-1). |
| Program=Espresso Foundations | overall **90.0**, assessed 2, gaps 0, assessments 3, history **81.7**, radar text fallback (<3 skills) |
| Reset | 82.5 / 1 / 5 restored |

## Part 6 — scope and denials
trainer1 Barista Progress: 2 rows (82.5 “Needs practice” — status is gap-based — and
“No data”). trainer2: 0 rows, “No Barista in scope”. As trainer2, paste barista1's
profile URL → “Competency profile not found”. Search by name/email; Reset.
URL matrix: barista `/analytics/baristas` denied; trainer `/analytics` denied;
cross-role URLs denied; barista `/recommendations` redirects to own analytics;
trainer `/recommendations` denied.

## Part 7 — Manager (requires dev ADMIN)
1. In ignored `.env` set `AUTH_BOOTSTRAP_ENABLED=true`, `AUTH_BOOTSTRAP_USERNAME=admin123`,
   `AUTH_BOOTSTRAP_FULL_NAME=...`, private `AUTH_BOOTSTRAP_PASSWORD=` (≥8 chars, no spaces).
2. `docker compose -p brewskill up -d backend` (recreates backend only; volumes kept).
3. Register `manager1`, sign in, choose MANAGER → pending. In another window sign in
   as admin123 → Manager Role Requests → Approve. Sign out/in as manager1.
4. Barista Progress must show **both** baristas regardless of trainer assignment;
   open barista1 → same 82.5 profile. Optionally disable bootstrap afterwards.

## Part 8 — draft exclusion
barista1 saves a draft (any skill, JPG). Assessments stay **5**; skill scores unchanged.

## Part 9 — responsive/keyboard spot check + screenshots
390px: no page overflow; filters full-width; tables scroll in-region; radar centred;
one Back on the profile page. Tab reaches filters/Apply/Reset/Retry/Back/View profile;
Enter submits search. Capture: overview desktop+390, program-filter fallback,
trainer directory, manager directory, error Alert for O-1.

## Part 10 — record
Tick only observed results; note O-1/O-2 outcomes; keep UC-06 IN_REVIEW until
Bích review, hosted CI and merge are observed.
