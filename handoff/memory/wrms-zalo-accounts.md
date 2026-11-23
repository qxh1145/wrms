---
name: wrms-zalo-accounts
description: WRMS Zalo Mini App / Zalo App ids, deploy quota, and spike lessons (zmp start -D fails on iPhone, use zmp deploy -p)
metadata:
  type: reference
---

Mini App id `2834270151776967659`, Zalo App id `3500279034128203381` (owner of record: Trần Anh Quân). Roles page: https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/roles — tester's Zalo account must be Developer/Admin to open Development builds. App Secret lives only in `ZALO_APP_SECRET` env (never in repo/chat).

`zmp deploy` quota is 300 per month for the whole project; CI must not auto-deploy. On iPhone 13 / iOS 18.7 `zmp start -D` hangs, so spikes used `zmp deploy -p -m "<desc>"` (Development builds `zdev-fa897b20`, `zdev-6abc4259`, `zdev-ccf1c455`). Deployed builds bake in `VITE_API_BASE`. Webview origin is `https://h5.zdn.vn` (CORS). Graph `/v2.0/me` returns HTTP 200 even on error — check body for `id` vs `error`; `appsecret_proof` not enforced for this app but still sent in header.

Spike code and how-to: `spikes/zalo-login/README.md`, results `KET-QUA.md`.

Related: [[wrms-open-decisions]], [[wrms-project-overview]].
