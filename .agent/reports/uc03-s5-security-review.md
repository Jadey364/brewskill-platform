# UC03 S5 dependency security assessment

2026-12-03. Local Node24.6.0/npm11.5.1. No package/lockfile change, npm audit fix,
forced upgrade or remediation is performed. Historical dated dependency baselines
do not override today's actual registry/advisory results.

| Actual command | Exit | Current findings |
|---|---|---|
| npm audit --json |1|6 package findings:4 moderate,1 high,1 critical |
| npm audit --omit=dev --json |1|2 package findings:1 moderate,1 high,0 critical |

These are package counts, not six independent CVEs. Full findings are
@eslint/config-array moderate, cross-spawn critical, eslint moderate, minimatch
moderate, react-router high and react-router-dom moderate. Dependency paths are
ESLint10.10.0 -> cross-spawn7.0.6/minimatch10.2.6/@eslint/config-array0.23.5, and
react-router-dom7.18.3 -> react-router7.18.3. Raw audit JSON and npm ls output are
retained in ignored work/uc03-s5; sanitized audit results accompany S5 evidence.

## Exposure and limits

- cross-spawn critical GHSA-ghv9-86vm-4v8m concerns malicious arguments to Windows batch commands. It is in the development ESLint chain; production omit-dev has no critical finding. The inspected scripts use fixed lint/test/build commands, with no application input passed to cross-spawn. Linux CI/Docker differ from local Windows. This is a bounded exposure assessment, not proof of safety for arbitrary scripts or a fix. The upstream patched version is7.1.0. [Maintainer advisory](https://github.com/advisories/GHSA-ghv9-86vm-4v8m).
- React Router high GHSA-2rq8-3rm6-2w8f covers server route discovery in Framework/RSC modes; GHSA-qhgm-jj2j-75wj covers Framework deserialization. Current source uses createRoot/createBrowserRouter/RouterProvider and an Nginx static frontend, with no inspected SSR/RSC rendering or turbo-stream decoder entry. The described conditions are not observed in this standalone deployment; the vulnerable package versions are still installed. Patched7.18.5+ is documented; audit suggests react-router-dom7.18.7. [Route-discovery advisory](https://github.com/advisories/GHSA-2rq8-3rm6-2w8f), [deserializer advisory](https://github.com/advisories/GHSA-qhgm-jj2j-75wj).
- React Router moderate GHSA-mjj8-rxh9-q8f5 concerns server-rendered RSC redirects. The inspected SPA has no such rendering path; no general XSS clearance or remediation is claimed. Upstream patch7.18.4. [Redirect advisory](https://github.com/advisories/GHSA-mjj8-rxh9-q8f5).
- The two minimatch advisories and their eslint/config-array parent findings remain development-tool debt. Audit suggests a compatible ESLint10.16.0 change and available transitive fixes. No update/override was tested or applied. [Amplification advisory](https://github.com/advisories/GHSA-g3hv-75wg-m249), [escaping advisory](https://github.com/advisories/GHSA-c859-jr93-m5j4).

Source inference is based on frontend/src/main.jsx, app/router/index.jsx, routes.jsx,
package scripts and the frontend Dockerfile. It is not penetration testing and does
not cover future SSR/RSC, untrusted build arguments or a combined UC05 deployment.

## Applicable gates and disposition

Actual .github/workflows/ci.yml runs backend verify, frontend ci/lint/test/build
and Compose validation. Neither that workflow nor the inspected project rules
defines an npm-audit severity threshold; no new zero-advisory gate is invented here.
All mandated local functional/architecture/format/build gates pass. Both requested
audit commands exit1, so **audit is not green** and cannot support a security-clean
publication statement. These exact findings and exposure reasoning need Cuong/owner
security disposition before reviewed merge. If a hosting/repository policy requires
zero high/critical findings, the current audit results fail that policy and require
coordinated dependency remediation; no such hosted policy was observed in this task.

No dependency fix is silently added to the UC03 PR scope. Record/resolve debt through
an explicitly coordinated dependency change with fresh install/regression/audit and
runtime evidence, or document the actual reviewer-approved disposition. S5 is verified
with integration/security gates remaining, not an unconditional release clearance.
