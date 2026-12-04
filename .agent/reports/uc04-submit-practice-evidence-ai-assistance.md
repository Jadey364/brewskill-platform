# UC-04 development assistance log (full implementation)

**Date:** 2026-12-04 · **Feature:** UC-04 Submit Practice Evidence (full)
**Human accountable owner:** Trần Nguyễn Minh Cường
**Required human reviewer:** Võ Nguyễn Ngọc Bích — pending

## Sources read

Owner's full UC-04 request and three scope decisions; official TEAM_ASSIGNMENTS;
repository AGENTS and the five `.agent/rules`; feature-plan / trace / verification /
assistance templates; report pages 12–13 and conceptual page-18 `PracticeEvidence`;
BR-01/BR-03 and NFR-01/03/04; UI Design System; current identity, security, HTTP client,
UI primitives, avatar storage/profile lifecycle, UC-02 catalog, UC-05 assessment,
UC-07 certification, Flyway history and teammate `V10__training_programs.sql`;
existing backend/frontend test harnesses and CI workflow.
Full-resolution external Class/Sequence sources remain unavailable.

## AI assistance

Generated/edited artifacts are listed in
[changed files](uc04-submit-practice-evidence-changes.md). Assistance covered the plan,
implementation design, Java/SQL/React code, infrastructure limits, tests, and the full
documentation set (plan, API, traceability, verification, changes, manual guide,
storage operations guide, module READMEs, index updates).

## Defects found by real checks and corrected

Each item below was observed in a build, startup, browser or database check — not assumed.

| # | Symptom | Cause | Correction |
|---|---|---|---|
| 1 | Backend image build failed: `expression type MediaUpload is a subtype of pattern type MediaUpload` | Redundant `instanceof` pattern on an already-typed variable (illegal in Java 17) | `String filename = key;` |
| 2 | Test compile failed: `MockHttpServletRequestBuilder cannot be converted to MockMultipartHttpServletRequestBuilder` | `.param/.contextPath/.servletPath` return the parent builder | Declare `MockHttpServletRequestBuilder` in the test helper |
| 3 | Latent cross-class FK failures | New `practice_evidence`/`assessments` rows reference `users`/`competency_skills` with `ON DELETE RESTRICT`, while other test classes delete those tables | Added `@AfterEach cleanup()` deleting child-first plus `uc04.%` users |
| 4 | **Data-loss bug:** notes-only draft edit deleted the attached file | `cleanup(null, previous)` removed the still-referenced file on commit | `if (key != null) cleanup(key, previous);` — verified live (volume unchanged in test 5.3) |
| 5 | Backend unhealthy: `required a bean of type PracticeMediaProperties that could not be found` | Application registers properties via an explicit list, not `@ConfigurationPropertiesScan` | New module-local `PracticeMediaConfiguration` with `@EnableConfigurationProperties` |
| 6 | History tab crashed: `C.map is not a function` | `history`/`drafts` are `{loading,data,error}` objects; table bodies mapped the wrapper | `history.data.map` / `drafts.data.map` |
| 7 | Video blocked: CSP `default-src 'self'` fallback for `media-src` | Only `img-src` had been extended for avatars | Added `media-src 'self' blob:` to `frontend/nginx.conf` |
| 8 | Renamed PNG returned **500** instead of 413 | `PracticeFailure` fell through to the catch-all advice | Global `@Order(-1)` `PracticeExceptionHandler`, matching the competency convention |

Also corrected during the earlier renumbering: local Postgres volume recreated (owner-authorized,
disposable dev data only) so the pre-rename draft `V10 = practice` history did not conflict with
teammate V10 / renamed V11. No shared database, Flyway repair/clean or history rewrite was used.

## Rejected suggestions / scope

- Building training programs/enrollments inside UC-04 to satisfy BR-01 (owner chose to defer to UC-03).
- Editing applied V11 or V12 to add missing checks (forward V13 or doc narrowing only).
- External object storage / streaming service (owner chose the avatar pattern).
- `@Component` on the properties record (constructor binding would not apply).
- Trusting or storing client filenames, exposing a public media path, or accepting URL uploads.
- Weakening or disabling any existing test to make CI pass.
- Reporting unrun suites, unobserved mobile/keyboard checks, or nonexistent review/CI/merge as complete.

## Validation

Observed: 12 successful migrations; live upload/draft/history/review/assessment/privacy/
persistence flows; exact report exception messages; volume-level file lifecycle;
analytics 90.00 and certification eligibility. **Not observed:** `mvnw verify` with the 7
practice tests, `npm run check`, notes-length check, API denial matrix, mobile/keyboard,
screenshots, hosted CI. Open item O-1 (V12 constraint discrepancy) is recorded.
Details: [verification](uc04-submit-practice-evidence-verification.md).

No approval, commit, push, PR or merge is inferred.
