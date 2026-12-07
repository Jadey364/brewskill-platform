-- UC-04 full implementation: secure media upload, drafts and history.
-- V11 is applied and immutable; this forward migration extends it.
ALTER TABLE practice_evidence ALTER COLUMN file_url DROP NOT NULL;
ALTER TABLE practice_evidence ALTER COLUMN submission_date DROP NOT NULL;

ALTER TABLE practice_evidence ADD COLUMN media_key VARCHAR(48);
ALTER TABLE practice_evidence ADD COLUMN media_type VARCHAR(20);
ALTER TABLE practice_evidence ADD COLUMN media_size BIGINT;
ALTER TABLE practice_evidence ADD COLUMN original_filename VARCHAR(255);
ALTER TABLE practice_evidence ADD COLUMN updated_date TIMESTAMP WITH TIME ZONE;

UPDATE practice_evidence SET updated_date = submission_date WHERE updated_date IS NULL;

ALTER TABLE practice_evidence ADD CONSTRAINT practice_evidence_status_check
    CHECK (status IN ('DRAFT', 'PENDING', 'ASSESSED'));
ALTER TABLE practice_evidence ADD CONSTRAINT practice_evidence_source_check
    CHECK ((file_url IS NOT NULL) <> (media_key IS NOT NULL));
ALTER TABLE practice_evidence ADD CONSTRAINT practice_evidence_media_check
    CHECK (media_key IS NULL OR (
        media_type IN ('image/jpeg', 'video/mp4')
        AND media_size BETWEEN 1 AND 52428800
        AND original_filename IS NOT NULL));
ALTER TABLE practice_evidence ADD CONSTRAINT practice_evidence_submission_check
    CHECK (status = 'DRAFT' OR submission_date IS NOT NULL);

CREATE INDEX practice_evidence_barista_status_idx
    ON practice_evidence (barista_id, status);