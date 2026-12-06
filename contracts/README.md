# contracts

Handed-off contracts for CFRMS (WRMS).

| Path | Role |
| --- | --- |
| `openapi.json` | HTTP API contract generated from `apps/api` (Story 0.6 / AD-1). **Committed; do not edit by hand.** |
| `ai-fixtures/` | JSON fixtures for the backend ↔ AI Module contract. |

Các fixture AI hiện dùng chung cho test Pydantic của `services/ai` và test Jackson strict của `apps/api/integrations/ai`. Khi thay schema, sửa fixture và cả hai lớp phía backend/module trong cùng pull request.

## OpenAPI (`openapi.json`)

- **Source of truth:** Java DTOs, enums, and controllers in `apps/api`, exposed through springdoc **3.2.0**.
- **Pinned document version:** OpenAPI **3.0.3** (`springdoc.api-docs.version: openapi_3_0`).
- **AD-26 rule 4:** `springdoc.api-docs` is **disabled** in root `application.yaml`; enabled only in `application-local.yaml` and `src/test/resources/application-test.yaml` (not packaged into the runtime jar). Document routes are permitted by `OpenApiDocsSecurityConfiguration` (`@Profile({"local","test"})`).
- **Jackson:** Boot 4.1 writes JSON with Jackson 3. Property names match runtime JSON (`OpenApiFieldNameIT`). Keep that IT even when tooling already aligns.
- **Schemas:** `ApiError` / `ApiErrorField` come from record annotations; `OpenApiConfiguration` registers the named `ApiErrorCode` enum and shared error responses (no duplicated property maps).
- **Invariants:** named enum schemas; non-nullable fields in `required`; absent nullable values are JSON `null`; object keys sorted; every operation includes shared `ApiError` error responses; `/api/v1/__test/**` excluded from group `cfrms-v1`.

### Regenerate

Requires JDK 25 (Temurin) and Docker Desktop (Testcontainers).

**macOS / Linux:**

```bash
./scripts/contracts/generate-openapi.sh
```

**Windows PowerShell:**

```powershell
.\scripts\contracts\generate-openapi.ps1
```

Or from `apps/api`:

```powershell
.\mvnw.cmd "-Dcfrms.openapi.write=true" "-Dtest=OpenApiContractIT#openApiContractMatchesCommittedFile" test
```

### Check drift (no write)

```bash
cd apps/api && ./mvnw -Dtest=OpenApiContractIT,OpenApiFieldNameIT test
```

CI runs these inside `./mvnw clean verify` in `.github/workflows/backend-ci.yml`.

### After rebase onto Story 0.7 / 0.8

Regenerate this file and both clients (AD-1: do not hand-merge). New error codes from later stories (e.g. `WRONG_PLATFORM`, `INVALID_STATE`, `GROUP_MERGED`, `IDEMPOTENCY_KEY_REUSED`) appear only after regenerate.

## Clients

Both generators read **this** `contracts/openapi.json` only:

| Client | Tool (pinned) | Output |
| --- | --- | --- |
| TypeScript (`packages/api-client`) | orval **8.47.0**, pnpm **12.18.0** | `packages/api-client/src/generated` |
| Dart (Flutter mobile) | OpenAPI Generator **7.28.0**, generator `dart-dio`, `enumUnknownDefaultCase=true` (AD-1 quy tắc 6) | `apps/mobile/lib/api/generated` |

```bash
pnpm generate:clients
pnpm check:clients
```

See `packages/api-client/README.md` for the HTTP adapter example.

**S7 chưa kết luận; vị trí và cách Mini App lấy client áp dụng ở 0.13.** Flutter compile of the Dart client (including `*.g.dart` via `build_runner`) is Story **0.14**.
