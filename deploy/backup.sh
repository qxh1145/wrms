#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
COMPOSE_FILE="${CFRMS_COMPOSE_FILE:-$REPO_ROOT/deploy/compose.demo.yaml}"
ENV_FILE="${DEPLOY_ENV_FILE:-$REPO_ROOT/deploy/.env.demo}"
ACCOUNTS_FILE="${CFRMS_ACCOUNTS_FILE:-$REPO_ROOT/deploy/demo-accounts.md}"
UPLOADS_VOLUME="${CFRMS_UPLOADS_VOLUME:-cfrms_demo_uploads}"

if [[ -f "$ENV_FILE" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a
fi

if [[ ! -f "$ACCOUNTS_FILE" ]]; then
  echo "ERROR: Accounts ledger not found at '$ACCOUNTS_FILE'." >&2
  exit 1
fi

# User decision (13/12/2026): stop before creating or deleting any snapshot until two key holders are designated.
if ! grep -Eq '^BACKUP_KEY_HOLDERS_STATUS:[[:space:]]*DESIGNATED[[:space:]]*$' "$ACCOUNTS_FILE"; then
  echo "ERROR: Backup blocked — '$ACCOUNTS_FILE' must declare 'BACKUP_KEY_HOLDERS_STATUS: DESIGNATED' after two key holders are chosen." >&2
  exit 1
fi

trim_ws() {
  local s="$1"
  s="${s#"${s%%[![:space:]]*}"}"
  s="${s%"${s##*[![:space:]]}"}"
  printf '%s' "$s"
}

is_placeholder() {
  local trimmed upper
  trimmed="$(trim_ws "${1:-}")"
  upper="$(printf '%s' "$trimmed" | tr '[:lower:]' '[:upper:]')"
  [[ -z "$upper" || "$upper" == "PENDING" || "$upper" == "TBD" || "$upper" == "TODO" || "$upper" == "CHANGE_ME" ]]
}

holder_1="$(trim_ws "${CFRMS_BACKUP_KEY_HOLDER_1:-}")"
holder_2="$(trim_ws "${CFRMS_BACKUP_KEY_HOLDER_2:-}")"

if is_placeholder "$holder_1" || is_placeholder "$holder_2"; then
  echo "ERROR: Both CFRMS_BACKUP_KEY_HOLDER_1 and CFRMS_BACKUP_KEY_HOLDER_2 must be designated (non-placeholder names)." >&2
  exit 1
fi

if [[ "$holder_1" == "$holder_2" ]]; then
  echo "ERROR: CFRMS_BACKUP_KEY_HOLDER_1 and CFRMS_BACKUP_KEY_HOLDER_2 must be two distinct people." >&2
  exit 1
fi

if [[ -z "${RESTIC_REPOSITORY:-}" ]]; then
  echo "ERROR: RESTIC_REPOSITORY is required (off-host encrypted restic repository)." >&2
  exit 1
fi

if [[ -z "${RESTIC_PASSWORD:-}" && -z "${RESTIC_PASSWORD_FILE:-}" && -z "${RESTIC_PASSWORD_COMMAND:-}" ]]; then
  echo "ERROR: Restic encryption credentials missing (set RESTIC_PASSWORD, RESTIC_PASSWORD_FILE, or RESTIC_PASSWORD_COMMAND)." >&2
  exit 1
fi

if [[ -z "${CFRMS_DB_NAME:-}" || -z "${CFRMS_DB_USER:-}" || -z "${CFRMS_DB_PASSWORD:-}" ]]; then
  echo "ERROR: CFRMS_DB_NAME, CFRMS_DB_USER, and CFRMS_DB_PASSWORD are required." >&2
  exit 1
fi

# Ensure compose.demo.yaml variable interpolation succeeds even when DEPLOY_ENV_FILE leaves CFRMS_COMMIT blank.
if [[ -z "${CFRMS_COMMIT:-}" ]]; then
  CFRMS_COMMIT="$(git -C "$REPO_ROOT" rev-parse HEAD 2>/dev/null || echo 'backup-unknown')"
  export CFRMS_COMMIT
fi

compose_cmd=(docker compose -f "$COMPOSE_FILE")
if [[ -f "$ENV_FILE" ]]; then
  compose_cmd+=(--env-file "$ENV_FILE")
fi

STAGE_DIR="$(mktemp -d)"
chmod 700 "$STAGE_DIR"
cleanup() {
  rm -rf "$STAGE_DIR"
}
trap cleanup EXIT

mkdir -p "$STAGE_DIR/db" "$STAGE_DIR/uploads"

echo "Step 1/5: Verifying restic repository connectivity..."
if ! restic snapshots --latest 1 >/dev/null; then
  echo "ERROR: Failed to access or decrypt RESTIC_REPOSITORY '$RESTIC_REPOSITORY'." >&2
  exit 1
fi

echo "Step 2/5: Dumping PostgreSQL database..."
if ! "${compose_cmd[@]}" exec -T postgres pg_dump -U "$CFRMS_DB_USER" -d "$CFRMS_DB_NAME" --format=custom --no-owner --no-privileges > "$STAGE_DIR/db/cfrms.dump"; then
  echo "ERROR: PostgreSQL pg_dump failed." >&2
  exit 1
fi

if [[ ! -s "$STAGE_DIR/db/cfrms.dump" ]]; then
  echo "ERROR: PostgreSQL dump file is empty." >&2
  exit 1
fi

echo "Step 3/5: Snapshotting uploads storage volume..."
if ! docker run --rm -v "${UPLOADS_VOLUME}:/uploads:ro" alpine:3.21 tar -C /uploads -cf - . | tar -C "$STAGE_DIR/uploads" -xf -; then
  echo "ERROR: Failed to export uploads storage volume '$UPLOADS_VOLUME'." >&2
  exit 1
fi

echo "Step 4/5: Creating encrypted restic snapshot..."
if ! (cd "$STAGE_DIR" && restic backup --tag cfrms-demo --host cfrms-demo db uploads); then
  echo "ERROR: Restic backup failed." >&2
  exit 1
fi

echo "Step 5/5: Enforcing 14-day retention policy..."
if ! restic forget --tag cfrms-demo --group-by host,tags --keep-within 14d --prune; then
  echo "ERROR: Restic retention prune (14d) failed." >&2
  exit 1
fi

echo "OK: Encrypted backup and 14-day retention completed for $RESTIC_REPOSITORY."
