# Regenerates contracts/openapi.json from apps/api (Story 0.6).
# Requires JDK 25 (repo Temurin) and Docker for Testcontainers.
$ErrorActionPreference = "Stop"
$root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
Set-Location (Join-Path $root "apps\api")
.\mvnw.cmd "-Dcfrms.openapi.write=true" "-Dtest=OpenApiContractIT#openApiContractMatchesCommittedFile" test
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "Wrote contracts/openapi.json"
