-- Story 0.9: Runtime configuration settings table (AD-16).
CREATE TABLE setting (
    key text PRIMARY KEY,
    value text NOT NULL,
    value_type text NOT NULL CHECK (value_type IN ('STRING', 'INTEGER', 'BOOLEAN', 'JSON')),
    updated_at timestamptz NOT NULL
);
