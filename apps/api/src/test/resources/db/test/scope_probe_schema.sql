CREATE TABLE IF NOT EXISTS scope_probe_item (
    id uuid PRIMARY KEY,
    resident_id uuid NOT NULL,
    assignee_id uuid NOT NULL,
    owner_officer_id uuid NOT NULL,
    title text NOT NULL
);
