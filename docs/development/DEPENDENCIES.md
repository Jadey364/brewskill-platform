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
JaCoCo 0.8.13, Maven Enforcer 3.6.2. JUnit 5/Mockito/H2 are test-only Boot-managed dependencies.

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

Current frontend verification is 18 tests, plus browser/accessibility evidence in
the UI design-system verification report. Earlier foundation counts are historical.
