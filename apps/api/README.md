# apps/api

Backend Java Spring Boot for CFRMS (WRMS): owns all business rules, state transitions, and authorization. Clients (web, Mini App, mobile) call this API only; they do not re-implement domain rules.

## Technology stack

| Item | Value |
| --- | --- |
| Group / artifact | `com.cfrms` / `api` |
| Root package | `com.cfrms.api` |
| Language | Java **25** LTS |
| Framework | Spring Boot **4.1.3** (Jackson **3.1.8**) |
| Build | Maven Wrapper (**3.10.1**) |
| ORM | Spring Data JPA |
| Database | PostgreSQL **18** / Flyway **12** |

## Prerequisites

- JDK **25** for host Maven builds and tests
- Docker Desktop / Engine with Compose v2+ (local stack + Testcontainers)
- On Windows with multiple JDKs, point the **current shell** at JDK 25 via `JAVA_HOME` / `Path`. Do not commit machine-specific paths.

### Maven Wrapper portability

- `mvnw` uses LF line endings (see `.gitattributes`); `mvnw.cmd` uses CRLF.
- Wrapper type is **script-only** (no `maven-wrapper.jar`).
- When staging for commit on Windows, ensure Git records `apps/api/mvnw` as executable mode **100755** (`git update-index --chmod=+x apps/api/mvnw` before commit). Do not commit machine-specific JDK paths.

## Fresh clone — local startup

1. Copy environment example (do not commit `.env`):

```powershell
Copy-Item deploy\.env.example deploy\.env
```

```bash
cp deploy/.env.example deploy/.env
```

2. Start API + PostgreSQL from the repository root:

```powershell
docker compose --env-file deploy/.env -f deploy/compose.local.yaml up -d --build
docker compose --env-file deploy/.env -f deploy/compose.local.yaml ps
curl.exe -i http://localhost:8080/api/v1/health
```

Expected health body: `{"status":"UP","db":"UP"}` (HTTP 200).

3. Logs and stop (keeps named volume `cfrms_local_pgdata`):

```powershell
docker compose --env-file deploy/.env -f deploy/compose.local.yaml logs -f api
docker compose --env-file deploy/.env -f deploy/compose.local.yaml down
```

Details: [deploy/README.md](../../deploy/README.md). Isolated fresh-volume verification (ports 18080/15432, volume `cfrms_fresh_verify_pgdata`) uses `deploy/compose.local.fresh-verify.yaml` — see deploy README.

### Host-side JAR run (optional)

Prefer Compose for local. If you run the packaged JAR on the host, ensure JVM UTC (also set in `ApiApplication.main` and Docker `JAVA_TOOL_OPTIONS`):

```powershell
$env:JAVA_TOOL_OPTIONS = "-Duser.timezone=UTC"
java -jar target\api-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

Provide `CFRMS_DB_*` env vars pointing at a reachable PostgreSQL 18.

## Build and test

From `apps/api` with JDK 25:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd test
.\mvnw.cmd verify
.\mvnw.cmd clean verify
```

```bash
./mvnw clean compile
./mvnw test
./mvnw verify
./mvnw clean verify
```

| Suite | Plugin | Reports |
| --- | --- | --- |
| Unit (`*Test`) | Surefire | `target/surefire-reports/` |
| Integration (`*IT`) | Failsafe | `target/failsafe-reports/` |

Integration tests require Docker (PostgreSQL **18** Testcontainers). They use a **separate** container DB — they do not touch the Compose `cfrms_local_pgdata` volume.

Focused read-only filter checks:

```powershell
.\mvnw.cmd -Dtest=ReadOnlyTransactionPathsTest test
.\mvnw.cmd -Dit.test=ReadOnlyTransactionFilterIT,ReadOnlyTransactionConnectionReuseIT verify
```

## Structural Seed packages

```text
com.cfrms.api
├── core/           # auth, calendar, db, error, health, http, json, lifecycle, …
├── modules/        # accounts, catalog, submission, … (package-info only in 0.4)
├── jobs/
└── integrations/   # ai, zalo, push, map (package-info / future clients)
```

