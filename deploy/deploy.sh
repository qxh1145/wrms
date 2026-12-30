#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
COMPOSE_FILE="${CFRMS_COMPOSE_FILE:-$REPO_ROOT/deploy/compose.demo.yaml}"
ENV_FILE="${DEPLOY_ENV_FILE:-$REPO_ROOT/deploy/.env.demo}"
HEALTH_ATTEMPTS="${DEPLOY_HEALTH_ATTEMPTS:-30}"
HEALTH_INTERVAL="${DEPLOY_HEALTH_INTERVAL:-2}"

usage() {
  cat >&2 <<'EOF'
Usage: deploy/deploy.sh [commit_sha]

Deploys a commit that is already published on origin/<branch> (default: main,
override via CFRMS_DEPLOY_BRANCH) to the demo Docker Compose stack.
If services/ai installs ultralytics, verifies that CFRMS_SOURCE_URL is public and AGPL-3.0 LICENSE exists.
EOF
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
  usage
  exit 0
fi

if [[ -f "$ENV_FILE" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a
fi

DEPLOY_BRANCH="${CFRMS_DEPLOY_BRANCH:-main}"
TARGET_REF="${1:-origin/${DEPLOY_BRANCH}}"

require_non_empty() {
  local name="$1"
  if [[ -z "${!name:-}" ]]; then
    echo "ERROR: Missing required configuration '$name'." >&2
    exit 1
  fi
}

require_non_empty "CFRMS_DOMAIN"
require_non_empty "CFRMS_SOURCE_URL"
require_non_empty "CFRMS_SIGNING_SECRET"
require_non_empty "CFRMS_DB_NAME"
require_non_empty "CFRMS_DB_USER"
require_non_empty "CFRMS_DB_PASSWORD"
require_non_empty "CFRMS_INITIAL_ADMIN_USERNAME"
require_non_empty "CFRMS_INITIAL_ADMIN_PASSWORD"
require_non_empty "CFRMS_ZALO_APP_SECRET"

if [[ -n "${CFRMS_VERIFY_USERNAME:-}" && -z "${CFRMS_VERIFY_PASSWORD:-}" ]] \
  || [[ -z "${CFRMS_VERIFY_USERNAME:-}" && -n "${CFRMS_VERIFY_PASSWORD:-}" ]]; then
  echo "ERROR: Set both CFRMS_VERIFY_USERNAME and CFRMS_VERIFY_PASSWORD, or leave both unset." >&2
  exit 1
fi

json_escape() {
  local s="$1"
  s="${s//\\/\\\\}"
  s="${s//\"/\\\"}"
  s="${s//$'\t'/\\t}"
  s="${s//$'\r'/\\r}"
  s="${s//$'\n'/\\n}"
  printf '%s' "$s"
}

if [[ "$CFRMS_DOMAIN" == *"://"* || "$CFRMS_DOMAIN" == *"/"* || "$CFRMS_DOMAIN" =~ [[:space:]] ]]; then
  echo "ERROR: CFRMS_DOMAIN must be a bare hostname without scheme or path (got '$CFRMS_DOMAIN')." >&2
  exit 1
fi

if [[ ! "$CFRMS_SOURCE_URL" =~ ^https?:// ]]; then
  echo "ERROR: CFRMS_SOURCE_URL must start with https:// or http:// (got '$CFRMS_SOURCE_URL')." >&2
  exit 1
fi

if [[ "$DEPLOY_BRANCH" == -* || ! "$DEPLOY_BRANCH" =~ ^[A-Za-z0-9._/-]+$ ]] \
  || ! git check-ref-format --branch "$DEPLOY_BRANCH" >/dev/null 2>&1; then
  echo "ERROR: Invalid CFRMS_DEPLOY_BRANCH '$DEPLOY_BRANCH'." >&2
  exit 1
fi

cd "$REPO_ROOT"

if ! git fetch --prune origin "$DEPLOY_BRANCH"; then
  echo "ERROR: Failed to fetch origin/${DEPLOY_BRANCH}." >&2
  exit 1
fi

if ! git rev-parse --verify "refs/remotes/origin/${DEPLOY_BRANCH}^{commit}" >/dev/null 2>&1; then
  echo "ERROR: origin/${DEPLOY_BRANCH} ref not found." >&2
  exit 1
fi

if ! RESOLVED_SHA="$(git rev-parse --verify "${TARGET_REF}^{commit}" 2>/dev/null)"; then
  echo "ERROR: Invalid commit '$TARGET_REF'." >&2
  exit 1
fi

if ! git merge-base --is-ancestor "$RESOLVED_SHA" "refs/remotes/origin/${DEPLOY_BRANCH}"; then
  echo "ERROR: Commit '$RESOLVED_SHA' is not on origin/${DEPLOY_BRANCH}. Refusing to deploy unpublished commit." >&2
  exit 1
fi

# Never read git show with grep -q: grep stops at the first match, git can then die of SIGPIPE while still writing,
# and pipefail turns the match into "not found".
uses_ultralytics() {
  local sha="$1"
  local file
  for file in services/ai/pyproject.toml services/ai/Dockerfile; do
    if git cat-file -e "${sha}:${file}" 2>/dev/null; then
      if git show "${sha}:${file}" | grep -i 'ultralytics' >/dev/null; then
        return 0
      fi
    fi
  done
  return 1
}

verify_public_github_repo() {
  local owner="$1"
  local repo="$2"
  local sha="$3"
  local api_base="${CFRMS_GITHUB_API_BASE:-https://api.github.com}"
  local repo_json

  if ! repo_json="$(curl -fsS -H "Accept: application/vnd.github+json" "${api_base}/repos/${owner}/${repo}")"; then
    echo "ERROR: Public repository check failed: cannot query ${api_base}/repos/${owner}/${repo} anonymously." >&2
    return 1
  fi

  if echo "$repo_json" | grep -Eq '"private"[[:space:]]*:[[:space:]]*true'; then
    echo "ERROR: Repository '${owner}/${repo}' is private; AD-23 rule 2 requires a public repository when ultralytics is installed." >&2
    return 1
  fi

  if ! echo "$repo_json" | grep -Eq '"private"[[:space:]]*:[[:space:]]*false'; then
    echo "ERROR: Could not confirm repository '${owner}/${repo}' is public from GitHub API response." >&2
    return 1
  fi

  if ! curl -fsS -H "Accept: application/vnd.github+json" "${api_base}/repos/${owner}/${repo}/commits/${sha}" >/dev/null; then
    echo "ERROR: Commit '${sha}' is not publicly accessible at ${api_base}/repos/${owner}/${repo}/commits/${sha}." >&2
    return 1
  fi
}

verify_public_repo() {
  local source_url="$1"
  local sha="$2"

  if ! git cat-file -e "${sha}:LICENSE" 2>/dev/null; then
    echo "ERROR: Commit '$sha' is missing root LICENSE file (AGPL-3.0 required for ultralytics)." >&2
    exit 1
  fi

  # No grep -q, same reason as in uses_ultralytics.
  if ! git show "${sha}:LICENSE" | grep -F "GNU AFFERO GENERAL PUBLIC LICENSE" >/dev/null; then
    echo "ERROR: Root LICENSE at commit '$sha' is not AGPL-3.0." >&2
    exit 1
  fi

  local cleaned_url="${source_url%/}"
  cleaned_url="${cleaned_url%.git}"
  if [[ "$cleaned_url" =~ ^https?://github\.com/([^/]+)/([^/]+)$ ]]; then
    verify_public_github_repo "${BASH_REMATCH[1]}" "${BASH_REMATCH[2]}" "$sha"
    return 0
  fi

  if ! GIT_TERMINAL_PROMPT=0 GIT_ASKPASS=/bin/false git -c credential.helper= ls-remote --exit-code "$source_url" HEAD >/dev/null 2>&1; then
    echo "ERROR: Source repository '$source_url' is not anonymously reachable (public repo required when ultralytics is installed)." >&2
    exit 1
  fi
  if ! GIT_TERMINAL_PROMPT=0 GIT_ASKPASS=/bin/false git -c credential.helper= fetch --dry-run "$source_url" "$sha" >/dev/null 2>&1; then
    echo "ERROR: Commit '$sha' is not publicly fetchable from '$source_url'." >&2
    exit 1
  fi
}

if uses_ultralytics "$RESOLVED_SHA"; then
  echo "Checking public repository & AGPL-3.0 requirement for ultralytics at $RESOLVED_SHA..."
  verify_public_repo "$CFRMS_SOURCE_URL" "$RESOLVED_SHA"
fi

if [[ -n "$(git status --porcelain --untracked-files=no)" ]]; then
  echo "ERROR: Tracked working tree changes detected in '$REPO_ROOT'. Clean or stash before deploying." >&2
  exit 1
fi

git checkout --detach "$RESOLVED_SHA"

export CFRMS_COMMIT="$RESOLVED_SHA"

compose_cmd=(docker compose -f "$COMPOSE_FILE")
if [[ -f "$ENV_FILE" ]]; then
  compose_cmd+=(--env-file "$ENV_FILE")
fi

echo "Starting demo stack at commit $RESOLVED_SHA for domain $CFRMS_DOMAIN..."
"${compose_cmd[@]}" up -d --build

health_url="https://${CFRMS_DOMAIN}/api/v1/health"
health_ok=0
for ((attempt = 1; attempt <= HEALTH_ATTEMPTS; attempt++)); do
  if body="$(curl -fsS --max-time 5 "$health_url" 2>/dev/null)" && echo "$body" | grep -Eq '"status"[[:space:]]*:[[:space:]]*"UP"' && echo "$body" | grep -Eq '"db"[[:space:]]*:[[:space:]]*"UP"'; then
    health_ok=1
    break
  fi
  sleep "$HEALTH_INTERVAL"
done

if [[ "$health_ok" -ne 1 ]]; then
  echo "ERROR: Demo healthcheck failed at $health_url after $HEALTH_ATTEMPTS attempts." >&2
  exit 1
fi

web_url="https://${CFRMS_DOMAIN}/"
if ! web_body="$(curl -fsS --max-time 5 "$web_url" 2>/dev/null)" || ! echo "$web_body" | grep -qi '<html'; then
  echo "ERROR: Demo web SPA check failed at $web_url." >&2
  exit 1
fi

running_commit="$("${compose_cmd[@]}" exec -T api printenv CFRMS_COMMIT | tr -d '\r\n')"
running_source_url="$("${compose_cmd[@]}" exec -T api printenv CFRMS_SOURCE_URL | tr -d '\r\n')"

if [[ "$running_commit" != "$RESOLVED_SHA" ]]; then
  echo "ERROR: Running api container CFRMS_COMMIT='$running_commit' does not match deployed SHA '$RESOLVED_SHA'." >&2
  exit 1
fi

if [[ "$running_source_url" != "$CFRMS_SOURCE_URL" ]]; then
  echo "ERROR: Running api container CFRMS_SOURCE_URL='$running_source_url' does not match '$CFRMS_SOURCE_URL'." >&2
  exit 1
fi

if [[ -n "${CFRMS_VERIFY_USERNAME:-}" && -n "${CFRMS_VERIFY_PASSWORD:-}" ]]; then
  cookie_jar="$(mktemp)"
  trap 'rm -f "$cookie_jar"' EXIT

  escaped_user="$(json_escape "$CFRMS_VERIFY_USERNAME")"
  escaped_pass="$(json_escape "$CFRMS_VERIFY_PASSWORD")"
  login_payload="{\"username\":\"${escaped_user}\",\"password\":\"${escaped_pass}\"}"
  if ! printf '%s' "$login_payload" | curl -fsS --max-time 10 -c "$cookie_jar" -H "Content-Type: application/json" -H "X-Client: web" --data-binary @- "https://${CFRMS_DOMAIN}/api/v1/auth/login" >/dev/null; then
    echo "ERROR: Verification login to https://${CFRMS_DOMAIN}/api/v1/auth/login failed." >&2
    exit 1
  fi

  if ! config_json="$(curl -fsS --max-time 10 -b "$cookie_jar" -H "X-Client: web" "https://${CFRMS_DOMAIN}/api/v1/config")"; then
    echo "ERROR: Failed to fetch GET https://${CFRMS_DOMAIN}/api/v1/config." >&2
    exit 1
  fi

  compact_config_json="$(printf '%s' "$config_json" | tr -d ' \t\r\n')"
  expected_source_pair="\"sourceUrl\":\"$(json_escape "$CFRMS_SOURCE_URL")\""
  expected_commit_pair="\"commit\":\"$(json_escape "$RESOLVED_SHA")\""

  if ! printf '%s' "$compact_config_json" | grep -Fq -- "$expected_source_pair"; then
    echo "ERROR: /config sourceUrl mismatch in response." >&2
    exit 1
  fi

  if ! printf '%s' "$compact_config_json" | grep -Fq -- "$expected_commit_pair"; then
    echo "ERROR: /config commit mismatch in response." >&2
    exit 1
  fi
fi

echo "OK: Deployed commit $RESOLVED_SHA to https://${CFRMS_DOMAIN} (sourceUrl=$CFRMS_SOURCE_URL)."
echo "Next: build Mini App and Android APK from the exact same SHA using:"
echo "  deploy/build-clients.sh $RESOLVED_SHA"
