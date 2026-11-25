# UC-01 Slice 0 - source and proposed responsibility trace

Date: 2026-11-24. Tasks: UC01-P / UC01-I / UC01-V. Requirements: FR-01, NFR-01.
Owner: Bich; reviewer: Cuong, per [official allocation](../../docs/TEAM_ASSIGNMENTS.md).
Baseline: `7656258` on `main`; this trace is uncommitted planning, not code evidence.
Contract agreement: pending; see [plan](../plans/uc01-authentication-plan.md).
No cross-owner business edits. No PR, review or merge evidence.

Sources: source PDF p5-9, p16-18; embedded p18 Class Diagram visually inspected.
External Class/Sequence links inaccessible. Rows describe actual report flows and
proposed responsibilities, not fabricated sequence message names or numbering.

| Source step / requirement | Class / responsibility | Proposed file / method | Layer / owner | Planned test | Observed evidence | Status |
|---|---|---|---|---|---|---|
| FR-01 p5; UC-01 p8 main 1-2 | Login input and request | `auth/LoginPage.jsx`, auth service signIn | Frontend / Bich | Validation, loading, safe errors | Placeholder currently sends no request | MISSING |
| UC-01 p8 main 3 | Credential orchestration | `identity/service/impl/AuthenticationServiceImpl.login` | Service / Bich | Username/email, wrong/unknown credentials | No identity classes exist | MISSING |
| UC-01 p9 exception 3.2; p18 UserStatus | Active account policy | identity domain and current identity validation | Domain/security / Bich | LOCKED/INACTIVE and post-login lock | Existing security denies unfinished APIs only | MISSING |
| UC-01 p9 exception 2.1/3.1 | DTO and safe error contract | AuthenticationController / auth error handler | Controller / Bich | 400/401 and no secret leakage | Existing common envelopes reusable | MISSING |
| p18 User and role attribute; owner four-role policy | User aggregate / normalized assignments | User, RolePolicy, UserRepository, proposed V1 | Domain/persistence / Bich | Constraints, canonical uniqueness, role compatibility | Migration README only | ADAPTED - agreement pending |
| UC-01 p8 secure session; owner JWT decision | Signed access token and server identity | AccessTokenService / CurrentIdentityFacade | Security/facade / Bich | Signature/expiry/claims/version checks | No token implementation exists | ADAPTED - Slice 1 proposed |
| FR-01 role dashboard; owner ADMIN addition | Confirmed identity navigation | AuthProvider / ProtectedRoute / AdminWorkspacePage | Frontend / Bich | Unauthorized URLs, isolated ADMIN shell | Current URL role switch is presentation only | ADAPTED - Slice 1 proposed |
| UC-01 p8 alternate 3a; owner multiple active roles | Single-use role selection / role switch | Deferred Slice 2 | identity/auth / Bich | Challenge expiry/replay/forged roles | Not implemented | MISSING - later approval required |
| UC-01 p8 alternate 2a; owner rotating refresh | Persistent session / Remember Me | Deferred Slice 3 | identity/auth / Bich | Rotation/replay/concurrency/logout/CSRF | Not implemented | MISSING - later approval required |
| UC-01 Google authentication (owner correction) | Verified subject / shared role policy | Deferred Slice 4 | identity/auth / Bich | Linking collision/state/verified email | Not implemented, live provider unverified | MISSING - later approval required |
| NFR-01 p6; BR-01/02; UC-08 p16-17 | Stable identity with scope left to consumers | CurrentIdentityFacade proposed public contract | identity provider / Bich; consumers / Cuong | Facade failure/role status contract | No consumer implementation or agreement | NEEDS_DECISION |
| External UC-01 Sequence Diagram p18 link | Exact lifelines/messages/fragments | Unknown | Design / both | Mapping requires accessible approved source | Link attempted, inaccessible | NEEDS_DECISION |

No test in this table was added or executed. No row establishes UC/slice acceptance.
Preserve original report/UML; reconcile approved deviations later as instructed.

## Subsequent implementation

This table is the historical pre-coding trace. Coordination-only blockers were
waived by the owner; Slice 1 is now traced in the
[implementation trace](../../docs/traceability/uc01-authentication.md). Original
sequence messages remain inaccessible; later slices remain deferred.