Story 0.4 also adds `core.health`, `core.json`, and `core.http` for health, dual JsonMapper, and outbound timeouts. These align with AD-26 / AD-27 and remain under `core/` for future Story 0.5 ArchUnit package rules.

## Database conventions

| Setting | Value |
| --- | --- |
| Hibernate `ddl-auto` | `validate` |
| `open-in-view` | `false` |
| Flyway | enabled, `out-of-order: true`, `classpath:db/migration` |
| Migration names | `V<yyyyMMddHHmm>__description.sql` |
| Schema changes | Flyway only (no Hibernate DDL) |
| JVM / DB session TZ | UTC |
| `lock_timeout` | configurable (`CFRMS_DB_LOCK_TIMEOUT`, default `5s`) via Hikari `connection-init-sql` |
| Hikari `connection-timeout` | `5000` ms (acquisition bound) |

## Health endpoint

`GET /api/v1/health` — anonymous MVC controller in `core.health` (not Actuator). Outside role guard (temporary security permits it; Story 0.7 keeps it outside the guard).

```json
{ "status": "UP", "db": "UP" }
```

HTTP 503 with `"DOWN"` when the bounded `SELECT 1` probe fails. Does not expose hostnames, credentials, or stack traces.

## Unified ApiError (`core.error`)

Only `core.error` writes error bodies. Shape:

```json
{ "code": "MALFORMED_REQUEST", "message": "Nội dung yêu cầu không đọc được.", "fields": null }
```

- Enum codes + Vietnamese messages
- Bean Validation → `fields` when present
- ProblemDetail and Spring whitelabel `/error` disabled; `ApiErrorController` owns `/error`
- No raw SQL, stack traces, or default Spring error JSON to clients

```java
throw new BusinessException(ApiErrorCode.CONFLICT, "Trạng thái không hợp lệ.");
```

## JSON conventions (`core.json`)

Boot’s primary `tools.jackson.databind.json.JsonMapper` is customized in `JsonConfiguration` (not replaced). MVC converters and `ApiErrorResponseWriter` use that same **strict** mapper.

| Rule | Behavior |
| --- | --- |
| Property names | camelCase |
| Unknown properties | **rejected** → HTTP 400 `MALFORMED_REQUEST` |
| Timestamps | `Instant`, ISO-8601 UTC |
| Calendar dates | `LocalDate` (`yyyy-MM-dd`) |
| Enums | constant **names** (not ordinals / `toString`) |

`LenientExternalJsonMapper` is a **separate** bean (unknown properties ignored). Allowed use: decoding **Zalo / FCM / map** responses only — never WRMS API, AI contracts, or JSONB.

Future wiring:

- AI: `OutboundRestClientFactory.strictBuilder()`
- Zalo / FCM / map: `OutboundRestClientFactory.lenientExternalBuilder()`
- JSONB: primary strict `JsonMapper` (not implemented yet)

## Outbound HTTP (`core.http`)

| Property | Default | Applied to |
| --- | --- | --- |
| `cfrms.http.connect-timeout` | `5s` | JDK `HttpClient` connect timeout |
| `cfrms.http.read-timeout` | `10s` | `JdkClientHttpRequestFactory` read timeout |

Not PostgreSQL `lock_timeout` and not Hikari acquisition timeout. No retries/circuit-breakers in Story 0.4.

## Server-side sessions, prefix guard, and row scope (`core.auth`, `core.scope`)

Story 0.7 replaces `TemporarySecurityConfiguration` with `SecurityConfiguration`, `SessionAuthenticationFilter`, `SessionService`, and `core/scope`:

