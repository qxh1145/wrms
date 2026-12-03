# contracts

Handed-off contracts for CFRMS (WRMS).

| Path | Role |
| --- | --- |
| `openapi.json` | HTTP API contract generated from `apps/api` (Story 0.6 / AD-1). **Committed; do not edit by hand.** |
| `ai-fixtures/` | JSON fixtures for the backend ↔ AI Module contract (later stories). |

## OpenAPI (`openapi.json`)

- **Source of truth:** Java DTOs, enums, and controllers in `apps/api`, exposed through springdoc **3.2.0**.
- **Pinned document version:** OpenAPI **3.0.3** (`springdoc.api-docs.version: openapi_3_0`). springdoc 3.2 defaults to OpenAPI 3.1, where manually built `Schema.type(...)` properties serialize as empty objects; 3.0.3 keeps stable `type` / `nullable` for Orval and dart-dio.
- **Jackson:** Boot 4.1 writes JSON with Jackson 3. Property names in the committed contract match runtime JSON (verified by `OpenApiFieldNameIT`). Keep that IT even when tooling versions already align.
- **Invariants:** named enum schemas; non-nullable fields in `required`; absent nullable values are JSON `null`; object keys sorted for deterministic regenerate; every operation includes shared `ApiError` error responses; `/api/v1/__test/**` is excluded from the handed-off group `cfrms-v1`.

### Regenerate (Windows PowerShell)

Requires JDK 25 (Temurin as in repo) and Docker Desktop (Testcontainers).

```powershell
cd apps\api
.\mvnw.cmd "-Dcfrms.openapi.write=true" "-Dtest=OpenApiContractIT#openApiContractMatchesCommittedFile" test
```

Or from repo root:

```powershell
.\scripts\contracts\generate-openapi.ps1
```

### Check drift (no write)

```powershell
cd apps\api
.\mvnw.cmd "-Dtest=OpenApiContractIT,OpenApiFieldNameIT" test
```

CI already runs these as part of `./mvnw clean verify` in `.github/workflows/backend-ci.yml`.

## Clients

Both generators read **this** `contracts/openapi.json` only:

| Client | Tool (pinned) | Output |
| --- | --- | --- |
| TypeScript (`packages/api-client`) | orval **8.47.0**, pnpm **12.18.0** | `packages/api-client/src/generated` |
| Dart (Flutter mobile) | OpenAPI Generator **7.28.0** via `@openapitools/openapi-generator-cli` **2.25.2**, generator `dart-dio` | `apps/mobile/lib/api/generated` |

```powershell
# from repo root (after pnpm install)
pnpm generate:clients
pnpm check:clients
```

See `packages/api-client/README.md` for the HTTP adapter registration example.

**S7 chưa kết luận; vị trí và cách Mini App lấy client áp dụng ở 0.13.** Root `pnpm-workspace.yaml` currently includes `packages/*` only; Mini App wiring is deferred to Story 0.13. Flutter compile of the Dart client is Story 0.14.
