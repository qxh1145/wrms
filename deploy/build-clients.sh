#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
ENV_FILE="${DEPLOY_ENV_FILE:-$REPO_ROOT/deploy/.env.demo}"

if [[ -f "$ENV_FILE" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a
fi

DEPLOY_BRANCH="${CFRMS_DEPLOY_BRANCH:-main}"
TARGET_REF="${1:-HEAD}"

if [[ -z "${CFRMS_DOMAIN:-}" ]]; then
  echo "ERROR: CFRMS_DOMAIN is required to build demo clients pointing to HTTPS backend." >&2
  exit 1
fi

if [[ "$CFRMS_DOMAIN" == *"://"* || "$CFRMS_DOMAIN" == *"/"* || "$CFRMS_DOMAIN" =~ [[:space:]] ]]; then
  echo "ERROR: CFRMS_DOMAIN must be a bare hostname (got '$CFRMS_DOMAIN')." >&2
  exit 1
fi

cd "$REPO_ROOT"

if [[ -n "$(git status --porcelain -- ':(exclude)deploy/.env*')" ]]; then
  echo "ERROR: Dirty working tree detected in '$REPO_ROOT'. Clean or commit/stash changes before building release clients." >&2
  exit 1
fi

if [[ "$DEPLOY_BRANCH" == -* || ! "$DEPLOY_BRANCH" =~ ^[A-Za-z0-9._/-]+$ ]] \
  || ! git check-ref-format --branch "$DEPLOY_BRANCH" >/dev/null 2>&1; then
  echo "ERROR: Invalid CFRMS_DEPLOY_BRANCH '$DEPLOY_BRANCH'." >&2
  exit 1
fi

git fetch --prune origin "$DEPLOY_BRANCH"
RESOLVED_SHA="$(git rev-parse --verify "${TARGET_REF}^{commit}")"
if ! git merge-base --is-ancestor "$RESOLVED_SHA" "refs/remotes/origin/${DEPLOY_BRANCH}"; then
  echo "ERROR: Commit '$RESOLVED_SHA' is not on origin/${DEPLOY_BRANCH}. Refusing to build demo clients." >&2
  exit 1
fi

HEAD_SHA="$(git rev-parse HEAD)"
if [[ "$HEAD_SHA" != "$RESOLVED_SHA" ]]; then
  echo "ERROR: Checked-out HEAD ($HEAD_SHA) does not match target SHA ($RESOLVED_SHA). Checkout $RESOLVED_SHA first." >&2
  exit 1
fi

API_BASE="https://${CFRMS_DOMAIN}"

echo "Building Zalo Mini App for $API_BASE at commit $RESOLVED_SHA..."
VITE_API_BASE="$API_BASE" \
VITE_BUILD_COMMIT="$RESOLVED_SHA" \
VITE_REQUIRE_BUILD_COMMIT=1 \
  pnpm --filter @cfrms/mini-app build

pnpm --filter @cfrms/mini-app size
echo "Mini App bundle ready at apps/mini-app/www (manual deploy: zmp deploy from apps/mini-app)."

if command -v flutter >/dev/null 2>&1; then
  echo "Building Android APK for $API_BASE at commit $RESOLVED_SHA..."
  (
    cd "$REPO_ROOT/apps/mobile"
    flutter build apk --release \
      --dart-define="API_BASE_URL=$API_BASE" \
      --dart-define="BUILD_COMMIT=$RESOLVED_SHA"
  )
  echo "APK ready at apps/mobile/build/app/outputs/flutter-apk/app-release.apk"
else
  echo "Flutter CLI not found on PATH; run on build host / Mobile CI with:"
  echo "  flutter build apk --release --dart-define=\"API_BASE_URL=$API_BASE\" --dart-define=\"BUILD_COMMIT=$RESOLVED_SHA\""
fi
