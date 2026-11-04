# MTSE-Final reference decisions

Inspected first valid local reference on 2026-11-04, commit
`fa240c35a8d03fdc5b1de7ffd0ede376e1844b5d`. Inspection included root configuration,
agent rules/templates, Maven and feature packages, frontend tooling and HTTP client,
Flyway, Docker/Nginx, environment scripts, architecture tests and CI. Local changes
in the reference were not edited. The source tree and Git history were never cloned.

Classification covers the inspected component families; unlisted domain/runtime
artifacts are excluded by default.

| Reference component | Classification | BrewSkill treatment |
|---|---|---|
| backend/mvnw, mvnw.cmd, .mvn/wrapper/maven-wrapper.properties | REUSE | Unchanged Apache wrapper scripts, Maven 3.9.16 |
| backend/.mvn/jvm.config | REUSE | Existing local JVM timezone convention |
| .editorconfig, .gitattributes | REUSE | UTF-8, LF, Java indentation, Windows cmd CRLF |
| frontend/eslint.config.js | REUSE | Existing flat ESLint/hooks/refresh rules |
| backend/pom.xml | ADAPT | Rename coordinates; retain Web/JPA/Security/Validation/Flyway/PG and quality plugins; remove document import, OAuth/JWT, Lombok and unused container test dependencies |
| frontend/package.json, package-lock.json | ADAPT | Rename; remove unused icon dependency, pin reference resolutions, apply compatible security updates |
| Vite config, app/router/layout, styles, tests | ADAPT pattern / REPLACE content | New minimal application, same React/JSX architecture and npm gates |
| shared API transport | ADAPT pattern | New envelope/error fetch client; no imported login/CSRF/session logic |
| application.yml, health, API envelopes, exception handling, security | ADAPT pattern | New technical code with safe errors and deny-by-default rules |
| H2 test profile, ArchUnit layer tests | ADAPT pattern | Flyway-enabled empty schema; real health/security tests; controller dependency rule |
| backend/frontend Dockerfiles, frontend Nginx | ADAPT | Multi-stage builds, non-root Java runtime, wrapper build, local assets/CSP only |
| Compose, gateway config | ADAPT | Plain PostgreSQL 17, independent names/ports, persistent volume, all-service readiness |
| environment initializer, verification scripts, Makefile | ADAPT | Generate only local DB password, preserve values, no reset commands |
| .github workflows and templates | ADAPT | Independent Java/npm/Compose gates; no domain build coupling |
| Root README, AGENTS.md and all .agent project context/rules/plans/templates/reports | REPLACE | BrewSkill sources, actors, scope, traceability and evidence only |
| docs requirements/design/API/development/testing | REPLACE | New BrewSkill report references, approved catalogue and pending decisions |
| All business packages, APIs, frontend domain components, assets and migrations | EXCLUDE | No domain code, schema, seed data, authentication implementation or product UI copied |
| AI/agent/LLM/RAG/vector adapters, configuration and evaluation content | EXCLUDE | No independent foundation requirement |
| .git/history, .env/local credentials, node_modules, target, dist, dumps, uploads, data, logs, temp/tool artifacts | EXCLUDE | No imported state, secrets, history or artifacts |
| Historical assignments, reports, plans, alternate Compose overrides and feature scripts | EXCLUDE | No inherited ownership or implementation claims |

Only files explicitly marked REUSE are copied byte-for-byte. The adapted POM,
package manifest/lock and conventions were reviewed; all Java business code was
excluded. Exact installed versions and verification evidence are recorded in the
foundation report. Report discovery is independent of the technical reference.
