# Technical API contract

Only **GET /api/health** exists. Healthy application + database returns HTTP 200:

```json
{"success":true,"message":"Success","data":{"status":"UP","service":"brewskill-platform-backend"},"timestamp":"<ISO-8601 instant>"}
```

Database connectivity failure returns HTTP 503 with `success: false`,
`code: SERVICE_UNAVAILABLE`, a safe message, path and timestamp. Health is readiness,
not a domain endpoint. All other routes are denied (401 anonymous GET, 403 denied
authenticated requests or missing CSRF). No auth endpoints or users exist.

Business APIs, DTOs, error codes, ownership rules and versioning await reviewed
use-case plans. Do not expose JPA entities. The frontend API client consumes the
envelope and preserves failure status; future login/CSRF support needs UC-01 design.
