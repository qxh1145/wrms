-- Test-only ordinary table for PostgreSQL read-only transaction proofs.
-- Not a TEMP table (TEMP tables can allow writes inside read-only transactions).
CREATE TABLE IF NOT EXISTS readonly_probe (
	id UUID PRIMARY KEY,
	note TEXT NOT NULL
);