- **Tables:** minimal `"user"` (`id`, `role`, `locked_at`, `zalo_id` with partial unique index `uq_user_zalo_id`, owned by `modules/accounts`) and `session` (`token_hash` SHA-256 hex, `client_type`, `last_active_at`, `expires_at`, owned by `core/auth`). Plain tokens are never stored in DB.
- **Transport & CSRF protection:** Web (`ADMIN`, `WARD_OFFICER`, `WARD_LEADER`) uses `HttpOnly`, `Secure`, `SameSite=Strict` cookie (`cfrms_session`) and requires `X-Client: web` on non-GET requests; Mini App (`RESIDENT`) and mobile (`TASK_ASSIGNEE`) use `Authorization: Bearer`. Platform mismatch returns `403 WRONG_PLATFORM` with the expected platform name.
- **Filter order (AD-27 rule 5):** `SessionAuthenticationFilter` (short read-write transaction for `last_active_at`) → `AuthorizationFilter` → `ReadOnlyTransactionFilter`. Both filters have servlet-container auto-registration disabled.
- **Prefix guard & default deny:** permits `/api/v1/health` (GET/HEAD), `/api/v1/auth/**`, `/api/v1/files/**` (GET/HEAD); restricts `/resident/**`, `/assignee/**`, `/officer/**` (with `/officer/queue` restricted to `WARD_LEADER` and non-GET/HEAD under `/officer` returning `403` for `WARD_LEADER`), `/admin/**` (`403` for `WARD_LEADER`), `/me/**`, `/config/**`, `/uploads/**`; denies everything else.
- **Row scope (`core/scope`):** `RowScope` + `ScopedJdbcReader` produce parameterized SQL predicates by prefix/role and translate out-of-scope or missing IDs to `404 NOT_FOUND`. `AbstractScopeIntegrationTest` provides the reusable test template.
- **Local dev sessions:** `POST /api/v1/auth/dev-session` (`@Profile("local")` only, absent outside `local`) creates a synthetic user if missing and returns a Web cookie or Bearer token for shell testing before Epic 1 login exists.

## GET/HEAD read-only transactions (`core.db`)

Every GET and HEAD (except health and files) runs in a Spring-managed read-only transaction that PostgreSQL enforces (AD-3, AD-27 rule 5, R1 việc 3).

| Item | Detail |
| --- | --- |
| Filter | `ReadOnlyTransactionFilter` (`OncePerRequestFilter`) |
| Paths | `ReadOnlyTransactionPaths` — `PathPattern` segment boundaries |
| TX manager | Boot `JpaTransactionManager` via `TransactionTemplate` (AD-25) |
| PG enforcement | `SET TRANSACTION READ ONLY` on the TX-bound connection |
| Lifecycle | open TX → set PG read-only → `filterChain.doFilter` → always `setRollbackOnly()` → end |
| Proof | `SHOW transaction_read_only` → `on`; writes → SQLSTATE **25006** |

### Exclusions

- Exact: `/api/v1/health`
- Files: `/api/v1/files`, `/api/v1/files/{*rest}`

Not excluded: `/api/v1/health-report`, paths containing `files` outside `/api/v1/files/**`. Query strings and context path do not break matching.

POST / PUT / PATCH / DELETE / OPTIONS are never wrapped.

### Propagation and limitations

- Downstream `@Transactional` `REQUIRED` **joins** the read-only TX; it does not become writable; PG still rejects writes.
- **Not** blocked by this filter (architecture forbids for GET/HEAD): `REQUIRES_NEW`, `NOT_SUPPORTED`, raw `DataSource.getConnection()`, a second `PlatformTransactionManager`, `@Async` / off-thread work.
- Always-rollback clears aborted connections after `25006` and prevents committing accidental writes if enforcement were bypassed at the app layer.

Connection-pool proof (Failsafe): `ReadOnlyTransactionConnectionReuseIT` uses Hikari `maximum-pool-size=1` and `pg_backend_pid()` to show the same backend connection is writable (`transaction_read_only=off`) after a protected GET and after a rejected GET write. Production pool size is unchanged.

## Architecture tests and CI (Story 0.5)

Architecture boundaries are enforced by ArchUnit (`ArchitectureTest`) during Surefire (`./mvnw test`) and Failsafe (`./mvnw verify`):

