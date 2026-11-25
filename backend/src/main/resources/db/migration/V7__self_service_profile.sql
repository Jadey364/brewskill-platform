-- Do not invent historical account creation times.
ALTER TABLE users ADD COLUMN created_at TIMESTAMPTZ;
ALTER TABLE users ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE users ADD COLUMN google_picture_url VARCHAR(1024);
ALTER TABLE users ADD COLUMN avatar_key VARCHAR(40)
    CHECK (avatar_key IS NULL OR avatar_key ~ '^[0-9a-f-]{36}\.png$');
