# Dependency baseline

Verified 2026-11-04. Reference-compatible versions are pinned in package.json/lock;
Spring Boot manages backend dependency versions through its parent POM.

Java target: 17. Host verification: Java 17.0.12, Node 24.6.0, npm 11.5.1,
Docker Engine 29.5.3, Compose 5.1.4. Maven Wrapper: 3.9.16.
Docker Java runtime observed 17.0.21; PostgreSQL observed 17.11 (17-alpine tag).
Docker builds use Node 22 and Nginx 1.29-alpine, matching reference image conventions.

| npm dependency | Locked version |
|---|---|
| react | 19.3.0 |
| react-dom | 19.3.0 |
| react-router-dom | 7.18.3 |
| @eslint/js | 10.0.1 |
| @testing-library/react | 16.3.3 |
| @vitejs/plugin-react | 6.1.1 |
| eslint | 10.10.0 |
| eslint-plugin-react-hooks | 7.1.1 |
| eslint-plugin-react-refresh | 0.5.6 |
| globals | 17.12.0 |
| jsdom | 29.1.1 |
| vite | 8.3.5 |
| vitest | 4.1.12 |

Selected packaged backend libraries:

- `spring-boot-3.5.14.jar`
- `hibernate-core-6.6.49.Final.jar`
- `flyway-core-11.7.2.jar`
- `flyway-database-postgresql-11.7.2.jar`
- `postgresql-42.7.10.jar`
- `spring-core-6.2.18.jar`
- `spring-security-core-6.5.10.jar`

Quality plugins: ArchUnit 1.4.1, Spotless 2.46.1 (Google Java Format 1.25.2 AOSP),
JaCoCo 0.8.13, Maven Enforcer 3.6.2. JUnit 5/Mockito are test-only Boot-managed dependencies.
The baseline H2 context test was replaced by PostgreSQL Testcontainers for UC-01.

Compatible security maintenance changed reference-resolved Vite 8.2.2 → 8.3.5,
Vitest 4.1.11 → 4.1.12 and refreshed transitive dependencies. A temporary npm 11.21.1
CLI generated the clean lockfile after npm 11.5.1's resolver crashed; no global npm
installation was changed. The final lockfile passes standard npm 11.5.1 `npm ci`.

Observed npm audit: 0 high/critical; 6 moderate findings in ESLint's development-only
minimatch dependency chain. The underlying advisory is
[GHSA-g3hv-75wg-m249](https://github.com/advisories/GHSA-g3hv-75wg-m249).
No compatible automatic fix was reported for the selected chain. No forced major
downgrade or override was applied. Runtime-only audit (`--omit=dev`) reports 0 findings.
Revisit the lint chain when a compatible upstream fix is available; audit results are
a dated observation, not a general vulnerability guarantee.

## UI font addition

The UI foundation adds only `@fontsource-variable/inter` **5.3.0** (OFL-1.1), pinned
in the frontend manifest and lockfile. Fonts are served locally by Vite/Nginx. The
distributed license is at frontend/public/fonts/Inter-OFL.txt. No UI framework or
runtime accessibility-checker dependency was added. The prior six moderate lint-tool
advisories remain; the UI install reported no new high/critical findings.

The UI foundation verification was 18 tests, plus browser/accessibility evidence in
its report. These counts are historical. UC-01 Slice 1 on 2026-11-24 verifies 30
frontend and 39 backend tests; see its verification report.

## UC-01 Slice 1 dependency changes

Added only the Boot-managed OAuth2 resource-server starter (including JOSE/JWT support)
and replaced test-only H2 with Boot-managed PostgreSQL Testcontainers (resolved 1.21.4).
No Spring Boot/platform upgrade or frontend manifest/lockfile change. Docker is now
required for Maven integration/context verification. The dated 2026-11-24 npm audit
found three moderate lint-tool findings, zero high/critical; no forced fix was applied.

## UC-01 Slice 1.5 additions

Only Boot-managed spring-boot-starter-mail is added; platform, frontend manifest and
lockfile versions stay unchanged. Mailpit v1.34.0 is an explicit development Compose
profile and disposable SMTP test container, selected from its official releases.
Current verification:61 backend /45 frontend tests; see the Slice 1.5 report for real
PostgreSQL/Mailpit/gateway/browser evidence and external-provider limitations.

## Current workflow revision

The Slice1.5 mail starter and dev-mail Compose service are removed. Added only the
Boot-managed spring-boot-starter-oauth2-client for real Spring Google OIDC; no custom
OAuth protocol. Frontend package/lock and platform versions unchanged. Historical
counts above describe earlier builds; use the [current report](../../.agent/reports/uc01-workflow-revision-verification.md).

## Shared Profile extension (2026-11-26)

Only com.twelvemonkeys.imageio:imageio-webp:3.15.3 is added for real WebP decoding
through ImageIO. JPEG/PNG use JDK readers; canonical output is PNG. No frontend
manifest/lockfile or platform upgrade. Sources: [official releases](https://github.com/haraldk/TwelveMonkeys/releases),
[format support](https://haraldk.github.io/TwelveMonkeys/). Maven verify passes with
this dependency. npm ci retains three moderate existing development-tool advisories;
no forced unrelated dependency update. Current88backend/68frontend results supersede
dated counts above; see the Profile verification report.
