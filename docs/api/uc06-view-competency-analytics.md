# UC-06 — View Competency Analytics API

**Owner:** Trần Nguyễn Minh Cường · **Reviewer:** Võ Nguyễn Ngọc Bích (pending)
**Authority:** FR-06; report pages 14–15; owner-locked scoring policy 2026-12-05.
[Plan](../../.agent/plans/uc06-view-competency-analytics-plan.md) ·
[Trace](../traceability/uc06-view-competency-analytics.md)

Read-only computed contract over existing V8/V10/V11 tables. **No UC-06 migration.**
The UC-05 `analytics.competency_score` write path and UC-07 eligibility are intentionally
untouched; the two models can legitimately differ (see Divergence below).

## Authorization and transport
External prefix `/api`; controller mappings omit it. UC-01 Bearer access token;
security matchers **and** service checks. ADMIN receives 403; anonymous 401.
Existing `ApiResponse`/`ErrorResponse` envelopes; entities never serialized.
Frontend reads use `cache: "no-store"`.

| Method | Path | Allowed roles | Query |
|---|---|---|---|
| GET | `/analytics/my-profile` | BARISTA (self only) | `from?`, `to?`, `programId?` |
| GET | `/analytics/baristas` | TRAINER, MANAGER | `page=0`, `size=50`, `search=''` |
| GET | `/analytics/baristas/{id}` | TRAINER, MANAGER | `from?`, `to?`, `programId?` |
| GET | `/analytics/overview` | TRAINER, MANAGER | none (any key → 400) |
| GET | `/recommendations/my-recommendations` | BARISTA | none |
| GET | `/recommendations/baristas/{id}` | TRAINER, MANAGER | none |

**Scope:** TRAINER sees Baristas with a non-retired enrollment in an ACTIVE program
whose `assigned_trainer_id` is the actor. MANAGER sees every BARISTA-role account
(single store dataset). Missing and out-of-scope profiles return the same 404.

## Scoring policy (locked, read-side)
1. Criterion raw scores normalized to 0–100 by the skill scale (`ONE_TO_FIVE` → /5,
   `ZERO_TO_HUNDRED` → /100), clamped to the scale range.
2. Skill score = equal-weight mean of normalized criteria of the **latest completed
   assessment per (barista, skill)** (`DISTINCT ON … assessment_date DESC, id DESC`).
3. Group score = mean of assessed skill scores; **overall = mean of group scores**.
4. Unassessed skills are excluded, never zero. Gap iff score **< 80.0**.
5. Rounding: HALF_UP to 2 decimals at each stored level; the UI displays 1 decimal
   (e.g. stored 76.25 → shown 76.3).
6. Directory `status` is gap-based: `NO_DATA` / `NEEDS_PRACTICE` (≥1 gap) / `ON_TRACK`
   — a Barista can be ≥80 overall and still `NEEDS_PRACTICE`.
7. `history` = per-UTC-month mean of normalized per-assessment skill means across
   **all** matching assessments (not latest-only), last 24 months. `assessmentCount`
   and `lastAssessedAt` likewise cover all matching assessments.

## Filters
- `from`/`to`: ISO `yyyy-MM-dd`, UTC calendar bounds; `from` inclusive 00:00,
  `to` inclusive via `< to+1 day`. `from > to` → 400.
- `programId`: restricts to the program's **active linked skills**
  (`training_program_skills.removed_at IS NULL`). Program must be ACTIVE; TRAINER
  must be its assigned trainer; BARISTA must hold a non-retired enrollment; else 404
  `PROGRAM_NOT_FOUND`. V11 evidence has no program reference, so selection is by
  skill set, not an evidence→program join (recorded integration gap INT-03).
- **Recommendations are always unfiltered** (latest, all skills). The UI shows an
  info notice when profile filters are active.

