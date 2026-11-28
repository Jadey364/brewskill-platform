# Certification module
Owner: Trần Nguyễn Minh Cường (UC-07).

## Implemented scope
- `CertificationsPage.jsx` — Two-tab interface: Eligible Baristas and Issued
  Certificates.
- `service.js` — API service for listing eligible baristas, listing certificates,
  and issuing certificates.
- `feature.js` — Feature registration with TRAINER/MANAGER role restriction.

## UI behavior
- **Eligible Baristas tab**: Displays baristas with `competency_score >= 80.0`
  (threshold from backend). Shows name, email, score, and "Issue Certificate"
  action.
- **Issued Certificates tab**: Displays all issued certificates with barista
  name/email, issuer name, issue date, and comments.
- **Issue Certificate dialog**: Confirmation dialog with optional comments field.
- Handles loading, empty, error, and success states using shared UI primitives.
- Responsive layout following the approved UI Design System.

## Integration
- Uses `useAuth` hook for authenticated API requests.
- Route registered at `/workspace/:role/certifications` with TRAINER/MANAGER access.
- Backend API: `/api/certificates/eligible`, `/api/certificates`,
  `/api/certificates/issue`.

## Pending
- UC-06 will provide real analytics data; currently uses placeholder `analytics`
  table.
- Certificate download/PDF generation is not implemented (future work).
- Threshold configuration should be externalized once UC-06 defines target policies.