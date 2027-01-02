# deploy

Deployment assets for CFRMS (WRMS): Docker Compose, future Caddyfile, backup and restore scripts.

## Local environment (Story 0.4)

Compose file: `deploy/compose.local.yaml`

Services:

| Service | Role |
| --- | --- |
| `api` | Spring Boot backend (profile `local`, non-root user in image) |
| `postgres` | PostgreSQL **18** |
| `map` | Caddy phục vụ `/map/` (PMTiles, style, font, sprite) trên `127.0.0.1:${CFRMS_MAP_PORT:-8088}` |

Demo Caddy phục vụ cùng cây `/map/`. File PMTiles không commit; tạo bằng script trước khi start.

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
| `CFRMS_MAP_PORT` | `8088` | Host port for local `/map/` |
| `CFRMS_MAP_STYLE_URL` | `http://127.0.0.1:8088/map/style.json` | Public MapLibre style URL returned by `/config` |
| `CFRMS_MAP_DATA_DIR` | `./map-data` | Host directory mounted at `/srv/map` |

The API reaches PostgreSQL at hostname `postgres` (Compose DNS), not `localhost`.

> **Reverse proxy note:** `CFRMS_TRUSTED_PROXY_CIDRS` defaults to loopback only (`127.0.0.1/32,::1/128`). When the API runs behind Caddy, Nginx, or another reverse proxy container on a Docker Compose network, `remoteAddr` is the proxy container's IP. Configure only the reverse proxy's specific `/32` IP or a dedicated narrow proxy-only Docker subnet (avoid broad ranges such as `172.16.0.0/12`, and keep the API port bound to loopback or internal-only rather than `0.0.0.0`) so `X-Forwarded-For` resolves the real client IP safely without allowing header spoofing. Set an empty value to disable forwarding-header trust completely.

### Map assets for local `/map/` (Story 2.3)

From the repository root, generate PMTiles clipped to `config/boundary.geojson`, plus style, fonts, and sprites. Output stays in `deploy/map-data/` and is gitignored.

```powershell
node deploy/prepare-map.mjs --public-base http://127.0.0.1:8088/map
```

Then start Compose (includes the `map` service) and verify Range with a real GET:

```powershell
docker compose --env-file deploy/.env -f deploy/compose.local.yaml up -d --build
node deploy/verify-map-http.mjs --base http://127.0.0.1:8088
```

`GET /map/hoa-xuan.pmtiles` with header `Range: bytes=0-1` must return **206**. Mini App origin `https://h5.zdn.vn` must receive matching `Access-Control-Allow-Origin`. `style.json` must not point at any host other than the project map server.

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

---

## Demo HTTPS environment (Story 0.16)

Compose file: `deploy/compose.demo.yaml` (completely separate from `compose.local.yaml`; `pilot` is outside v1 scope).

### Architecture & security boundaries

| Service | Network | Public Ports | Notes |
| --- | --- | --- | --- |
| `caddy` | `demo_edge` (`172.30.10.10`) | `80:80`, `443:443` | Serves `@cfrms/web` SPA `/`, `/map/` static map assets, and proxies `/api/*` to `api:8080`. Port 80 redirects HTTP → HTTPS and supports HTTP-01 certificate challenges. Never mounts or serves storage. `/map/` is not compressed so Range GET can return 206. |
| `api` | `demo_edge`, `demo_internal` | None | Spring Boot `demo` profile, JSON stdout logs with `requestId`, CORS `https://h5.zdn.vn` only (no credentials), springdoc disabled, trusts `X-Forwarded-For` only from Caddy `172.30.10.10/32`, uploads stored in `cfrms_demo_uploads`. |
| `ai` | `demo_internal` (`internal: true`) | None | FastAPI AI Module on internal network only. Mounts `${CFRMS_AI_WEIGHTS_DIR:-./models}` read-only at `/models`. |
| `postgres` | `demo_internal` (`internal: true`) | None | PostgreSQL 18 on internal network only (`cfrms_demo_pgdata`). |

### Required external inputs

1. Copy `deploy/secrets.example` to an external location (or gitignored `deploy/.env.demo`):
   - Mandatory domain & off-host restic repo: `CFRMS_DOMAIN`, `RESTIC_REPOSITORY`, `RESTIC_PASSWORD` (no defaults or placeholders in Git).
   - Mandatory deployment metadata & secrets: `CFRMS_SOURCE_URL`, `CFRMS_SIGNING_SECRET`, DB credentials, initial Admin credentials, and platform keys (Zalo, VietMap, FCM). Set `CFRMS_MAP_STYLE_URL` to `https://$CFRMS_DOMAIN/map/style.json` after generating map assets into `CFRMS_MAP_DATA_DIR`.
2. Review `deploy/demo-accounts.md` for platform account roles (AD-26), GCP budget/alert status, and backup key holder designation.

### Optional: install YOLOv8n model weights

Because `demo_internal` is `internal: true`, the `ai` container cannot download weights at runtime. To enable YOLO inference:

1. Copy the trained weights file (e.g. `best.pt`) into `deploy/models/best.pt` on the VPS (gitignored), or place it in an external directory and set `CFRMS_AI_WEIGHTS_DIR=/path/to/models`.
2. Set `CFRMS_AI_YOLO_WEIGHTS=/models/best.pt` in `.env.demo`.
3. Leave `CFRMS_AI_YOLO_WEIGHTS` empty to start the AI service without a model (`GET /health` returns `"modelVersion": null`).

