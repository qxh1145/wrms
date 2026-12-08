-- Story 0.11: Notification ledger, FCM device tokens, and background job execution logs (AD-10, AD-13).
-- ON DELETE RESTRICT on recipient_id / user_id is intentional: accounts use locked_at instead of
-- hard deletion (AD-5 / FR-2), matching session(user_id).

CREATE TABLE notification (
    id uuid PRIMARY KEY,
    recipient_id uuid NOT NULL REFERENCES "user" (id) ON DELETE RESTRICT,
    type text NOT NULL CHECK (type IN ('REPORT_STATUS_CHANGED', 'TASK_ASSIGNED', 'TASK_ON_HOLD', 'SYSTEM_TEST')),
    object_id uuid NOT NULL,
    params jsonb NOT NULL DEFAULT '{}'::jsonb,
    created_at timestamptz NOT NULL,
    read_at timestamptz NULL,
    pushed_at timestamptz NULL,
    push_claimed_until timestamptz NULL,
    push_attempts int NOT NULL DEFAULT 0 CHECK (push_attempts >= 0),
    next_push_attempt_at timestamptz NULL,
    push_abandoned_at timestamptz NULL
);

CREATE INDEX idx_notification_recipient_created_at
    ON notification (recipient_id, created_at DESC);

CREATE INDEX idx_notification_pending_push
    ON notification (created_at ASC, id ASC)
    WHERE pushed_at IS NULL AND push_abandoned_at IS NULL;

CREATE TABLE device_token (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES "user" (id) ON DELETE RESTRICT,
    token text NOT NULL UNIQUE,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);

CREATE INDEX idx_device_token_user_id
    ON device_token (user_id);

CREATE TABLE job_run (
    id uuid PRIMARY KEY,
    job_name text NOT NULL CHECK (job_name IN ('SESSION_CLEANUP', 'IDEMPOTENCY_CLEANUP', 'UNATTACHED_IMAGE_CLEANUP', 'NOTIFICATION_PUSH')),
    started_at timestamptz NOT NULL,
    finished_at timestamptz NOT NULL,
    status text NOT NULL CHECK (status IN ('SUCCEEDED', 'FAILED')),
    processed_count int NOT NULL CHECK (processed_count >= 0),
    error_code text NULL
);

CREATE INDEX idx_job_run_job_name_started_at
    ON job_run (job_name, started_at DESC, id DESC);
