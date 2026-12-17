CREATE TABLE learning_practical_media (
    id UUID PRIMARY KEY,
    owner_id BIGINT NOT NULL REFERENCES users(id),
    skill_id BIGINT NOT NULL REFERENCES competency_skills(id),
    kind VARCHAR(10) NOT NULL CHECK (kind IN ('VIDEO', 'IMAGE')),
    technique VARCHAR(120) NOT NULL,
    description VARCHAR(600) NOT NULL,
    classification VARCHAR(10) NOT NULL CHECK (classification IN ('CORRECT', 'MISTAKE', 'REFERENCE')),
    tags VARCHAR(200) NOT NULL,
    author VARCHAR(160) NOT NULL,
    license VARCHAR(160) NOT NULL,
    attribution VARCHAR(400) NOT NULL,
    source_url VARCHAR(600),
    mime_type VARCHAR(20) NOT NULL CHECK (mime_type IN ('video/mp4', 'image/png', 'image/jpeg')),
    size_bytes BIGINT NOT NULL CHECK (size_bytes BETWEEN 1 AND 10485760),
    duration_ms INTEGER NOT NULL CHECK (duration_ms BETWEEN 0 AND 60000),
    status VARCHAR(10) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'APPROVED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewer_id BIGINT REFERENCES users(id),
    review_note VARCHAR(2000),
    reviewed_at TIMESTAMPTZ,
    CHECK ((kind = 'VIDEO' AND mime_type = 'video/mp4' AND duration_ms > 0)
        OR (kind = 'IMAGE' AND mime_type <> 'video/mp4' AND duration_ms = 0)),
    CHECK ((status = 'DRAFT' AND reviewer_id IS NULL AND reviewed_at IS NULL)
        OR (status <> 'DRAFT' AND reviewer_id IS NOT NULL AND reviewer_id <> owner_id AND reviewed_at IS NOT NULL))
);

CREATE INDEX learning_practical_media_skill_status ON learning_practical_media (skill_id, status);

ALTER TABLE learning_generation_jobs DROP CONSTRAINT learning_generation_jobs_mode_check;
ALTER TABLE learning_generation_jobs ADD CONSTRAINT learning_generation_jobs_mode_check
    CHECK (mode IN ('GENERATE', 'RENDER', 'PRACTICAL'));