## Data contracts
### CompetencyProfileView
`baristaId, baristaName, hasData, overallScore(null when !hasData), targetScore(80.0),
assessedSkillCount, skillGapCount, assessmentCount, lastAssessedAt,
groups[{groupId,groupName,score,assessedSkillCount}],
skills[{skillId,groupId,groupName,skillName,score,target,gap,assessedAt}],
gaps[{skillId,groupId,groupName,skillName,score,target,gap}] (largest gap first),
history[{period:"yyyy-MM",score,assessmentCount}]`
`hasData=false` ⇒ overall null, counts 0, all arrays empty (exception 4.1).

### AnalyticsPage<BaristaProgressRow>
`{items,page,size,totalElements,totalPages}`; row:
`userId, fullName, email(nullable), overallScore(nullable), assessedSkillCount,
skillGapCount, assessmentCount, lastAssessedAt, status`.
Search: stripped, ≤254 chars, case-insensitive **literal** substring over
fullName/email (`!`, `%`, `_` escaped, `ESCAPE '!'`). `page≥0`, `size 1–100`
(default 50; the UI uses 20), `page*size ≤ 2147483647`, order `u.id ASC`,
scope applied before search/paging. Directory counts are unfiltered lifetime totals.

### StoreOverviewView
`baristaCount, assessedBaristaCount, averageScore(null when none assessed),
skillGapCount, targetScore`. Average = mean of assessed Baristas' overall scores.

### RecommendationListView
`baristaId, baristaName, hasData, targetScore, items[{skillId, groupId, skillName,
groupName, currentScore, targetScore, gap, priority, reason, suggestedAction}]`.
`priority` is a deterministic presentation heuristic — gap ≥20 `HIGH`, ≥10 `MEDIUM`,
else `LOW` — **not** an approved scoring policy. No persistence.

## Errors (exact messages)
| Condition | HTTP | Code | Message |
|---|---:|---|---|
| Unknown query key / bounds / non-positive id | 400 | VALIDATION_ERROR | The analytics query is invalid. / A positive record ID is required. |
| Non-ISO or impossible date | 400 | VALIDATION_ERROR | Filters must use valid ISO calendar dates (yyyy-MM-dd). |
| from > to | 400 | VALIDATION_ERROR | The start date must not be after the end date. |
| Non-numeric path id (binding) | 400 | VALIDATION_ERROR | The analytics request is invalid. |
| Recommendation query present / bad id | 400 | VALIDATION_ERROR | The recommendation request is invalid. |
| Profile missing or out of scope | 404 | NOT_FOUND | The competency profile was not found. |
| Program missing/inactive/foreign/unenrolled | 404 | PROGRAM_NOT_FOUND | The training program was not found. |
| Wrong role | 403 | FORBIDDEN | Access is denied. |
| Missing/expired/revoked bearer | 401 | UNAUTHORIZED | Authentication is required. |

Scoped `@Order(-1)` advices translate module failures before the catch-all.

## Divergence from UC-05/UC-07 (documented, not a defect)
UC-05 writes `analytics.competency_score` = historical average of `total_score`;
UC-07 reads it at threshold 80. UC-06 computes the locked latest-per-skill,
group-weighted model read-side. Example (arithmetic from recorded test totals
90/65/90/60/90): UC-05 average 79.0 vs UC-06 overall 82.5 — eligibility and the
analytics page can disagree until a separately authorized reconciliation.

## Frontend route matrix (presentation; server re-authorizes every request)
| URL | Result |
|---|---|
| `/workspace/barista/analytics` | Competency Analytics (own profile + recommendations) |
| `/workspace/barista/analytics/baristas` | Access denied |
| `/workspace/{trainer|manager}/analytics` | Access denied (use baristas) |
| `/workspace/{trainer|manager}/analytics/baristas[/{id}]` | Barista Progress / Individual profile |
| `/workspace/barista/recommendations[/{recordId}]` | Legacy redirect to own analytics |
| `/workspace/trainer/recommendations[/{recordId}]` | Legacy redirect to scoped Barista Progress |
| `/workspace/{manager|admin}/recommendations[/{recordId}]` | Access denied |

Recommendation sidebar entries and dashboard shortcuts are absent. Recommended
training actions stay inside own Analytics and authorized individual Barista profiles;
legacy redirects preserve the current compatibility policy without changing API access.
