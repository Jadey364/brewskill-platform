# Practice Module

- **Owner:** Trần Nguyễn Minh Cường (UC-04)

## Implemented Scope (Barebone)

- `PracticePage.jsx` — Submission form with skill dropdown, file URL input, and notes textarea.
- `service.js` — API service for submitting practice evidence.
- `feature.js` — Feature registration with `BARISTA` role restriction.

## UI Behavior

### Submission Form

The submission form includes:

- Skill dropdown, fetched from `/competency/skills`
- File URL input
- Notes textarea
- Submit button

### UI States and Responsiveness

- Handles loading, empty, error, and success states using shared UI primitives.
- Provides a responsive layout following the approved UI Design System.

## Integration

- Uses the `useAuth` hook for authenticated API requests.
- Route registered at `/workspace/:role/practice/submit` with `BARISTA` access.
- Backend API endpoints:
  - `POST /api/practice/submit`
  - `GET /api/competency/skills`

## Pending

- **File upload and storage:** Requires FND-07.
- **Enrollment validation:** Requires UC-03.
- **Media validation:** JPG/MP4 format and 50 MB size limits.
- **Draft functionality.**
