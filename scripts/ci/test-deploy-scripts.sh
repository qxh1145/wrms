#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
TMP_ROOT="$(mktemp -d)"
cleanup() {
  rm -rf "$TMP_ROOT"
}
trap cleanup EXIT

fail() {
  echo "FAIL: $*" >&2
  exit 1
}

assert_fails() {
  local desc="$1"
  shift
  if "$@"; then
    fail "$desc (expected non-zero exit)"
  fi
  echo "PASS: $desc"
}

assert_succeeds() {
  local desc="$1"
  shift
  if ! "$@"; then
    fail "$desc (expected zero exit)"
  fi
  echo "PASS: $desc"
}

# 1. Static checks on demo-accounts.md and secrets.example (no real secrets/emails/phones)
grep -qE '^BACKUP_KEY_HOLDERS_STATUS:[[:space:]]*PENDING' "$REPO_ROOT/deploy/demo-accounts.md" \
  || fail "demo-accounts.md must explicitly record BACKUP_KEY_HOLDERS_STATUS: PENDING"
! grep -qE '[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}' "$REPO_ROOT/deploy/demo-accounts.md" "$REPO_ROOT/deploy/secrets.example" \
  || fail "Found email-like string in deploy/demo-accounts.md or deploy/secrets.example"
grep -qE '^RESTIC_REPOSITORY=$' "$REPO_ROOT/deploy/secrets.example" \
  || fail "RESTIC_REPOSITORY must be blank in deploy/secrets.example"
grep -qE '^CFRMS_DOMAIN=$' "$REPO_ROOT/deploy/secrets.example" \
  || fail "CFRMS_DOMAIN must be blank in deploy/secrets.example"
grep -qE '^CFRMS_SOURCE_URL=https://github\.com/qxh1145/wrms$' "$REPO_ROOT/deploy/secrets.example" \
  || fail "CFRMS_SOURCE_URL must point to https://github.com/qxh1145/wrms in deploy/secrets.example"
! grep -qE '^CFRMS_ZALO_APP_ID=' "$REPO_ROOT/deploy/secrets.example" \
  || fail "Unused CFRMS_ZALO_APP_ID should not be in deploy/secrets.example"
(
  set -a
  # shellcheck disable=SC1090
  source "$REPO_ROOT/deploy/secrets.example"
  set +a
  [[ "$CFRMS_INITIAL_ADMIN_FULL_NAME" == "Quản trị viên hệ thống" ]] \
    || exit 1
) || fail "deploy/secrets.example must be sourceable by bash"
echo "PASS: deploy/demo-accounts.md and deploy/secrets.example hygiene checks"

# 2. Prepare an isolated git repo with local bare 'origin' remote + mock tools
REMOTE_DIR="$TMP_ROOT/origin.git"
WORK_DIR="$TMP_ROOT/work"
MOCK_BIN="$TMP_ROOT/mock-bin"
STATE_DIR="$TMP_ROOT/state"
mkdir -p "$REMOTE_DIR" "$WORK_DIR" "$MOCK_BIN" "$STATE_DIR"

git init --bare "$REMOTE_DIR" >/dev/null
git -C "$REMOTE_DIR" symbolic-ref HEAD refs/heads/main

git clone "$REMOTE_DIR" "$WORK_DIR" >/dev/null 2>&1
git -C "$WORK_DIR" config user.email "ci-test@example.invalid"
git -C "$WORK_DIR" config user.name "CI Test"

mkdir -p "$WORK_DIR/services/ai" "$WORK_DIR/deploy" "$WORK_DIR/apps/mobile"
cp "$REPO_ROOT/LICENSE" "$WORK_DIR/LICENSE"
cp "$REPO_ROOT/services/ai/pyproject.toml" "$WORK_DIR/services/ai/pyproject.toml"
cp "$REPO_ROOT/services/ai/Dockerfile" "$WORK_DIR/services/ai/Dockerfile"
cp "$REPO_ROOT/deploy/deploy.sh" "$WORK_DIR/deploy/deploy.sh"
cp "$REPO_ROOT/deploy/backup.sh" "$WORK_DIR/deploy/backup.sh"
cp "$REPO_ROOT/deploy/restore.sh" "$WORK_DIR/deploy/restore.sh"
cp "$REPO_ROOT/deploy/build-clients.sh" "$WORK_DIR/deploy/build-clients.sh"
cp "$REPO_ROOT/deploy/demo-accounts.md" "$WORK_DIR/deploy/demo-accounts.md"
touch "$WORK_DIR/deploy/compose.demo.yaml"
chmod +x "$WORK_DIR/deploy/"*.sh

