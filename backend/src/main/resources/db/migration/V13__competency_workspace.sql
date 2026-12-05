-- UC02 / Vo Nguyen Ngoc Bich; owner allocation recorded before creation.
-- Legacy creation/update dates are unknown and intentionally remain NULL.
ALTER TABLE competency_groups
    ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','ARCHIVED')),
    ADD COLUMN created_at TIMESTAMPTZ,
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD CONSTRAINT competency_group_dates CHECK (updated_at >= created_at);
ALTER TABLE competency_skills
    ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','ARCHIVED')),
    ADD COLUMN created_at TIMESTAMPTZ,
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD CONSTRAINT competency_skill_dates CHECK (updated_at >= created_at);
ALTER TABLE competency_criteria
    ADD COLUMN scoring_guide JSONB NOT NULL DEFAULT '[]'::jsonb
        CHECK (jsonb_typeof(scoring_guide) = 'array');
-- Existing duplicate names are preserved. Serialized provider writes validate new names.
CREATE INDEX competency_group_name_idx ON competency_groups(lower(btrim(name)));
CREATE INDEX competency_skill_name_idx ON competency_skills(group_id, lower(btrim(name)));
CREATE INDEX competency_skill_status_idx ON competency_skills(group_id, status);
