#!/usr/bin/env bash
# Regenerates contracts/openapi.json from apps/api (Story 0.6).
# Requires JDK 25 (repo Temurin) and Docker for Testcontainers.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT/apps/api"
./mvnw -Dcfrms.openapi.write=true -Dtest=OpenApiContractIT#openApiContractMatchesCommittedFile test
echo "Wrote contracts/openapi.json"