git -C "$WORK_DIR" checkout -b main >/dev/null 2>&1
git -C "$WORK_DIR" add .
git -C "$WORK_DIR" commit -m "main base commit" >/dev/null
git -C "$WORK_DIR" push -u origin main >/dev/null 2>&1
MAIN_SHA="$(git -C "$WORK_DIR" rev-parse HEAD)"

git -C "$WORK_DIR" checkout -b develop >/dev/null 2>&1
echo "# develop commit" >> "$WORK_DIR/README.md"
git -C "$WORK_DIR" add README.md
git -C "$WORK_DIR" commit -m "develop commit" >/dev/null
git -C "$WORK_DIR" push -u origin develop >/dev/null 2>&1
DEVELOP_SHA="$(git -C "$WORK_DIR" rev-parse HEAD)"

git -C "$WORK_DIR" checkout -b unmerged-feature main >/dev/null 2>&1
echo "# unpublished change" >> "$WORK_DIR/README.md"
git -C "$WORK_DIR" add README.md
git -C "$WORK_DIR" commit -m "unpublished commit" >/dev/null
UNPUBLISHED_SHA="$(git -C "$WORK_DIR" rev-parse HEAD)"

git -C "$WORK_DIR" checkout main >/dev/null 2>&1

# Create mock docker, curl, restic, pnpm, flutter
cat > "$MOCK_BIN/docker" <<'EOF'
#!/usr/bin/env bash
set -euo pipefail
echo "docker $*" >> "$MOCK_LOG"
if [[ "${MOCK_FAIL_PG_DUMP:-0}" == "1" && "$*" == *"pg_dump"* ]]; then
  exit 1
fi
if [[ "${MOCK_FAIL_PURGE:-0}" == "1" && "$*" == *"run-purge-and-exit=true"* ]]; then
  exit 1
fi
# Like PostgreSQL: one psql -c string is one transaction, and DROP/CREATE DATABASE cannot run inside it.
for arg in "$@"; do
  if [[ "$arg" == *DATABASE*";"*[![:space:]]* ]]; then
    echo "ERROR:  DROP DATABASE cannot run inside a transaction block" >&2
    exit 1
  fi
done
if [[ "$*" == *"pg_dump"* ]]; then
  echo "PGDMP-MOCK-BINARY-PAYLOAD"
  exit 0
fi
if [[ "$*" == *"tar -C /uploads -cf - ."* ]]; then
  tmp_tar_dir="$(mktemp -d)"
  echo "mock-image-bytes" > "$tmp_tar_dir/sample.jpg"
  tar -C "$tmp_tar_dir" -cf - .
  rm -rf "$tmp_tar_dir"
  exit 0
fi
if [[ "$*" == *"tar -C /var/lib/cfrms/uploads -xf -"* ]]; then
  cat >/dev/null
  exit 0
fi
if [[ "$*" == *"printenv CFRMS_COMMIT"* ]]; then
  echo "${CFRMS_COMMIT:-}"
  exit 0
fi
if [[ "$*" == *"printenv CFRMS_SOURCE_URL"* ]]; then
  echo "${CFRMS_SOURCE_URL:-}"
  exit 0
fi
exit 0
EOF

cat > "$MOCK_BIN/curl" <<'EOF'
#!/usr/bin/env bash
set -euo pipefail
url="${!#}"
echo "curl $*" >> "$MOCK_LOG"
if [[ "$url" == *"/repos/"*"/commits/"* ]]; then
  echo '{"sha":"ok"}'
  exit 0
fi
if [[ "$url" == *"/repos/"* ]]; then
  if [[ "${MOCK_REPO_PRIVATE:-false}" == "true" ]]; then
    echo '{"private":true}'
  else
    echo '{"private":false}'
  fi
  exit 0
fi
if [[ "$url" == *"/api/v1/health"* ]]; then
  echo '{"status":"UP","db":"UP","ai":"UP","jobs":[]}'
  exit 0
fi
if [[ "$url" == *"/api/v1/auth/login"* ]]; then
  stdin_body="$(cat)"
  if [[ "$*" == *"--data-binary @-"* ]]; then
    echo "curl-stdin $stdin_body" >> "$MOCK_LOG"
  fi
  echo '{"role":"ADMIN"}'
  exit 0
