# deploy

Deployment assets for CFRMS (WRMS): Docker Compose, future Caddyfile, backup and restore scripts.

## Local environment (Story 0.4)

Compose file: `deploy/compose.local.yaml`

Services:

| Service | Role |
| --- | --- |
| `api` | Spring Boot backend (profile `local`, non-root user in image) |
| `postgres` | PostgreSQL **18** |

AI, Caddy, demo and pilot stacks are **not** part of Story 0.4.

### Prerequisites

- Docker Desktop (or Docker Engine) with Compose v2+
- JDK 25 only required for host-side Maven builds/tests; the API image embeds Temurin 25

### Environment variables

1. Copy the example file (do not commit `.env`):

```powershell
Copy-Item deploy\.env.example deploy\.env
```

```bash
cp deploy/.env.example deploy/.env
```

2. Edit `deploy/.env` if needed. Defaults:

| Variable | Default | Notes |
| --- | --- | --- |
| `CFRMS_API_PORT` | `8080` | Host and container API port |
| `CFRMS_DB_NAME` | `cfrms` | Database name |
| `CFRMS_DB_USER` | `cfrms` | Database user |
| `CFRMS_DB_PASSWORD` | `cfrms_local_dev_only` | Local-only placeholder; not a production secret |
| `CFRMS_DB_HOST_PORT` | `5432` | Published on **127.0.0.1 only** for host tools |
| `CFRMS_DB_LOCK_TIMEOUT` | `5s` | PostgreSQL `lock_timeout` on each JDBC connection |
| `CFRMS_TRUSTED_PROXY_CIDRS` | `127.0.0.1/32,::1/128` | Comma-separated CIDRs trusted to supply `X-Forwarded-For` for login rate limiting |

The API reaches PostgreSQL at hostname `postgres` (Compose DNS), not `localhost`.

> **Reverse proxy note:** `CFRMS_TRUSTED_PROXY_CIDRS` defaults to loopback only (`127.0.0.1/32,::1/128`). When the API runs behind Caddy, Nginx, or another reverse proxy container on a Docker Compose network, `remoteAddr` is the proxy container's IP. Configure only the reverse proxy's specific `/32` IP or a dedicated narrow proxy-only Docker subnet (avoid broad ranges such as `172.16.0.0/12`, and keep the API port bound to loopback or internal-only rather than `0.0.0.0`) so `X-Forwarded-For` resolves the real client IP safely without allowing header spoofing. Set an empty value to disable forwarding-header trust completely.

### Start from a fresh clone

From the repository root:

```powershell
docker compose --env-file deploy/.env -f deploy/compose.local.yaml up -d --build
docker compose --env-file deploy/.env -f deploy/compose.local.yaml ps
docker compose --env-file deploy/.env -f deploy/compose.local.yaml logs --tail 50 api
curl.exe -i http://localhost:8080/api/v1/health
```

```bash
docker compose --env-file deploy/.env -f deploy/compose.local.yaml up -d --build
curl -i http://localhost:8080/api/v1/health
```

Expected: HTTP 200 and `{"status":"UP","db":"UP"}`. Flyway applies `V202611252140__bootstrap_flyway.sql` on first empty database.

### Stop without deleting database data

```powershell
docker compose --env-file deploy/.env -f deploy/compose.local.yaml down
```

Named volume `cfrms_local_pgdata` is kept. **Do not** run `down -v` unless you intend to destroy local database data.

### PostgreSQL 18 volume note

Official `postgres:18` images store data under `/var/lib/postgresql/18/docker` and declare the volume at `/var/lib/postgresql`. This Compose file mounts `cfrms_local_pgdata` at `/var/lib/postgresql` (not the old `/var/lib/postgresql/data` path).

### Database access from the host

PostgreSQL is published only on loopback: `127.0.0.1:5432` (or `CFRMS_DB_HOST_PORT`). It is not published on all interfaces.

### Isolated fresh-environment verification

To prove a **new** empty volume + Flyway first migration without touching `cfrms_local_pgdata`, use the standalone file `deploy/compose.local.fresh-verify.yaml` (ports **18080** / **15432**, volume `cfrms_fresh_verify_pgdata`). Prefer a standalone file over a Compose override: merged `ports` lists append and would conflict with the developer stack on `5432`.

```powershell
docker compose --env-file deploy/.env -p cfrms-fresh-verify `
  -f deploy/compose.local.fresh-verify.yaml up -d --build

curl.exe -i http://localhost:18080/api/v1/health

docker compose --env-file deploy/.env -p cfrms-fresh-verify `
  -f deploy/compose.local.fresh-verify.yaml down
```

This does **not** delete volumes. Remove the verify volume only when intentional:

```powershell
docker volume rm cfrms_fresh_verify_pgdata
```

First boot on an empty verify volume creates `flyway_schema_history` and applies `V202611252140__bootstrap_flyway.sql`.### Image notes

- Multi-stage Dockerfile under `apps/api`: Temurin **25** JDK build → JRE runtime
- Runtime user: non-root `cfrms`
- `JAVA_TOOL_OPTIONS=-Duser.timezone=UTC` in image and Compose
