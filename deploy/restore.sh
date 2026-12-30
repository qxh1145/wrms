#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
COMPOSE_FILE="${CFRMS_COMPOSE_FILE:-$REPO_ROOT/deploy/compose.demo.yaml}"
ENV_FILE="${DEPLOY_ENV_FILE:-$REPO_ROOT/deploy/.env.demo}"
SNAPSHOT_ID="${1:-${RESTIC_SNAPSHOT_ID:-latest}}"

if [[ -f "$ENV_FILE" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a
fi

if [[ -z "${RESTIC_REPOSITORY:-}" ]]; then
  echo "ERROR: RESTIC_REPOSITORY is required." >&2
  exit 1
fi

if [[ -z "${RESTIC_PASSWORD:-}" && -z "${RESTIC_PASSWORD_FILE:-}" && -z "${RESTIC_PASSWORD_COMMAND:-}" ]]; then
  echo "ERROR: Restic decryption credentials missing (set RESTIC_PASSWORD, RESTIC_PASSWORD_FILE, or RESTIC_PASSWORD_COMMAND)." >&2
  exit 1
fi

# Resolve CFRMS_COMMIT from checked-out HEAD when DEPLOY_ENV_FILE leaves it blank (matches backup.sh).
if [[ -z "${CFRMS_COMMIT:-}" ]]; then
  CFRMS_COMMIT="$(git -C "$REPO_ROOT" rev-parse HEAD 2>/dev/null || true)"
  export CFRMS_COMMIT
fi

for var in CFRMS_DB_NAME CFRMS_DB_USER CFRMS_DB_PASSWORD CFRMS_DOMAIN CFRMS_SOURCE_URL CFRMS_COMMIT CFRMS_SIGNING_SECRET CFRMS_INITIAL_ADMIN_USERNAME CFRMS_INITIAL_ADMIN_PASSWORD CFRMS_ZALO_APP_SECRET; do
  if [[ -z "${!var:-}" ]]; then
    echo "ERROR: Missing required variable '$var'." >&2
    exit 1
  fi
done

if [[ ! "$CFRMS_DB_NAME" =~ ^[a-zA-Z0-9_]+$ || ! "$CFRMS_DB_USER" =~ ^[a-zA-Z0-9_]+$ ]]; then
  echo "ERROR: CFRMS_DB_NAME and CFRMS_DB_USER must match ^[a-zA-Z0-9_]+$." >&2
  exit 1
fi

compose_cmd=(docker compose -f "$COMPOSE_FILE")
if [[ -f "$ENV_FILE" ]]; then
  compose_cmd+=(--env-file "$ENV_FILE")
fi

RESTORE_DIR="$(mktemp -d)"
chmod 700 "$RESTORE_DIR"
cleanup() {
  rm -rf "$RESTORE_DIR"
}
trap cleanup EXIT

echo "Step 1/7: Verifying and extracting encrypted snapshot '$SNAPSHOT_ID'..."
if [[ "$SNAPSHOT_ID" == "latest" ]]; then
  if ! snapshot_meta="$(restic snapshots --tag cfrms-demo --host cfrms-demo --latest 1 --json)" \
    || ! printf '%s' "$snapshot_meta" | grep -Fq '"id"'; then
    echo "ERROR: No matching snapshot found for tag 'cfrms-demo' / host 'cfrms-demo' or restic decryption failed." >&2
    exit 1
  fi
else
  if ! snapshot_meta="$(restic snapshots --tag cfrms-demo --host cfrms-demo "$SNAPSHOT_ID" --json)" \
    || ! printf '%s' "$snapshot_meta" | grep -Fq '"id"'; then
    echo "ERROR: Snapshot '$SNAPSHOT_ID' not found for tag 'cfrms-demo' / host 'cfrms-demo' or restic decryption failed." >&2
    exit 1
  fi
fi

if ! restic restore "$SNAPSHOT_ID" --tag cfrms-demo --host cfrms-demo --target "$RESTORE_DIR"; then
  echo "ERROR: Restic restore failed for snapshot '$SNAPSHOT_ID'." >&2
  exit 1
fi

if [[ ! -s "$RESTORE_DIR/db/cfrms.dump" || ! -d "$RESTORE_DIR/uploads" ]]; then
  echo "ERROR: Restored snapshot is incomplete (expected db/cfrms.dump and uploads/)." >&2
  exit 1
fi

echo "Step 2/7: Stopping Caddy, API, and AI services before mutating state..."
if ! "${compose_cmd[@]}" stop caddy api ai; then
  echo "ERROR: Failed to stop caddy/api/ai." >&2
  exit 1
fi

echo "Step 3/7: Ensuring PostgreSQL is running and healthy..."
if ! "${compose_cmd[@]}" up -d postgres; then
  echo "ERROR: Failed to start postgres." >&2
  exit 1
fi

# Check over TCP: on a new volume the image first runs a temporary server that only answers on the socket.
pg_ready=0
for ((i = 1; i <= 20; i++)); do
  if "${compose_cmd[@]}" exec -T postgres pg_isready -h 127.0.0.1 -U "$CFRMS_DB_USER" -d postgres >/dev/null 2>&1; then
    pg_ready=1
    break
  fi
  sleep 2
done
if [[ "$pg_ready" -ne 1 ]]; then
  echo "ERROR: PostgreSQL did not become ready in time." >&2
  exit 1
fi

echo "Step 4/7: Restoring PostgreSQL database '$CFRMS_DB_NAME'..."
if ! "${compose_cmd[@]}" exec -T postgres psql -U "$CFRMS_DB_USER" -d postgres -v ON_ERROR_STOP=1 -c \
  "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '${CFRMS_DB_NAME}' AND pid <> pg_backend_pid();"; then
  echo "ERROR: Failed to terminate active DB sessions." >&2
  exit 1
fi

# One -c per statement: psql sends each -c as one transaction, and DROP DATABASE cannot run inside a shared one.
if ! "${compose_cmd[@]}" exec -T postgres psql -U "$CFRMS_DB_USER" -d postgres -v ON_ERROR_STOP=1 \
  -c "DROP DATABASE IF EXISTS \"${CFRMS_DB_NAME}\";" \
  -c "CREATE DATABASE \"${CFRMS_DB_NAME}\" OWNER \"${CFRMS_DB_USER}\";"; then
  echo "ERROR: Failed to recreate database '$CFRMS_DB_NAME'." >&2
  exit 1
fi

if ! "${compose_cmd[@]}" exec -T postgres pg_restore -U "$CFRMS_DB_USER" -d "$CFRMS_DB_NAME" --no-owner --no-privileges --exit-on-error < "$RESTORE_DIR/db/cfrms.dump"; then
  echo "ERROR: pg_restore failed." >&2
  exit 1
fi

echo "Step 5/7: Restoring uploads storage volume..."
if ! tar -C "$RESTORE_DIR/uploads" -cf - . | "${compose_cmd[@]}" run --rm --no-deps -T --entrypoint "" api sh -c 'find /var/lib/cfrms/uploads -mindepth 1 -delete && tar -C /var/lib/cfrms/uploads -xf -'; then
  echo "ERROR: Failed to restore uploads volume." >&2
  exit 1
fi

echo "Step 6/7: Running expired-data purge BEFORE opening API (AD-15 rule 8)..."
if ! "${compose_cmd[@]}" run --rm --no-deps api \
  --spring.main.web-application-type=none \
  --cfrms.jobs.enabled=false \
  --cfrms.maintenance.run-purge-and-exit=true; then
  echo "ERROR: Pre-open purge failed. API and Caddy remain stopped." >&2
  exit 1
fi

echo "Step 7/7: Starting AI, API, and Caddy..."
if ! "${compose_cmd[@]}" up -d ai api caddy; then
  echo "ERROR: Failed to start ai/api/caddy after restore." >&2
  exit 1
fi

echo "OK: Restore and pre-open purge completed from snapshot '$SNAPSHOT_ID'."
