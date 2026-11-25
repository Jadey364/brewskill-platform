-- Trusted provisioning and existing accounts retain their established login behavior.
ALTER TABLE users ADD COLUMN email_verification_status VARCHAR(16) NOT NULL DEFAULT 'TRUSTED'
    CHECK (email_verification_status IN ('TRUSTED', 'PENDING', 'VERIFIED'));
ALTER TABLE users ADD COLUMN email_verified_at TIMESTAMP WITH TIME ZONE;

CREATE TABLE email_verification_tokens (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE CHECK (LENGTH(token_hash) = 64),
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    consumed_at TIMESTAMP WITH TIME ZONE,
    CHECK (expires_at > issued_at)
);

CREATE TABLE auth_request_limits (
    bucket_key VARCHAR(64) PRIMARY KEY,
    request_count INTEGER NOT NULL CHECK (request_count > 0),
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX auth_request_limits_expiry_idx ON auth_request_limits(expires_at);
