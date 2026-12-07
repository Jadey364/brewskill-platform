-- Owner-allocated V17: preserve existing identities; fill only missing Google usernames.
DO $$
DECLARE
    account_id BIGINT;
    candidate TEXT;
BEGIN
    FOR account_id IN SELECT id FROM users WHERE google_subject IS NOT NULL AND username IS NULL ORDER BY id LOOP
        LOOP
            candidate := 'google.' || replace(gen_random_uuid()::text, '-', '');
            BEGIN
                UPDATE users SET username = candidate WHERE id = account_id AND username IS NULL;
                EXIT;
            EXCEPTION WHEN unique_violation THEN
                -- A local or concurrent account already owns the candidate; generate another.
            END;
        END LOOP;
    END LOOP;
END $$;

-- Existing deferred identity triggers must be checked before changing the table definition.
SET CONSTRAINTS ALL IMMEDIATE;

ALTER TABLE users ADD CONSTRAINT google_username_required
    CHECK (google_subject IS NULL OR username IS NOT NULL);
