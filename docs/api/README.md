# Technical API contract

Technical readiness remains **GET /api/health**. Healthy application + database returns HTTP 200:

```json
{"success":true,"message":"Success","data":{"status":"UP","service":"brewskill-platform-backend"},"timestamp":"<ISO-8601 instant>"}
```

Database connectivity failure returns HTTP 503 with `success: false`,
`code: SERVICE_UNAVAILABLE`, a safe message, path and timestamp. Health is readiness,
not a domain endpoint. UC-01 Slice 1 adds the exact authentication endpoints in
[the authentication contract](uc01-authentication.md). All unfinished business APIs
remain denied (401 anonymous GET, 403 denied authenticated requests or missing CSRF).
The owner-approved [registration extension](uc01-registration.md) adds only the
CSRF-protected account creation with no email verification; it does not expose UC-08 CRUD.

Other business APIs await their use-case plans. Never expose JPA entities. The frontend
client preserves the existing envelopes/failure statuses and accepts explicit bearer
headers; the auth service obtains and submits the server-provided CSRF token.

Current [role onboarding and Manager approval](uc01-onboarding.md) and [Google OIDC](uc01-google.md) extend the same identity contract.

The [shared Profile contract](uc01-profile.md) extends existing current identity with
real profile metadata and adds owner-only edit/password/avatar operations. All four
completed roles use the same contract; no UC-08 user administration is exposed.

The [UC-02 competency model contract](uc02-competency-models.md) provides group/skill/criteria
CRUD for Trainer/Manager with assessment protection for UC-05.

The [UC-04 practice evidence contract](uc04-submit-practice-evidence.md) provides full
multipart JPG/MP4 upload (≤50 MB), drafts, submission history and authenticated media for
Barista, plus pending list/detail and evidence media for Trainer/Manager. The former JSON
`POST /practice/submit` endpoint is removed. BR-01 enrollment validation remains a UC-03 gap.
Media storage operations are documented in
[practice media storage](../development/PRACTICE_MEDIA_STORAGE.md).

The [UC-05 assessment contract](uc05-assess-performance.md) provides Trainer assessment
with criteria scoring, skill protection, and analytics recalculation (completes UC-07).

The [UC-06 analytics contract](uc06-view-competency-analytics.md) provides scoped
read-only competency profiles, Barista directory/overview, date/program filters and
computed gap-based recommendations. It does not modify the UC-05 analytics write
path or UC-07 eligibility.

The [UC-07 certification contract](uc07-manage-certifications.md) extends the
system with eligibility checks and certificate issuance for Trainers/Managers,
now using real analytics data from UC-05.
