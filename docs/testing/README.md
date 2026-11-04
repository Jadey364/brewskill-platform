# Verification

Backend: `.\mvnw.cmd --batch-mode verify` (Linux `./mvnw --batch-mode verify`).
Includes Java/Maven Enforcer, compilation, JUnit/Mockito, ArchUnit, Spotless and
JaCoCo report at `backend/target/site/jacoco/index.html`.

Tests cover application context with Flyway enabled, health response and failed
dependency response, deny-by-default routes for anonymous/authenticated callers,
CSRF and method restrictions, connection cleanup/failure, and controller layer
dependencies. H2 is test-only and does not replace PostgreSQL acceptance evidence.
No business-module rule is allowed to pass on fabricated placeholder classes.

Frontend: `npm ci`, `npm run lint`, `npm run test:run`, `npm run build`.
React Testing Library tests identify the project/status and navigation; HTTP client
tests cover success, denied requests, unreachable backend and invalid responses.

Infrastructure: initialize `.env`, run `docker compose config --quiet`, then
`docker compose -p brewskill up -d --build`, inspect `ps`, and request the gateway
frontend and `/api/health`. Check a nested frontend route and a denied API path.
Use `nginx -t` within frontend/gateway containers for syntax checks.

GitHub Actions runs the same compile/test/format/build gates and Compose validation
on Ubuntu. Hosted workflow execution is separate evidence and requires an authorized
remote/push. Never mark it passed from local YAML inspection alone.

Future features require success, alternate/exception, validation boundaries,
wrong-role/assignment, persistence/transaction and frontend state tests derived
from approved requirements and Class/Sequence Diagrams.
