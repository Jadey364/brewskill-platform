# UC01 account-security implementation design

Owner-approved 2026-12-04 enhancement on latest main 921c55f. This document describes
the implementation adaptation; it does not claim to reproduce inaccessible original
academic Sequence/Class artifacts. [API/security decisions](../api/uc01-account-security.md),
[file plan](../../.agent/plans/uc01-account-enhancement-plan.md).

## Responsibilities

The owner-approved2026-12-05 Remember Me refinement adds a feature-local
rememberedLogin adapter used only by LoginPage. On mount it reads a validated
nonsecret identifier/preference; after signIn resolves (including existing backend
identity validation) it writes only the submitted identifier and rememberMe:true.
An unchecked checkbox clears it immediately. Existing server logout/expiry clears
authentication but leaves this independent preference for the next Login mount.
The adapter is never read by AuthProvider or used as identity proof. Google exchange,
refresh sequence and all backend classes remain unchanged. Storage errors cannot
block login. [Refinement plan](../../.agent/plans/uc01-remembered-login-plan.md).

| Layer/type | Responsibility |
|---|---|
| Authentication/Onboarding/Google controllers + SessionCookies | Validated HTTP, real CSRF chain, HttpOnly cookie delivery/clearing; no DAO access |
| AuthenticationCompletion / OnboardingServiceImpl | Preserve single-role and pending approval policy; carry remember preference; complete password/Google through one outcome |
| SessionService / SessionServiceImpl | Identity-first transactional rotation, expiry/status/version checks, committed replay revocation and logout |
| AccessTokenService / RefreshSessions | Session-bound signed JWTs and hashed refresh persistence; advance only the authenticated current family after permitted profile mutation |
| IdentityJwtAuthenticationConverter / CurrentIdentityFacade | Authoritative user/version/roles and active family before exposing the existing immutable identity principal |
| AccountSecurityController / AccountSecurityServiceImpl | Own-only reauthentication/email change and restricted public recovery orchestration |
| IdentityOtp | One HMAC-protected, purpose/recipient/account/version-bound OTP implementation, cooldown/replacement and durable attempt/consumption |
| IdentityEmailSender / SMTP adapter | Actual provider-independent SMTP outside account locks; bounded public-recovery execution queue |
| User | Preserve credentials/roles/status; explicit verified email/remove/password transitions and optimistic authorization version |
| RegistrationRateLimiter | Reuse durable hashed request budgets in independent transactions; never trust arbitrary proxy headers |
| AuthProvider | Startup restoration, memory-only state, one refresh/retry, cross-tab Web Locks and generation-based stale-response rejection |
| PasswordStrength / OtpVerification | Reused feature composition of existing UI primitives/native meter; advisory feedback and OTP cooldown/validation |

## Session sequence

```mermaid
sequenceDiagram
  participant UI as AuthProvider
  participant HTTP as Auth/Session controller
  participant S as Identity session service
  participant DB as PostgreSQL
  UI->>HTTP: Login + CSRF + remember preference
  HTTP->>S: Existing credential/onboarding completion
  S->>DB: Lock identity, validate state/role, store hashed family/token
  S-->>HTTP: Session-bound JWT + private cookie ticket
  HTTP-->>UI: Existing LoginResult + HttpOnly refresh cookie
  UI->>HTTP: Refresh + CSRF + ambient HttpOnly cookie
  HTTP->>S: Rotate
  S->>DB: Lock identity then family, recheck version/expiry/token
  alt Current unused token
    S->>DB: Consume old hash, insert replacement hash
    S-->>HTTP: Replacement JWT/cookie ticket
  else Consumed token or invalid family
    S->>DB: Commit family revocation
    S-->>HTTP: Reject after commit
  end
```

Refresh-family validity supplements current-account enforcement; it never replaces
enrollment, Trainer scope or business-owner checks. No protected consumer persistence
is accessed directly. Legacy access credentials without sid require one new sign-in.

## Email/recovery sequence

```mermaid
sequenceDiagram
  participant UI as Account/Recovery UI
  participant S as AccountSecurityService
  participant OTP as IdentityOtp
  participant DB as PostgreSQL
  participant Mail as SMTP adapter
  UI->>S: Authenticated email request + current identity proof
  S->>DB: Lock owner and recheck current identity
  S->>OTP: Issue purpose/account/recipient/version challenge
  OTP->>DB: Commit HMAC/cooldown/expiry metadata
  S->>Mail: Send code outside account lock
  UI->>S: Verify challenge ID + code
  S->>OTP: Lock/recheck/increment attempt/consume
  alt Email linking
    S->>DB: Atomically set verified address under uniqueness
    S-->>UI: Replacement current-user JWT
  else Password recovery
    S->>DB: Store hashed restricted reset grant
    S-->>UI: Short-lived reset authorization only
    UI->>S: Matching new passwords + reset authorization
    S->>DB: Lock/recheck/consume grant, BCrypt password, version/revoke
    S-->>UI: Clear cookie and return to Sign In
  end
```

Public recovery starts with a generic request and identical challenge/cooldown
shapes for eligible/ineligible recipients. Actual mail dispatch is queued only
after database commit. No plaintext OTP outbox, broker, fake provider, automatic
Google merge, user-facing device UI or speculative user-administration feature.
Failed attempts/replay revocations must persist even though the outer HTTP request
is rejected. Reset never changes AccountStatus or creates Google-only passwords.

V12 is forward-only after the owner allocated it in chat. Nullable email_verified_at
never fabricates ownership of legacy data; legacy_email_login preserves established
access separately. Original account IDs/passwords/roles and V1-V11 checksums stay.
Canonical rollout requires actual backup/restore and retained-row/hash checks;
fresh/schema tests do not by themselves prove canonical data preservation.