fi
if [[ "$url" == *"/api/v1/config"* ]]; then
  printf '{"sourceUrl":"%s","commit":"%s"}\n' "${CFRMS_SOURCE_URL:-}" "${CFRMS_COMMIT:-}"
  exit 0
fi
if [[ "$url" == "https://${CFRMS_DOMAIN}/" ]]; then
  echo '<!doctype html><html><body><div id="root"></div></body></html>'
  exit 0
fi
exit 0
EOF

cat > "$MOCK_BIN/restic" <<'EOF'
#!/usr/bin/env bash
set -euo pipefail
echo "restic $*" >> "$MOCK_LOG"
subcmd="${1:-}"
if [[ "${MOCK_FAIL_RESTIC_BACKUP:-0}" == "1" && "$subcmd" == "backup" ]]; then
  exit 1
fi
if [[ "${MOCK_FAIL_RESTIC_FORGET:-0}" == "1" && "$subcmd" == "forget" ]]; then
  exit 1
fi
if [[ "$subcmd" == "snapshots" && "$*" == *"--json"* ]]; then
  echo '[{"id":"snap-abc123"}]'
  exit 0
fi
if [[ "$subcmd" == "restore" ]]; then
  target=""
  shift
  while [[ $# -gt 0 ]]; do
    if [[ "$1" == "--target" ]]; then
      target="$2"
      shift 2
    else
      shift
    fi
  done
  mkdir -p "$target/db" "$target/uploads"
  echo "PGDMP-RESTORED" > "$target/db/cfrms.dump"
  echo "restored-image" > "$target/uploads/img1.jpg"
fi
exit 0
EOF

cat > "$MOCK_BIN/pnpm" <<'EOF'
#!/usr/bin/env bash
set -euo pipefail
echo "pnpm $* VITE_API_BASE=${VITE_API_BASE:-} VITE_BUILD_COMMIT=${VITE_BUILD_COMMIT:-} VITE_REQUIRE_BUILD_COMMIT=${VITE_REQUIRE_BUILD_COMMIT:-}" >> "$MOCK_LOG"
exit 0
EOF

cat > "$MOCK_BIN/flutter" <<'EOF'
#!/usr/bin/env bash
set -euo pipefail
echo "flutter $*" >> "$MOCK_LOG"
exit 0
EOF

chmod +x "$MOCK_BIN/docker" "$MOCK_BIN/curl" "$MOCK_BIN/restic" "$MOCK_BIN/pnpm" "$MOCK_BIN/flutter"

export PATH="$MOCK_BIN:$PATH"
export MOCK_LOG="$STATE_DIR/mock.log"
export DEPLOY_ENV_FILE="$STATE_DIR/nonexistent.env"
export DEPLOY_HEALTH_ATTEMPTS=2
export DEPLOY_HEALTH_INTERVAL=0

base_deploy_env() {
  export CFRMS_DOMAIN="demo.example.vn"
  export CFRMS_SOURCE_URL="https://github.com/qxh1145/wrms"
  export CFRMS_SIGNING_SECRET="test-signing-secret"
  export CFRMS_DB_NAME="cfrms"
  export CFRMS_DB_USER="cfrms"
  export CFRMS_DB_PASSWORD="test-db-password"
  export CFRMS_INITIAL_ADMIN_USERNAME="admin"
  export CFRMS_INITIAL_ADMIN_PASSWORD="test-admin-password"
  export CFRMS_ZALO_APP_SECRET="test-zalo-app-secret"
  export CFRMS_VERIFY_USERNAME="admin"
  export CFRMS_VERIFY_PASSWORD="test-admin-password"
}

# 3. Test deploy.sh rejects partial verify credentials
: > "$MOCK_LOG"
base_deploy_env
(
  unset CFRMS_VERIFY_PASSWORD
  assert_fails "deploy.sh rejects CFRMS_VERIFY_USERNAME without CFRMS_VERIFY_PASSWORD" \
    bash "$WORK_DIR/deploy/deploy.sh" "$MAIN_SHA"
)

# 4. Test deploy.sh fails on unpublished commit without touching environment
: > "$MOCK_LOG"
base_deploy_env
assert_fails "deploy.sh rejects commit not on origin/main" \
  bash "$WORK_DIR/deploy/deploy.sh" "$UNPUBLISHED_SHA"
! grep -q "docker " "$MOCK_LOG" || fail "docker should not run for unpublished commit"

# 5. Test deploy.sh fails when ultralytics is used and repo is private
: > "$MOCK_LOG"
base_deploy_env
MOCK_REPO_PRIVATE=true assert_fails "deploy.sh rejects private repo when ultralytics is installed" \
  bash "$WORK_DIR/deploy/deploy.sh" "$MAIN_SHA"
! grep -q "docker " "$MOCK_LOG" || fail "docker should not run for private repo with ultralytics"

# 6. Test deploy.sh succeeds on valid origin/main commit + public repo + checks web SPA
: > "$MOCK_LOG"
base_deploy_env
MOCK_REPO_PRIVATE=false assert_succeeds "deploy.sh deploys valid origin/main commit with public repo" \
  bash "$WORK_DIR/deploy/deploy.sh" "$MAIN_SHA"
grep -q "docker compose -f $WORK_DIR/deploy/compose.demo.yaml up -d --build" "$MOCK_LOG" \
  || fail "deploy.sh did not run docker compose up"
grep -q "https://demo.example.vn/" "$MOCK_LOG" \
  || fail "deploy.sh did not check https://demo.example.vn/ web SPA"
! grep -qE '^curl .*test-admin-password' "$MOCK_LOG" \
  || fail "deploy.sh must not pass verify password on curl command line"
grep -qE '^curl-stdin .*"password":"test-admin-password"' "$MOCK_LOG" \
  || fail "deploy.sh must pass login JSON payload via curl stdin (--data-binary @-)"

# 6b. Test deploy.sh supports CFRMS_DEPLOY_BRANCH=develop and rejects invalid branch names
: > "$MOCK_LOG"
base_deploy_env
CFRMS_DEPLOY_BRANCH="-bad" assert_fails "deploy.sh rejects invalid CFRMS_DEPLOY_BRANCH" \
  bash "$WORK_DIR/deploy/deploy.sh" "$DEVELOP_SHA"
assert_fails "deploy.sh rejects develop-only commit when CFRMS_DEPLOY_BRANCH defaults to main" \
  bash "$WORK_DIR/deploy/deploy.sh" "$DEVELOP_SHA"
MOCK_REPO_PRIVATE=false CFRMS_DEPLOY_BRANCH="develop" assert_succeeds "deploy.sh deploys valid origin/develop commit when CFRMS_DEPLOY_BRANCH=develop" \
  bash "$WORK_DIR/deploy/deploy.sh" "$DEVELOP_SHA"
git -C "$WORK_DIR" checkout --quiet "$MAIN_SHA"

# 6c. Test deploy.sh AGPL check. The 1 MB of padding is more than a pipe can hold, so git show is always still
# writing when grep finds its match near the top: "| grep -q" under pipefail fails every time, not at random.
git -C "$WORK_DIR" checkout --quiet -b license-cases
printf '%1048576s\n' "" >> "$WORK_DIR/LICENSE"
git -C "$WORK_DIR" commit --quiet -am "big AGPL license"
BIG_AGPL_SHA="$(git -C "$WORK_DIR" rev-parse HEAD)"
echo "GNU GENERAL PUBLIC LICENSE" > "$WORK_DIR/LICENSE"
printf '%1048576s\n' "" >> "$WORK_DIR/services/ai/pyproject.toml"
printf '%1048576s\n' "" >> "$WORK_DIR/services/ai/Dockerfile"
git -C "$WORK_DIR" commit --quiet -am "license is not AGPL, big files name ultralytics"
NOT_AGPL_SHA="$(git -C "$WORK_DIR" rev-parse HEAD)"
git -C "$WORK_DIR" push --quiet origin license-cases

: > "$MOCK_LOG"
base_deploy_env
CFRMS_DEPLOY_BRANCH="license-cases" assert_succeeds "deploy.sh accepts AGPL LICENSE while git show is still writing it" \
  bash "$WORK_DIR/deploy/deploy.sh" "$BIG_AGPL_SHA"
grep -q "/repos/qxh1145/wrms/commits/$BIG_AGPL_SHA" "$MOCK_LOG" || fail "deploy.sh skipped the AGPL and public repository check"

: > "$MOCK_LOG"
if output="$(CFRMS_DEPLOY_BRANCH="license-cases" bash "$WORK_DIR/deploy/deploy.sh" "$NOT_AGPL_SHA" 2>&1)"; then
  fail "deploy.sh deployed a commit whose LICENSE is not AGPL-3.0"
fi
[[ "$output" == *"is not AGPL-3.0"* ]] || fail "deploy.sh rejected the non-AGPL commit for another reason: $output"
! grep -q "docker " "$MOCK_LOG" || fail "docker should not run when LICENSE is not AGPL-3.0"
echo "PASS: deploy.sh rejects published commit whose LICENSE is not AGPL-3.0"
git -C "$WORK_DIR" checkout --quiet "$MAIN_SHA"

# 7. Test backup.sh stops when demo-accounts.md has BACKUP_KEY_HOLDERS_STATUS: PENDING or missing DESIGNATED
: > "$MOCK_LOG"
export RESTIC_REPOSITORY="s3:https://backup.example.invalid/wrms-demo"
export RESTIC_PASSWORD="test-restic-password"
export CFRMS_BACKUP_KEY_HOLDER_1="O'Brien"
export CFRMS_BACKUP_KEY_HOLDER_2="D'Artagnan"
export CFRMS_ACCOUNTS_FILE="$REPO_ROOT/deploy/demo-accounts.md"
assert_fails "backup.sh stops before snapshot/prune when key holders are PENDING" \
  bash "$WORK_DIR/deploy/backup.sh"
! grep -q "restic " "$MOCK_LOG" || fail "restic must not be invoked while key holders are PENDING"

MISSING_MARKER_ACCOUNTS="$STATE_DIR/missing-marker.md"
cat > "$MISSING_MARKER_ACCOUNTS" <<'EOF'
No status line here
EOF
export CFRMS_ACCOUNTS_FILE="$MISSING_MARKER_ACCOUNTS"
assert_fails "backup.sh stops when BACKUP_KEY_HOLDERS_STATUS: DESIGNATED is missing" \
  bash "$WORK_DIR/deploy/backup.sh"

# 8. Test backup.sh fails when RESTIC_REPOSITORY is missing
DESIGNATED_ACCOUNTS="$STATE_DIR/designated-accounts.md"
cat > "$DESIGNATED_ACCOUNTS" <<'EOF'
BACKUP_KEY_HOLDERS_STATUS: DESIGNATED
EOF
export CFRMS_ACCOUNTS_FILE="$DESIGNATED_ACCOUNTS"
(
  unset RESTIC_REPOSITORY
  assert_fails "backup.sh fails without RESTIC_REPOSITORY" \
    bash "$WORK_DIR/deploy/backup.sh"
)

# 9. Test backup.sh aborts without pruning if pg_dump or restic backup fails
: > "$MOCK_LOG"
MOCK_FAIL_PG_DUMP=1 assert_fails "backup.sh fails on pg_dump error without calling restic forget" \
  bash "$WORK_DIR/deploy/backup.sh"
! grep -q "restic forget" "$MOCK_LOG" || fail "restic forget must not run when pg_dump fails"

: > "$MOCK_LOG"
MOCK_FAIL_RESTIC_BACKUP=1 assert_fails "backup.sh fails on restic backup error without calling restic forget" \
  bash "$WORK_DIR/deploy/backup.sh"
! grep -q "restic forget" "$MOCK_LOG" || fail "restic forget must not run when restic backup fails"

# 10. Test backup.sh full success path (with apostrophe key holders and unset CFRMS_COMMIT)
: > "$MOCK_LOG"
(
  unset CFRMS_COMMIT
  assert_succeeds "backup.sh runs pg_dump, volume tar, restic backup, and 14d prune" \
    bash "$WORK_DIR/deploy/backup.sh"
)
grep -q "docker run --rm -v cfrms_demo_uploads:/uploads:ro alpine:3.21 tar -C /uploads -cf - ." "$MOCK_LOG" \
  || fail "backup.sh did not snapshot cfrms_demo_uploads volume directly"
grep -q "restic backup --tag cfrms-demo --host cfrms-demo db uploads" "$MOCK_LOG" \
  || fail "backup.sh missing restic backup call"
grep -q "restic forget --tag cfrms-demo --group-by host,tags --keep-within 14d --prune" "$MOCK_LOG" \
  || fail "backup.sh missing 14d restic forget --prune call"

# 11. Test restore.sh stops if purge fails and never opens API/Caddy
: > "$MOCK_LOG"
export CFRMS_COMMIT="$MAIN_SHA"
MOCK_FAIL_PURGE=1 assert_fails "restore.sh stops before starting api/caddy when purge fails" \
  bash "$WORK_DIR/deploy/restore.sh" latest
grep -q "run-purge-and-exit=true" "$MOCK_LOG" || fail "restore.sh stopped before it reached the purge step"
! grep -q "up -d ai api caddy" "$MOCK_LOG" || fail "api/caddy must not start when purge fails"

# 12. Test restore.sh full sequence with unset CFRMS_COMMIT (resolved via git rev-parse HEAD)
: > "$MOCK_LOG"
(
  unset CFRMS_COMMIT
  assert_succeeds "restore.sh resolves CFRMS_COMMIT from HEAD, restores DB + uploads, and runs purge before opening API" \
    bash "$WORK_DIR/deploy/restore.sh" latest
)

grep -q "restic snapshots --tag cfrms-demo --host cfrms-demo --latest 1 --json" "$MOCK_LOG" \
  || fail "restore.sh missing --tag/--host --latest 1 restic snapshots check"
grep -q "restic restore latest --tag cfrms-demo --host cfrms-demo --target" "$MOCK_LOG" \
  || fail "restore.sh missing --tag/--host on restic restore"
grep -q "exec -T postgres pg_isready -h 127.0.0.1 " "$MOCK_LOG" \
  || fail "restore.sh must check PostgreSQL over TCP: on a new volume a temporary server answers on the socket first"
grep -q "find /var/lib/cfrms/uploads -mindepth 1 -delete" "$MOCK_LOG" \
  || fail "restore.sh should use find -mindepth 1 -delete instead of rm -rf || true"

purge_line="$(grep -n "run-purge-and-exit=true" "$MOCK_LOG" | head -n1 | cut -d: -f1)"
open_line="$(grep -n "up -d ai api caddy" "$MOCK_LOG" | head -n1 | cut -d: -f1)"
[[ -n "$purge_line" && -n "$open_line" && "$purge_line" -lt "$open_line" ]] \
  || fail "restore.sh must run purge (line $purge_line) before starting api/caddy (line $open_line)"

# 13. Test build-clients.sh fail-fast checks and same-SHA build arguments
: > "$MOCK_LOG"
(
  unset CFRMS_DOMAIN
  assert_fails "build-clients.sh fails when CFRMS_DOMAIN is unset" \
    bash "$WORK_DIR/deploy/build-clients.sh" "$MAIN_SHA"
)

echo "dirty" > "$WORK_DIR/dirty-untracked.txt"
assert_fails "build-clients.sh rejects dirty working tree" \
  bash "$WORK_DIR/deploy/build-clients.sh" "$MAIN_SHA"
rm -f "$WORK_DIR/dirty-untracked.txt"

assert_fails "build-clients.sh rejects unpublished commit" \
  bash "$WORK_DIR/deploy/build-clients.sh" "$UNPUBLISHED_SHA"

assert_fails "build-clients.sh rejects develop-only commit when CFRMS_DEPLOY_BRANCH defaults to main" \
  bash "$WORK_DIR/deploy/build-clients.sh" "$DEVELOP_SHA"

: > "$MOCK_LOG"
assert_succeeds "build-clients.sh builds Mini App and APK with exact deployed SHA and HTTPS domain" \
  bash "$WORK_DIR/deploy/build-clients.sh" "$MAIN_SHA"
grep -q "VITE_API_BASE=https://demo.example.vn VITE_BUILD_COMMIT=${MAIN_SHA} VITE_REQUIRE_BUILD_COMMIT=1" "$MOCK_LOG" \
  || fail "build-clients.sh did not pass expected VITE_* env vars to pnpm"
grep -q "flutter build apk --release --dart-define=API_BASE_URL=https://demo.example.vn --dart-define=BUILD_COMMIT=${MAIN_SHA}" "$MOCK_LOG" \
  || fail "build-clients.sh did not pass expected --dart-define flags to flutter"

: > "$MOCK_LOG"
git -C "$WORK_DIR" checkout --quiet "$DEVELOP_SHA"
CFRMS_DEPLOY_BRANCH="develop" assert_succeeds "build-clients.sh builds commit on origin/develop when CFRMS_DEPLOY_BRANCH=develop" \
  bash "$WORK_DIR/deploy/build-clients.sh" "$DEVELOP_SHA"
git -C "$WORK_DIR" checkout --quiet "$MAIN_SHA"

echo "ALL DEPLOY/BACKUP/RESTORE/CLIENT SCRIPT CHECKS PASSED."
