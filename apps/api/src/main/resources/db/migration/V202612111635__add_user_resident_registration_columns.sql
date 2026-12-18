-- Story 1.8: Add resident registration fields to "user" (owned by modules/accounts).
-- Story 1.9 populates these columns; zaloOaUserId is intentionally deferred by architecture.

ALTER TABLE "user"
    ADD COLUMN phone text NULL CHECK (phone IS NULL OR btrim(phone) <> ''),
    ADD COLUMN phone_verified boolean NOT NULL DEFAULT false,
    ADD COLUMN registered_at timestamptz NULL;
