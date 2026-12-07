# Business rules and constraints

The owner-approved [UC03 EN01–EN09 rules](uc03-training-enhancements.md) extend
Training lifecycle/theory materials/progress/dates and intentionally require an
ACTIVE self-assigned program for every new UC04 submission. They preserve legacy
assessment history and all existing scoring/analytics/certification policies.

Current owner-approved [UC02 competency integrity extension](uc02-competency-workspace.md)
records lifecycle/rubric/copy rules and locked scoring decisions. Earlier weighted-
configuration/pending-threshold prose below is historical where it conflicts with
the explicit2026-12-05 owner decisions. No downstream calculation is changed here.

Current [UC01 account-security policies](uc01-account-security.md) extend identity,
sessions and optional recovery only; they do not modify the business rules below.

Source: report PDF page 6, section 1.2.2. These are requirements, not implemented behavior.

| ID | Approved constraint | Planned boundary |
|---|---|---|
| BR-01 | Baristas submit evidence only within currently enrolled programs | practice + training assignment facade |
| BR-02 | Trainers assess only Baristas within their assigned training scope | assessment + training assignment facade |
| BR-03 | Weighted scores follow Group → Skill → Criteria hierarchy | assessment + competency; analytics consumes results |

NFR-01 requires role-based access, private scores unless explicitly shared, and
secure media storage. NFR-02 requires mobile-friendly use. NFR-03/04 require
reliable media upload and efficient playback. These need future acceptance criteria.

Use-case constraints include the UC-04 jpg/mp4 and 50 MB file limit (page 13),
criterion completeness for final assessment, target-based gaps and certification,
preventing deletion of assessed skills, and preventing a Manager from locking
their own active session. Exact weight normalization, scale conversion, score
aggregation, thresholds, media lifecycle and assignment ownership require design
review. Do not invent numeric scoring or certification thresholds.

Multipart uploads remain disabled in this foundation. Future upload configuration
must align the application, proxy and storage limits with UC-04; no old upload
limit is imported as a BrewSkill requirement.
