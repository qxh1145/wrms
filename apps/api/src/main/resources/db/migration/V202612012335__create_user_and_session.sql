-- Story 0.7: minimal user table (owned by modules/accounts) and server-side session table
-- (owned by core/auth). "user" is quoted because user is a PostgreSQL reserved keyword.

CREATE TABLE "user" (
    id uuid PRIMARY KEY,
    role text NOT NULL CHECK (role IN ('RESIDENT', 'TASK_ASSIGNEE', 'WARD_OFFICER', 'WARD_LEADER', 'ADMIN')),
    locked_at timestamptz NULL,
    zalo_id text NULL
);

CREATE UNIQUE INDEX uq_user_zalo_id ON "user" (zalo_id) WHERE zalo_id IS NOT NULL;

CREATE TABLE session (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES "user" (id) ON DELETE RESTRICT,
    token_hash text NOT NULL UNIQUE,
    client_type text NOT NULL CHECK (client_type IN ('web', 'mini_app', 'mobile')),
    created_at timestamptz NOT NULL,
    last_active_at timestamptz NOT NULL,
    expires_at timestamptz NOT NULL,
    max_expires_at timestamptz NOT NULL
);

CREATE INDEX idx_session_user_id ON session (user_id);
CREATE INDEX idx_session_expires_at ON session (expires_at);
CREATE INDEX idx_session_max_expires_at ON session (max_expires_at);
