# Assessment Module

- **Owner:** Trần Nguyễn Minh Cường (UC-05)

## Implemented Scope

- `AssessmentPage.jsx` — Pending evidence list with an assessment dialog for criteria scoring and feedback.
- `service.js` — API service for listing pending evidence, retrieving evidence with criteria, and submitting assessments.
- `feature.js` — Feature registration with `TRAINER` role restriction.

## UI Behavior

### Pending List

Displays pending evidence with the following information:

- Barista name
- Skill name
- Submission date
- **Assess** button

### Assessment Dialog

Opens with the following fields and information:

- Evidence link
- Notes
- Criteria scoring inputs
- Total score field
- Feedback textarea

### UI States and Responsiveness

- Handles loading, empty, error, and success states using shared UI primitives.
- Provides a responsive layout following the approved UI Design System.

## Integration

- Uses the `useAuth` hook for authenticated API requests.
- Route registered at `/workspace/:role/assessments/pending` with `TRAINER` access.
- Backend API endpoints:
  - `GET /api/practice/pending`
  - `GET /api/practice/pending/{id}`
  - `POST /api/assessments/submit`

## Pending

- **BR-02 Trainer scope validation:** Requires UC-03.
- **BR-03 weighted scoring:** Requires approval.
- **Notification mechanism:** Future work.
- **Draft functionality.**