- **Package dependencies:** Feature modules (`modules.<name>`) must not depend on each other; `core` must not depend on `modules`, `integrations`, or `jobs`; `integrations` must not depend on `modules` or `jobs`; `modules` must not depend on `jobs`.
- **JPA ownership:** `@Entity` and repository types must reside in and be accessed only within the owner package (`core.<subpackage>`, `modules.<module>`, or `jobs`). Controllers never return `@Entity` types.
- **Audience DTO isolation:** Audience controllers (`Resident`, `Assignee`, `Officer`, `Admin`) only return DTOs carrying their own audience prefix token; shared controllers return unprefixed DTOs. All DTO simple names are unique across the backend and declared as top-level types (not nested).
- **Use case & transaction rules:** Non-`MANDATORY` `@Transactional` is restricted to `*UseCase` classes in `modules` or `jobs`; `@Transactional(propagation = Propagation.MANDATORY)` is allowed on `core` write helpers; controllers and `@Scheduled` methods must never carry `@Transactional`. `REQUIRES_NEW`, `noRollbackFor`, `@Async`, and Spring application events (`ApplicationEventPublisher`, `@EventListener`, `@TransactionalEventListener`) are forbidden.
- **Forbidden JPA & time types:** `@SoftDelete`, `@SQLRestriction`, `@Where`, `@Filter`, `@Version`, `cascade = CascadeType.REMOVE` / `CascadeType.ALL`, and `orphanRemoval = true` are forbidden. Entities, DTOs, and `integrations.ai` contracts must use `Instant` or `LocalDate` (never `LocalDateTime`, `Date`, `java.sql.Date`, `Timestamp`, or `OffsetDateTime`).

Run architecture and migration naming tests locally:

```bash
./mvnw -Dtest="com.cfrms.api.architecture.*" test
```

Repository-level CI scripts (run from repo root):

```bash
bash scripts/ci/check-license.sh
bash scripts/ci/check-migrations.sh
bash scripts/ci/check-boundary.sh
```

GitHub Actions workflow [`.github/workflows/backend-ci.yml`](../../.github/workflows/backend-ci.yml) defines two required checks for branch protection on `main` and `develop`:

- `Repository Checks (AGPL-3.0 & Migrations)` (also checks `config/boundary.geojson` and `config/seed/` parity)
- `Backend Build & Tests`

## Lifecycle, history, and idempotency framework (Story 0.8)

Core transactional primitives for domain modules:

- `core/lifecycle`: `StateTransitionTables` (all three PRD §4.1 state machines), `LifecycleCommands` (`assertGroupState`; epic commands are added by each epic), `LifecycleActor` (`Role` enum + `AuthenticatedActor` adapter), pessimistic row-locking (`lockGroups` in ascending UUID order), and `settleGroup` hook.
- `core/history`: `HistoryService` writing typed `HistoryEventPayload` entries into append-only `history_event` (updates/deletes blocked by PostgreSQL trigger `trg_history_event_append_only`).
- `core/idempotency`: `IdempotencyService` claiming `Idempotency-Key` values via `INSERT ... ON CONFLICT DO NOTHING` first in the use-case transaction, deterministic payload hashing, replay (`resource_id` required before commit), HTTP 409 `IDEMPOTENCY_KEY_REUSED`, and `IdempotencyCleanupJob` + `IdempotencyCleanupUseCase` purging keys older than `cfrms.idempotency.ttl` (default `7d`) under `JobAdvisoryLock.IDEMPOTENCY_CLEANUP`.
- `core/calendar`: single authoritative UTC `Clock` bean (`ClockConfiguration`).

Epic owners writing new commands into `core/lifecycle` must follow [`LIFECYCLE.md`](LIFECYCLE.md).

## Settings, working calendar, boundary GeoJSON, and mobile 426 gate (Story 0.9)

