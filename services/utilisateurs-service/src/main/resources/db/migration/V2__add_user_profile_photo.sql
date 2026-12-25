ALTER TABLE users
    ADD COLUMN photo_content_type VARCHAR(64),
    ADD COLUMN photo_updated_at TIMESTAMPTZ;

CREATE TABLE user_profile_photos (
    user_id UUID PRIMARY KEY REFERENCES users (id),
    content BYTEA NOT NULL,
    content_type VARCHAR(64) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
