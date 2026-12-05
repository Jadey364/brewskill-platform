# UC01 account-security policies

Source: current owner enhancement request and explicit shared/V12/Mailpit approval,
2026-12-04. This extends the existing UC01 workflow; it does not change BR-01/02/03.

| Rule | Required behavior |
|---|---|
| Optional recovery address | Registration accepts no email and requires no verification. Existing unverified legacy email login is preserved separately from recovery trust. New local email requires OTP verification before email login/recovery. |
| Identity | Exactly one role; existing onboarding and Manager approval remain. Google identity stays keyed by stable provider subject; email management never links/unlinks Google identity or creates a local password for Google-only users. |
| Reauthentication | Local email management requires current password. Google-only management requires fresh same-subject provider proof. Name edits cannot bypass email verification. |
| Email replacement | Old trusted email remains until new address is verified and uniquely claimed. Removing a linked address preserves username or Google access. |
| OTP | Six random digits; purpose/account/version/recipient-bound HMAC; default five-minute validity, sixty-second resend cooldown, five attempts; single use, superseded on replacement, no API code disclosure. |
| Recovery | Same public guidance and budgets for unknown/ineligible recipients. Only verified eligible local accounts receive mail. Verification yields a restricted single-use five-minute reset authorization, never a business bearer. |
| Password reset | Existing password policy and confirmation; no automatic unlock or login; invalidate prior access/refresh sessions and reject reused authorization. |
| Sessions | Five-minute access token; normal session absolute24h/browser-session cookie, Remember Me absolute30d/persistent cookie by default. Rotate refresh token; reuse revokes family. Server logout revokes current family. |
| Remembered identifier (owner2026-12-05 refinement) | The same checkbox additionally saves the last successful submitted username/email and true preference locally. Logout/expiry preserve it; Login restores it with an empty password. Unchecking clears immediately; failed attempts never replace; another successful remembered login replaces. Preference never authenticates; Google behavior unchanged. |
| Local mail | Mailpit is opt-in local development only, inbox loopback8025, SMTP internal. External provider switch uses environment/restart, no source changes. Never commit credentials or OTPs. |

[API details](../../api/uc01-account-security.md),
[implementation design](../../design/uc01-account-security.md),
[traceability](../../traceability/uc01-account-security.md),
[observed verification](../../../.agent/reports/uc01-account-enhancement-verification.md).