- `core/settings`: Flyway `setting` table + `SettingKey` enum (startup fails on unknown keys, mismatched types, or invalid setting values); missing-only startup seeding from `config/seed/settings-default.json` recording `CONFIG` `SYSTEM` events via `core/history` without overwriting Admin edits; `GET /api/v1/config` returning role-scoped projections, `sourceUrl`, git `commit`, and `config/boundary.geojson` (with zero secrets); `cfrms.deployment.source-url` and `cfrms.deployment.signing-secret` required outside `local` profile.
- `core/settings.BoundaryService`: JTS `1.20.0` containment check over `HOA_CHAU`, `HOA_PHUOC`, and `HOA_XUAN` polygons/`MultiPolygon`s (built from OpenStreetMap ODbL 1.0 relations; deterministic alphabetical edge tie-break `HOA_CHAU` < `HOA_PHUOC` < `HOA_XUAN`).
- `core/settings.MobileAppVersionFilter`: enforces `min_mobile_app_version` (default `0.1.0`) against `X-App-Version` for mobile callers (rejecting missing, invalid, or outdated headers with HTTP `426 APP_VERSION_TOO_OLD` on all routes except `/api/v1/health` and `/api/v1/files/**`).
- `core/calendar.WorkingDayCalendar`: working-day arithmetic in `Asia/Ho_Chi_Minh`, skipping configured `holidays` and weekends while respecting Saturday/Sunday `compensatory_workdays`.

## What Stories 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 0.10, and 0.11 implement and defer

| Story | Status / Scope |
| --- | --- |
| 0.4–0.5 | Done: PostgreSQL/Flyway foundation, error contract, read-only TX filter, ArchUnit & CI |
| 0.6 | Done: OpenAPI generation, `contracts/openapi.json`, generated TS & Dart clients |
| 0.7 | Done: sessions, prefix guard, `WRONG_PLATFORM`, `core/scope`, `dev-session` |
| 0.8 | Done: `core/lifecycle`, `core/history`, `core/idempotency` |
| 0.9 | Done: `setting` seed, `WorkingDayCalendar`, `BoundaryService`, `/config`, `sourceUrl`/`commit`, `426 APP_VERSION_TOO_OLD` |
| 0.10 | Done: `POST /uploads` (re-encode/strip metadata), `GET /files/:id` HMAC download, daily quotas |
| 0.11 | Done: `core/notification`, `device_token`, `jobs/` (`pg_try_advisory_xact_lock`, `job_run`, `job_batch_limit`), 3-step FCM HTTP v1 push (`integrations/push`), unattached image cleanup, `/health` latest `jobs` |
| 1.2 | Done: initial `ADMIN` bootstrap (`modules/accounts` + `core/auth` `credential` Argon2id), idempotent on restart, fail-fast missing deployment config |
| 1.5 | Done: Admin lock/unlock (`POST /admin/users/{id}/lock`, `unlock` revoking sessions & `device_token`, `CANNOT_LOCK_SELF`), password reset (`reset-password` forcing change + clearing lockout), `ACCOUNT` history queries (`GET /admin/account-events`, `GET /officer/account-events`), explicit `ON DELETE RESTRICT` on `image.uploader_id` |
| 1.8 | Done: `POST /api/v1/auth/zalo` silent resident login (`integrations/zalo` Graph `/v2.0/me` + `appsecret_proof`, IP rate limit, fail-fast `CFRMS_ZALO_APP_SECRET` outside `local`), `"user"` resident registration columns, `setting` key `mini_app_session_ttl_days`, `ZALO_UNAVAILABLE`, `MeResponse.registeredAt`, and `apps/mini-app` silent Zalo login + retry UI |
| 2.1 | Done: `consent` table (`modules/submission`), `GET`/`POST /api/v1/resident/consent`, `hidden_data_retention_days` setting (default `90`), `CONSENT_VERSION_OUTDATED` (409), idempotent `ON CONFLICT (user_id, version) DO NOTHING` preserving original `consented_at` |
| later | Business entities/workflows, real Zalo/map/AI model inference, user notification inbox endpoints |

## Initial Admin bootstrap (Story 1.2)

