-- Story 1.2: Add staff username/full_name columns to "user" (owned by modules/accounts)
-- and create credential table (owned by core/auth) for Argon2 password authentication.

ALTER TABLE "user"
    ADD COLUMN username text NULL CHECK (username IS NULL OR btrim(username) <> ''),
    ADD COLUMN full_name text NULL CHECK (full_name IS NULL OR btrim(full_name) <> '');

CREATE UNIQUE INDEX uq_user_username_lower
    ON "user" (LOWER(username))
    WHERE username IS NOT NULL;

CREATE TABLE credential (
    user_id uuid PRIMARY KEY REFERENCES "user" (id) ON DELETE RESTRICT,
    password_hash text NOT NULL,
    must_change_password boolean NOT NULL DEFAULT true,
    failed_attempts integer NOT NULL DEFAULT 0 CHECK (failed_attempts >= 0),
    locked_until timestamptz NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
