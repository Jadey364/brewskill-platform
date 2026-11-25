-- Refuse to guess how existing multi-role accounts should be resolved.
DO $$
DECLARE conflicting_ids TEXT;
BEGIN
    SELECT string_agg(user_id::TEXT,',' ORDER BY user_id) INTO conflicting_ids
    FROM (SELECT user_id FROM user_roles GROUP BY user_id HAVING count(*)>1) conflicts;
    IF conflicting_ids IS NOT NULL THEN
        RAISE EXCEPTION 'Explicit role remediation required for account IDs: %', conflicting_ids
            USING ERRCODE='23514';
    END IF;
END $$;

-- A user row lock in the aggregate serializes transitions; uniqueness is also
-- authoritative for concurrent direct inserts into the role table.
ALTER TABLE user_roles ADD CONSTRAINT user_roles_single_assignment UNIQUE(user_id);
ALTER TABLE user_default_roles ADD CONSTRAINT user_default_roles_single_selection UNIQUE(user_id);

CREATE OR REPLACE FUNCTION validate_identity_roles() RETURNS TRIGGER
LANGUAGE plpgsql SET search_path FROM CURRENT AS $$
DECLARE uid BIGINT; state VARCHAR; assigned TEXT[]; defaults TEXT[];
BEGIN
    IF TG_TABLE_NAME='users' THEN uid=COALESCE(NEW.id,OLD.id);
    ELSE uid=COALESCE(NEW.user_id,OLD.user_id); END IF;
    SELECT onboarding_status INTO state FROM users WHERE id=uid;
    IF NOT FOUND THEN RETURN NULL; END IF;
    SELECT COALESCE(array_agg(role ORDER BY role),ARRAY[]::TEXT[]) INTO assigned FROM user_roles WHERE user_id=uid;
    SELECT COALESCE(array_agg(role ORDER BY role),ARRAY[]::TEXT[]) INTO defaults FROM user_default_roles WHERE user_id=uid;
    IF (state='COMPLETED' AND (cardinality(assigned)<>1 OR defaults<>assigned))
       OR (state<>'COMPLETED' AND (cardinality(assigned)<>0 OR cardinality(defaults)<>0)) THEN
        RAISE EXCEPTION 'Invalid single-role identity state' USING ERRCODE='23514';
    END IF;
    RETURN NULL;
END $$;
UPDATE users SET onboarding_status=onboarding_status;
