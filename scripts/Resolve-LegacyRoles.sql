-- Operator-only, after explicit owner authorization and migration target V5.
-- psql variables: resolution_json and authorization_reference. Example shape:
-- [{"userId":123,"expectedVersion":2,"role":"BARISTA"}]
-- A null role explicitly returns the scoped account to first-time onboarding.
-- Do not execute against accounts not explicitly approved by the owner.
BEGIN;
CREATE TEMP TABLE approved_role_resolutions ON COMMIT DROP AS
    SELECT * FROM jsonb_to_recordset(:'resolution_json'::jsonb)
        AS entry("userId" BIGINT,"expectedVersion" BIGINT,role TEXT);
ALTER TABLE approved_role_resolutions ADD PRIMARY KEY("userId");
CREATE TEMP TABLE resolution_authority ON COMMIT DROP AS
    SELECT :'authorization_reference'::TEXT AS reference;
DO $$
DECLARE entry RECORD; current_user_row RECORD; previous TEXT[]; defaults TEXT[]; resolved TEXT[];
BEGIN
    IF NOT EXISTS (SELECT 1 FROM approved_role_resolutions)
       OR EXISTS (SELECT 1 FROM approved_role_resolutions WHERE "userId" IS NULL OR "expectedVersion" IS NULL OR (role IS NOT NULL AND role NOT IN ('BARISTA','TRAINER')))
       OR EXISTS (SELECT 1 FROM resolution_authority WHERE reference IS NULL OR length(trim(reference))=0 OR length(reference)>500) THEN
        RAISE EXCEPTION 'Explicit valid resolutions and authorization reference are required';
    END IF;
    FOR entry IN SELECT * FROM approved_role_resolutions ORDER BY "userId" LOOP
        SELECT * INTO current_user_row FROM users WHERE id=entry."userId" FOR UPDATE;
        IF NOT FOUND OR current_user_row.authorization_version<>entry."expectedVersion" OR current_user_row.onboarding_status<>'COMPLETED' THEN
            RAISE EXCEPTION 'Account state/version changed for ID %',entry."userId";
        END IF;
        SELECT array_agg(role ORDER BY role) INTO previous FROM user_roles WHERE user_id=entry."userId";
        SELECT array_agg(role ORDER BY role) INTO defaults FROM user_default_roles WHERE user_id=entry."userId";
        IF previous IS DISTINCT FROM ARRAY['BARISTA','TRAINER']::TEXT[] THEN
            RAISE EXCEPTION 'Account ID % is not an eligible legacy conflict',entry."userId";
        END IF;
        resolved=CASE WHEN entry.role IS NULL THEN ARRAY[]::TEXT[] ELSE ARRAY[entry.role] END;
        INSERT INTO role_policy_remediations(user_id,previous_roles,previous_default_roles,resolved_roles,
            previous_onboarding_status,resolved_onboarding_status,previous_version,resolved_version,authorization_reference)
        VALUES(entry."userId",previous,COALESCE(defaults,ARRAY[]::TEXT[]),resolved,current_user_row.onboarding_status,
            CASE WHEN entry.role IS NULL THEN 'NOT_SELECTED' ELSE 'COMPLETED' END,
            current_user_row.authorization_version,current_user_row.authorization_version+1,(SELECT reference FROM resolution_authority));
        DELETE FROM user_default_roles WHERE user_id=entry."userId";
        DELETE FROM user_roles WHERE user_id=entry."userId";
        IF entry.role IS NOT NULL THEN
            INSERT INTO user_roles VALUES(entry."userId",entry.role);
            INSERT INTO user_default_roles VALUES(entry."userId",entry.role);
        END IF;
        UPDATE users SET onboarding_status=CASE WHEN entry.role IS NULL THEN 'NOT_SELECTED' ELSE 'COMPLETED' END,
            authorization_version=authorization_version+1 WHERE id=entry."userId";
        DELETE FROM identity_contexts WHERE user_id=entry."userId";
    END LOOP;
END $$;
COMMIT;
