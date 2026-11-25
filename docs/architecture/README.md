# Architecture

BrewSkill uses a feature-based modular monolith, adapted from inspected MTSE-Final
engineering infrastructure. [Reference decisions](reference-adaptation.md).

```text
Browser → Nginx gateway → React static frontend
                       → /api → Spring Boot → PostgreSQL 17
```

Backend root: `edu.hcmute.brewskill`. Modules: identity, competency, training,
practice, assessment, analytics, recommendation, certification; common owns only
shared technical concerns. Frontend `features` mirrors these boundaries, with
auth and users mapped to identity. UC-01 Slice 1 is the first implemented vertical
slice; other business modules remain documented boundaries/fixture previews.

Expected business flow: Controller → Service interface/facade → ServiceImpl →
Domain/DAO → Database. Controllers validate HTTP/DTO input; services orchestrate
transactions, scope checks and collaborators; domain owns scoring and local
invariants; DAOs query persistence; mappers only convert representations.
Cross-module calls go through public service interfaces; no shared DAO graph.
Create layer directories when code needs them, not as empty Java types.

Foundation exceptions: common health service uses a DataSource solely for readiness;
its controller consumes the service interface. API success envelope contains
`success`, `message`, `data`, `timestamp`; errors contain `success`, `code`, `message`,
`path`, `timestamp`. Public errors omit exception details and credentials.

Security allows GET /api/health, CSRF issuance and POST credential login; GET auth/me
requires a validated compatible-role bearer identity. Unfinished APIs remain denied.
Form/basic login, default accounts and logout remain disabled; an explicit dev-only
ADMIN bootstrap is separate. CSRF stays enabled on credential endpoints. Native
Vite and the production gateway use same-origin API proxying, so permissive CORS
is unnecessary. Final identity and assignment rules belong to approved UC slices.

PostgreSQL persists in `brewskill_brewskill_postgres_data` under Compose project
`brewskill`; the default network is `brewskill_network`. No static container names
are imposed. Loopback-only host ports are 5440/8085/8080. Frontend is network-internal.
Readiness waits for PostgreSQL, backend and frontend before the gateway starts.

Flyway is enabled and validates migrations on startup. Hibernate validates schema
instead of mutating it. Recovered immutable V1 retains identity/legacy grants;
forward V2 adds ADMIN assignments and authorization_version. Each bearer request
checks authoritative identity/state/roles/version, exposing only a public DTO/facade.
See [authentication design/limits](../api/uc01-authentication.md).
Media storage, final ERD, scoring and sequence
alignment are future work; AI services and vector infrastructure are absent.

Current identity state boundaries: [onboarding/approval](../api/uc01-onboarding.md), [Google transient sessions and handoff](../api/uc01-google.md). No role-free/pending context authorizes business access.

Shared Profile remains inside Identity: one current-user contract, owner-resolved
self-service, authorization-version serialization and private local avatar adapter.
Deployment adds one persistent avatar volume; no separate auth/storage service.
See [Profile API/design decisions](../api/uc01-profile.md).
