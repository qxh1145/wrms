CREATE TABLE domain (
    id uuid PRIMARY KEY,
    code text NOT NULL UNIQUE,
    name text NOT NULL,
    hidden_at timestamptz NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);

CREATE TABLE category (
    id uuid PRIMARY KEY,
    domain_id uuid NOT NULL REFERENCES domain(id) ON DELETE RESTRICT,
    code text NOT NULL UNIQUE,
    name text NOT NULL,
    hidden_at timestamptz NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);

CREATE INDEX idx_category_domain_id
    ON category (domain_id);

CREATE TABLE unit (
    id uuid PRIMARY KEY,
    code text NOT NULL UNIQUE,
    name text NOT NULL,
    unit_type text NOT NULL CHECK (unit_type IN ('SPECIALIZED_DEPARTMENT', 'PUBLIC_SERVICE_UNIT', 'EXTERNAL_AGENCY')),
    mode text NOT NULL CHECK (mode IN ('IN_SYSTEM', 'EXTERNAL')),
    hidden_at timestamptz NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);
