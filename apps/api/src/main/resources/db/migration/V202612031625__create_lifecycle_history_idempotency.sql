-- Story 0.8: minimal report_group aggregate root (core/lifecycle), append-only history_event
-- (core/history), and idempotency_key (core/idempotency).

CREATE TABLE report_group (
    id uuid PRIMARY KEY,
    status text NOT NULL CHECK (status IN (
        'SUBMITTED',
        'RECEIVED',
        'IN_PROGRESS',
        'COMPLETED',
        'REJECTED',
        'CLOSED',
        'MERGED'
    )),
    merged_into_id uuid NULL REFERENCES report_group (id) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT chk_report_group_merged_into CHECK (
        (status = 'MERGED' AND merged_into_id IS NOT NULL)
        OR (status <> 'MERGED' AND merged_into_id IS NULL)
    )
);

CREATE TABLE history_event (
    id uuid PRIMARY KEY,
    event_type text NOT NULL,
    scope text NOT NULL CHECK (scope IN ('CASE', 'CONFIG', 'ACCOUNT')),
    actor_type text NOT NULL CHECK (actor_type IN ('USER', 'SYSTEM', 'AI')),
    actor_user_id uuid NULL,
    report_group_id uuid NULL,
    affected_report_ids jsonb NULL,
    occurred_at timestamptz NOT NULL,
    payload jsonb NOT NULL,
    CONSTRAINT chk_history_event_actor CHECK (
        (actor_type = 'USER' AND actor_user_id IS NOT NULL)
        OR (actor_type IN ('SYSTEM', 'AI') AND actor_user_id IS NULL)
    ),
    CONSTRAINT chk_history_event_case_group CHECK (
        scope <> 'CASE' OR report_group_id IS NOT NULL
    )
);

CREATE INDEX idx_history_event_scope_occurred_at ON history_event (scope, occurred_at);
CREATE INDEX idx_history_event_group_id ON history_event (report_group_id) WHERE report_group_id IS NOT NULL;
CREATE INDEX idx_history_event_affected_reports ON history_event USING GIN (affected_report_ids)
    WHERE affected_report_ids IS NOT NULL;

CREATE FUNCTION prevent_history_event_mutation()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'history_event is append-only; % is not allowed', TG_OP
        USING ERRCODE = '55000';
END;
$$;

CREATE TRIGGER trg_history_event_append_only
BEFORE UPDATE OR DELETE ON history_event
FOR EACH ROW
EXECUTE FUNCTION prevent_history_event_mutation();

CREATE TABLE idempotency_key (
    id uuid PRIMARY KEY,
    account_id uuid NOT NULL,
    command_name text NOT NULL,
    idempotency_key text NOT NULL,
    request_hash text NOT NULL,
    resource_id uuid NULL,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_idempotency_key_triplet UNIQUE (account_id, command_name, idempotency_key)
);

CREATE INDEX idx_idempotency_key_created_at ON idempotency_key (created_at);