- **Tables:** Flyway adds `username` (nullable, case-insensitive partial unique index `uq_user_username_lower`) and `full_name` to `"user"` (`modules/accounts`), and creates `credential` (`core/auth`, `user_id` FK `ON DELETE RESTRICT`, `password_hash`, `must_change_password`, `failed_attempts`, `locked_until`).
- **Bootstrap rule:** On startup, `InitialAdminStartupRunner` calls `BootstrapInitialAdminUseCase` under a PostgreSQL transaction advisory lock (`pg_advisory_xact_lock`). When no `ADMIN` account exists in `"user"`, it creates the first `ADMIN`, hashes the initial password with Spring Security `Argon2PasswordEncoder` (Argon2id via BouncyCastle), sets `must_change_password = true`, and records an `ACCOUNT` history event (`INITIAL_ADMIN_CREATED`) with actor `SYSTEM`.
- **Idempotency & fail-fast:** When at least one `ADMIN` already exists, startup does nothing and resets no passwords. When no `ADMIN` exists and deployment config is missing, startup aborts and names the missing keys (`cfrms.accounts.initial-admin.username` / `CFRMS_INITIAL_ADMIN_USERNAME`, `cfrms.accounts.initial-admin.password` / `CFRMS_INITIAL_ADMIN_PASSWORD`). Initial passwords are never logged, recorded in `history_event`, or committed to the repository.
- **Deployment env vars:** `CFRMS_INITIAL_ADMIN_USERNAME`, `CFRMS_INITIAL_ADMIN_PASSWORD`, optional `CFRMS_INITIAL_ADMIN_FULL_NAME` (defaults to `Quản trị viên hệ thống`).

## Notification framework, background jobs, and manual FCM device check (Story 0.11)

- **`core/notification`:** `NotificationService` writes typed `notification` rows (`type`, `object_id`, typed `params` JSONB, `recipient_id` — no prose) using `@Transactional(propagation = Propagation.MANDATORY)` and deduplicates at most one row per `(recipientId, type)` inside a single command transaction. Also manages `device_token` registration/reassignment/removal (`ON DELETE RESTRICT` because accounts lock via `locked_at` rather than hard deletion).
- **`jobs/`:** `ScanningJobExecutor` guards each scan with `pg_try_advisory_xact_lock`, limits batches to `setting` key `job_batch_limit` (default `50`), records `job_run` (`SUCCEEDED`/`FAILED`) with 14-day retention (`cfrms.jobs.history-retention`), and runs external calls outside any DB transaction (`claimInTx -> externalStepOutsideTx -> recordInTx`). `NotificationPushUseCase` sends batches via FCM `sendEach`, keeps `pushed_at` null whenever any device of the same recipient hits a transient error, applies capped exponential backoff up to `cfrms.jobs.push-max-attempts` (default `5`), abandons permanent errors/stale notifications past `cfrms.jobs.push-max-age` (default `24h`), and only enables `NotificationPushJob` when `cfrms.push.fcm.enabled=true`. `GET /api/v1/health` exposes the latest `job_run` summary (`jobName`, `status`, `startedAt`, `finishedAt`) via indexed `LATERAL LIMIT 1` queries.
- **FCM HTTP v1 (`integrations/push`):** Sets Android notification channel `wrms_hazard_urgent` (high priority) for `TASK_ON_HOLD` and `wrms_task_default` (normal priority) for other types. Enable real delivery via deployment secrets (never committed to Git):
  - `CFRMS_FCM_ENABLED=true`
  - `CFRMS_FCM_CREDENTIALS_PATH=/path/to/firebase-service-account.json` (or `CFRMS_FCM_CREDENTIALS_JSON`)
  - Optional `CFRMS_FCM_PROJECT_ID`
- **Manual Android verification (R1 item 7 / M6):**
  1. Obtain a real FCM device token on Android from the Story 0.14 Flutter shell (`FirebaseMessaging.instance.getToken()` once `google-services.json` is configured) or a minimal Android test app attached to the same Firebase project.
  2. Insert a test `TASK_ASSIGNEE` user, its `device_token` row, and an unpushed `notification` row (`pushed_at IS NULL`) pointing to that user.
  3. Run `apps/api` with `CFRMS_FCM_ENABLED=true` and `CFRMS_FCM_CREDENTIALS_PATH=...` and verify the Android device receives the push, `notification.pushed_at` is populated only after sending, and an expired/unregistered token is deleted from `device_token`.

## Current status

Story 0.4–0.11 + Story 0.15 AI contract complete on backend.
