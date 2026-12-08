# Recommendation module
**Owner: Cường (UC-06 support).** Recommended training actions are integrated into
the Barista's Competency Analytics and Trainer/Manager individual Barista profiles.
The existing Recommendation API supplies real data with strict validation, loading,
error/retry and separate no-assessment/no-gap states. Recommendations remain
independent of Analytics date/program filters, with the existing explanatory notice.

No standalone sidebar entry or dashboard shortcut. Both `/recommendations` and
`/recommendations/:recordId` remain legacy redirects for Barista/Trainer, with their
existing role guards; Manager/Admin standalone access remains denied. The redirect
component and route metadata are retained for compatibility.
