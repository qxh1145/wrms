-- Story 2.1: resident personal data processing consent (owned by modules/submission).
-- Stores one row per (user_id, version); original consented_at is preserved on replay.

CREATE TABLE consent (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES "user" (id) ON DELETE RESTRICT,
    version integer NOT NULL CHECK (version > 0),
    consented_at timestamptz NOT NULL,
    CONSTRAINT uq_consent_user_version UNIQUE (user_id, version)
);
