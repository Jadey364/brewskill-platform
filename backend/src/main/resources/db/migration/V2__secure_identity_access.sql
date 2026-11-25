-- V1 is recovered unchanged from the deployed artifact; evolve it only forwards.
ALTER TABLE user_roles DROP CONSTRAINT user_roles_role_check;
ALTER TABLE user_roles ADD CONSTRAINT user_roles_role_check
    CHECK (role IN ('BARISTA', 'TRAINER', 'MANAGER', 'ADMIN'));

ALTER TABLE users ADD COLUMN authorization_version BIGINT NOT NULL DEFAULT 0
    CHECK (authorization_version >= 0);

-- Existing identity values are already canonicalized by V1 CHECK constraints.
-- Keep BIGINT identifiers and the legacy auth_grants table without consuming it.
