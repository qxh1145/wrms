## Summary

Story 0.6 — generate and commit `contracts/openapi.json` from `apps/api`, plus TypeScript (`packages/api-client` via Orval) and Dart (`apps/mobile/lib/api/generated` via OpenAPI Generator `dart-dio`) clients, with drift checks and CI.

### AD-26 / security

- Root `application.yaml`: `springdoc.api-docs.enabled: false`
- Enabled only in `application-local.yaml` and `application-test.yaml`
- `OpenApiDocsSecurityConfiguration` `@Profile({"local","test"})` + `@Order(1)` permits `/v3/api-docs/**` (and Swagger UI paths)
- Removed docs `permitAll` from `TemporarySecurityConfiguration` (0.7 will delete that class; keep the docs chain after rebase)

### Rebase notes (0.7 / 0.8)

After **#9 (0.7)** and **#8 (0.8)** merge:

1. Rebase this branch
2. Keep `OpenApiDocsSecurityConfiguration` so contract ITs are not 401 under `anyRequest().denyAll()`
3. Regenerate contract + clients (AD-1: regenerate, do not hand-merge). Expected new `ApiErrorCode` values: `WRONG_PLATFORM` (0.7); `INVALID_STATE`, `GROUP_MERGED`, `IDEMPOTENCY_KEY_REUSED` (0.8)

```bash
# OpenAPI
./scripts/contracts/generate-openapi.sh
# or Windows: .\scripts\contracts\generate-openapi.ps1

pnpm generate:clients
pnpm check:clients
```

### Dart / Story 0.14

Generated client uses `json_serializable` but **does not include `*.g.dart`**. Story 0.6 only generates and drift-checks sources; `build_runner` / Flutter compile belongs to **0.14**.

## Test plan

- [x] `apps/api`: `./mvnw -Dtest=OpenApiContractIT,OpenApiFieldNameIT test` (needs Docker/Testcontainers)
- [x] `pnpm check:clients`
- [x] `pnpm typecheck:api-client && pnpm test:api-client` (includes `health({ signal })` via `RequestInit`)
- [x] Drift trials: mutate OpenAPI / generated TS / generated Dart → corresponding check fails; restore → pass
- [ ] After rebase onto 0.7/0.8: regenerate OpenAPI + clients; re-run checks above

## How to regenerate

| Artifact | Command |
| --- | --- |
| `contracts/openapi.json` | `./scripts/contracts/generate-openapi.sh` or `.\scripts\contracts\generate-openapi.ps1` |
| TS + Dart clients | `pnpm generate:clients` |
| Drift checks | `pnpm check:clients` |
