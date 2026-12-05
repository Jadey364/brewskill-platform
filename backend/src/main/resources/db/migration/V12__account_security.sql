-- Owner-directed UC01 allocation, 2026-12-04. V1-V11 are unchanged.
-- Preserve legacy email login access without inventing recovery ownership proof.
ALTER TABLE users ADD COLUMN email_verified_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE users ADD CONSTRAINT verified_email_requires_address CHECK (email_verified_at IS NULL OR email IS NOT NULL);
ALTER TABLE users ADD COLUMN legacy_email_login BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE users ALTER COLUMN legacy_email_login SET DEFAULT FALSE;
ALTER TABLE identity_contexts ADD COLUMN remember_me BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE identity_contexts DROP CONSTRAINT identity_contexts_purpose_check;
ALTER TABLE identity_contexts ADD CONSTRAINT identity_contexts_purpose_check
    CHECK (purpose IN ('ONBOARDING','GOOGLE_HANDOFF','GOOGLE_REAUTH'));

CREATE TABLE identity_refresh_sessions (
    id UUID PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    authorization_version BIGINT NOT NULL CHECK (authorization_version >= 0),
    remember_me BOOLEAN NOT NULL,
    authentication_method VARCHAR(16) NOT NULL CHECK (authentication_method IN ('PASSWORD','GOOGLE')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    CHECK (expires_at > created_at)
);
CREATE INDEX identity_refresh_user_idx ON identity_refresh_sessions(user_id);
CREATE INDEX identity_refresh_expiry_idx ON identity_refresh_sessions(expires_at);
CREATE TABLE identity_refresh_tokens (
    token_hash VARCHAR(64) PRIMARY KEY CHECK (length(token_hash)=64),
    session_id UUID NOT NULL REFERENCES identity_refresh_sessions(id) ON DELETE CASCADE,
    consumed_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX identity_refresh_token_session_idx ON identity_refresh_tokens(session_id);

CREATE TABLE identity_email_challenges (
    id UUID PRIMARY KEY,
    request_key VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    authorization_version BIGINT NOT NULL,
    purpose VARCHAR(20) NOT NULL CHECK (purpose IN ('EMAIL_LINK','PASSWORD_RESET')),
    email VARCHAR(254) NOT NULL CHECK (email=lower(email)),
    otp_mac VARCHAR(64) NOT NULL CHECK (length(otp_mac)=64),
    attempts INTEGER NOT NULL DEFAULT 0 CHECK (attempts BETWEEN 0 AND 10),
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    consumed_at TIMESTAMP WITH TIME ZONE,
    CHECK (expires_at > issued_at)
);
CREATE TABLE identity_reset_grants (
    token_hash VARCHAR(64) PRIMARY KEY CHECK (length(token_hash)=64),
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    authorization_version BIGINT NOT NULL,
    email VARCHAR(254) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    consumed_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX identity_reset_user_idx ON identity_reset_grants(user_id);
CREATE INDEX identity_reset_expiry_idx ON identity_reset_grants(expires_at);
CREATE INDEX identity_email_expiry_idx ON identity_email_challenges(expires_at);