### Validate Compose configuration

```bash
CFRMS_DOMAIN=demo.example.vn \
CFRMS_SOURCE_URL=https://github.com/qxh1145/wrms \
CFRMS_COMMIT=0123456789abcdef0123456789abcdef01234567 \
CFRMS_SIGNING_SECRET=example \
CFRMS_DB_NAME=cfrms \
CFRMS_DB_USER=cfrms \
CFRMS_DB_PASSWORD=example \
CFRMS_INITIAL_ADMIN_USERNAME=admin \
CFRMS_INITIAL_ADMIN_PASSWORD=example \
CFRMS_ZALO_APP_SECRET=example \
docker compose -f deploy/compose.demo.yaml config
```

Only ports `80` (HTTP→HTTPS redirect / HTTP-01) and `443` (HTTPS) are published.

### Deploy a commit from `origin/<branch>` (default: `main`)

```bash
DEPLOY_ENV_FILE=/path/to/.env.demo bash deploy/deploy.sh <commit_sha>
```

Fail-fast checks enforced by `deploy/deploy.sh` (and mirrored by `deploy/build-clients.sh`):
- Rejects missing required configuration/secrets before modifying Git or containers.
- Verifies `<commit_sha>` exists on `origin/${CFRMS_DEPLOY_BRANCH:-main}` (rejects invalid branch names).
- When `services/ai` installs `ultralytics`, verifies root `LICENSE` is AGPL-3.0 and `CFRMS_SOURCE_URL` is publicly accessible.
- Injects `CFRMS_COMMIT` into `api` and verifies `/api/v1/health` (and `/api/v1/config` when verify credentials are provided).

#### Branch strategy while `main` only has the initial skeleton

Currently `origin/main` only holds the 11/11 skeleton without application code or root `LICENSE`. You have two supported options:

1. **Deploy directly from `develop` during demo bring-up** (no changes to `main` yet):
   ```bash
   CFRMS_DEPLOY_BRANCH=develop DEPLOY_ENV_FILE=/path/to/.env.demo bash deploy/deploy.sh <commit_sha>
   CFRMS_DEPLOY_BRANCH=develop DEPLOY_ENV_FILE=/path/to/.env.demo bash deploy/build-clients.sh <commit_sha>
   ```
   (Or set `CFRMS_DEPLOY_BRANCH=develop` in `.env.demo`.)
2. **Promote `develop` → `main` for release deploys** (default `CFRMS_DEPLOY_BRANCH=main`):
   - Bring application code from `develop` onto `main` **without** internal planning/agent directories (`_bmad`, `_bmad-output`, `.agent`, `.agents`, `.claude`, `.cursor`, `HUONG-DAN-BMAD.md`, `handoff`).
   - **Keep root `LICENSE` (AGPL-3.0)** on `main` — `deploy.sh` requires `${sha}:LICENSE` whenever `services/ai` installs `ultralytics`.
   - Example promotion flow (from a clean checkout of `main`):
     ```bash
     git checkout main
     git checkout origin/develop -- .
     git rm -r --ignore-unmatch _bmad _bmad-output .agent .agents .claude .cursor HUONG-DAN-BMAD.md handoff
     test -f LICENSE && grep -Fq "GNU AFFERO GENERAL PUBLIC LICENSE" LICENSE
     git commit -m "chore(release): promote develop to main (exclude BMAD artifacts, keep AGPL LICENSE)"
     ```
     (Verify the diff before pushing to `origin/main`.)

### Build Mini App and Android APK from the exact same SHA

```bash
DEPLOY_ENV_FILE=/path/to/.env.demo bash deploy/build-clients.sh <commit_sha>
```

- Mini App production build enforces `VITE_API_BASE=https://$CFRMS_DOMAIN` and `VITE_BUILD_COMMIT=<commit_sha>` (deploy manually with `zmp deploy` from `apps/mini-app`).
- Android APK build passes `--dart-define=API_BASE_URL=https://$CFRMS_DOMAIN --dart-define=BUILD_COMMIT=<commit_sha>` (or run Mobile CI `workflow_dispatch` with `api_base_url` on the same commit).

### Daily encrypted backup & restore drill

Initialize the external restic repository once (with the two designated backup key holders present):

```bash
restic init
```

Run daily backup (e.g. host cron / systemd timer):

```bash
DEPLOY_ENV_FILE=/path/to/.env.demo bash deploy/backup.sh
```

- **Key-holder gate:** `backup.sh` stops before creating or pruning snapshots while `deploy/demo-accounts.md` still has `BACKUP_KEY_HOLDERS_STATUS: PENDING`.
- Snapshots both PostgreSQL (`pg_dump --format=custom`) and `cfrms_demo_uploads` into `RESTIC_REPOSITORY`, enforcing 14-day retention (`--keep-within 14d --prune`). Any error exits non-zero without deleting unexpired snapshots.

Run restore + pre-open purge:

```bash
DEPLOY_ENV_FILE=/path/to/.env.demo bash deploy/restore.sh [snapshot_id]
```

- Verifies and extracts the encrypted snapshot before stopping services.
- Stops `caddy`, `api`, and `ai`, restores PostgreSQL and `cfrms_demo_uploads`, runs `PurgeMaintenanceRunner` (`--spring.main.web-application-type=none --cfrms.maintenance.run-purge-and-exit=true`) **before** starting `api` and `caddy`, then brings the stack back up.
- Record real drill outcomes in `deploy/demo-accounts.md` once executed on provisioned infrastructure.

