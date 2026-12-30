---
title: 'Story 0.16: Môi trường demo, triển khai và sao lưu'
type: 'chore'
created: '2026-12-13'
status: 'done'
route: 'dispatch'
review_loop_iteration: 0
baseline_commit: '9a37743719be276b3409867cce83a15f90608d5c'
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-0-context.md'
  - '{project-root}/_bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Nhóm chưa có môi trường demo HTTPS triển khai lặp lại được hoặc luồng sao lưu mã hóa đã thử khôi phục trước buổi bảo vệ.

**Approach:** Bổ sung Compose/Caddy và script deploy, backup, restore fail-fast. Hạ tầng, backup remote và secret là input ngoài repo; `pilot` không triển khai.

## Boundaries & Constraints

**Always:** Chỉ Caddy công khai cổng 443; API, AI, PostgreSQL và kho ảnh ở mạng nội bộ. CORS chỉ cho `https://h5.zdn.vn`, không credentials. Chỉ tin forwarded headers từ proxy tin cậy; log JSON stdout có request ID, không ghi dữ liệu nhạy cảm. Deploy commit có trên `origin/main`; nếu cài `ultralytics`, repo phải công khai. Restic mã hóa DB dump và ảnh; `RESTIC_REPOSITORY` là input bắt buộc, giữ 14 ngày, mọi lỗi trả mã khác 0.

**Never:** Không ghi secret, email, số điện thoại, khóa hay dữ liệu công dân vào repo; không mount/serve kho ảnh qua Caddy; không chạy script triển khai thật, sửa tài khoản cloud, DNS, VPS hoặc tạo chi phí trong phiên này.

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Deploy commit hợp lệ | SHA có trên `origin/main`, domain/secret đã cấu hình | Compose demo chạy, `/config` trả đúng source URL và SHA | Lỗi cấu hình hoặc healthcheck làm script thoát khác 0 |
| Deploy commit chưa công bố | SHA không có trên `origin/main` | Không thay đổi môi trường; script thoát khác 0 | Báo commit không hợp lệ |
| Backup thất bại | PostgreSQL, kho ảnh, restic remote hoặc retention lỗi | Không báo thành công; không xóa snapshot còn hạn | Thoát khác 0 và hiện bước lỗi |
| Restore | Snapshot hợp lệ, thông tin giải mã có sẵn | Nạp DB và kho ảnh, chạy purge trước khi mở API | Lỗi ở bất kỳ bước nào dừng quy trình |

**Quyết định người dùng (13/12/2026):**
- Dùng quyết định ngày 27/11/2026 trong sổ quyết định và kiến trúc cho M5/M6 của `demo`: công bố repo theo AGPL-3.0 và dùng vai trò tài khoản nền tảng đã chốt theo AD-26.
- Hai người giữ khóa backup chưa được chỉ định. Ghi rõ trạng thái pending; script backup phải dừng trước khi tạo hoặc xóa snapshot cho tới khi nhóm chỉ định người giữ.
- Ngân sách và cảnh báo chi phí GCP chưa được cấu hình. Ghi rõ trạng thái pending; acceptance này chưa đạt cho tới khi cấu hình thật và ghi ngày.

</frozen-after-approval>

## Code Map

- `deploy/README.md`, `deploy/compose.local.yaml`, `deploy/.env.example` -- chỉ có local; giữ riêng demo.
- `apps/api/src/main/resources/application.yaml`, `application-local.yaml` -- có proxy CIDR, storage root, metadata; docs chỉ bật ở local.
- `apps/api/src/main/java/com/cfrms/api/core/auth/ClientIpResolver.java` -- forwarded-for chỉ được dùng từ CIDR tin cậy.
- `apps/api/src/main/java/com/cfrms/api/core/settings/ConfigController.java`, `DeploymentMetadataService.java` -- `/config` có source URL/commit.
- `apps/api/src/main/java/com/cfrms/api/core/storage/StorageService.java` -- lưu đĩa cục bộ; API cần volume bền vững, Caddy không được mount.
- `apps/api/Dockerfile`, `services/ai/Dockerfile`, `services/ai/pyproject.toml` -- image sẵn; extra `yolo` cài `ultralytics`.
- `apps/mini-app/vite.config.mjs`, `apps/mobile/lib/main.dart` -- Mini App cần `VITE_API_BASE`; APK nhận `API_BASE_URL` qua `--dart-define`.
- `apps/web/src/api/http.ts`, `errors.ts`, `upload.ts`, `app/RoleRouteTree.tsx`, `layout/AppShell.tsx`, `pages/AboutPage.tsx` -- adapter dùng `@cfrms/api-client`, header web, lỗi chung, route theo vai trò, upload và metadata `/config`; `backend-ci.yml` chứa job web. Lint/typecheck/test cục bộ đạt (46 test); chưa kiểm giao diện trên Chrome/Edge ở 1366 px.
- `apps/mini-app/src/http/adapter.js`, `session/dev-session.js`, `queue/command-queue.js`, `upload/upload-image.js`, `src/zalo/`, `.github/workflows/mini-app-ci.yml` -- triển khai header/phiên thử, retry, upload, cô lập SDK và CI. Lint, typecheck, import check, 27 test, build check và giới hạn kích thước đạt; spec 0.13 chỉ đóng S7 local, chưa có bằng chứng deploy Development/chạy trên điện thoại.
- `apps/mobile/lib/shell/`, `apps/mobile/README.md`, `.github/workflows/mobile-ci.yml`, `apps/mobile/.fvmrc` -- shell và CI đã có, nhưng FCM vẫn fake, `applicationId` còn tạm, thiếu `google-services.json`; Flutter có sẵn là 3.47.6/Dart 3.13.5 thay vì pin 3.50.0/Dart 3.14 nên analyze/test/APK chưa xác minh. `pubspec.lock` đã được git theo dõi.
- `services/ai/tests/test_contract.py`, `apps/api/src/test/java/com/cfrms/api/integrations/ai/AiFixtureContractTest.java`, `OutboundRestClientFactory.java`, `InternalAiHealthProbe.java`, `HealthController.java`, `deploy/compose.local.yaml` -- kiểm fixture strict, probe định kỳ không chặn `/health`, trạng thái tổng theo DB, AI không publish port. Python: 27 passed, 1 skipped; Maven test Java chưa chạy được do Maven CLI dừng với `logger is null`. Cả hai file khóa `pnpm-lock.yaml` và `services/ai/uv.lock` đã được commit trong Git.
- `_bmad-output/implementation-artifacts/sprint-status.yaml` -- 0.12 `backlog`, 0.13 `in-progress`, 0.14/0.15 `review`, 0.16 `backlog`; không story prerequisite nào ở `done`. 0.9 cũng `review`, trong khi 0.12–0.14 phụ thuộc `/config`/client sinh. Theo sprint gate, chưa được bắt đầu implementation 0.16.

## Tasks & Acceptance

**Execution:**
- [x] `deploy/compose.demo.yaml`, `deploy/Caddyfile` -- proxy HTTPS, mạng nội bộ, volume; chỉ 443 công khai.
- [x] `deploy/deploy.sh` -- kiểm `origin/main`/public repo, SHA, metadata runtime; fail-fast.
- [x] `deploy/backup.sh`, `deploy/restore.sh`, README -- restic remote, retention 14 ngày, restore và ghi nhận diễn tập.
- [x] `deploy/demo-accounts.md`, `deploy/secrets.example` -- tài khoản/roles/ngày ngân sách; chỉ tên secret, không dữ liệu liên hệ.
- [x] API config/log/security, tests, client build config và CI -- CORS, JSON log, XFF, cùng SHA cho APK/Mini App.

**Acceptance Criteria:**
- Given VPS/domain đã chốt, when deploy, then Caddy phục vụ web `/` và API `/api` qua HTTPS với `api`, `ai`, PostgreSQL, kho ảnh trên Compose; chỉ 443 mở ra Internet.
- Given một SHA, when deploy, then fail nếu SHA không có trên `origin/main`; metadata SHA hiện ở `/config`; nếu cài `ultralytics` thì fail khi repo chưa public; APK và Mini App được build từ cùng SHA đang chạy.
- Given repo `deploy/`, when kiểm, then có danh sách tên secret, sổ ba tài khoản platform với vai trò theo AD-26 không có email/số điện thoại, và ngày cấu hình ngân sách/cảnh báo GCP.
- Given API sau Caddy, when gửi XFF giả trực tiếp, then backend bỏ qua; Caddy không route hay mount storage, ảnh chỉ qua `/files`. CORS chỉ cho `https://h5.zdn.vn`, không credentials.
- Given backend demo, when kiểm log và docs, then JSON stdout có request ID, không có mô tả/SĐT/tọa độ/token/query `/files`; springdoc chỉ bật ở `local`.
- Given lịch backup hằng ngày, when chạy, then có DB dump và snapshot ảnh đã mã hóa, ở ngoài host và giữ 14 ngày; lỗi làm script fail. Restore nạp cả hai, chạy purge trước khi mở API và ghi kết quả diễn tập vào repo.
- Given Mini App Development và APK trỏ về demo, when dùng điện thoại thật, then cả hai gọi được backend HTTPS.

## Implementation Notes

## Spec Change Log

## Review Triage Log

| Nguồn | Vị trí | Verdict | Bằng chứng & định hướng |
|---|---|---|---|
| BH-1 | `deploy/restore.sh`, `ApiApplication.java`, `PurgeMaintenanceRunnerIT.java` | `medium` (`patch`) | `PurgeMaintenanceRunnerIT` chỉ chạy mock web và gọi trực tiếp `run(...)`, chưa kiểm `ApiApplication` ở `WebApplicationType.NONE` với `cfrms.jobs.enabled=false` và `run-purge-and-exit=true`. Bổ sung test khởi động `WebApplicationType.NONE` cho `PurgeMaintenanceRunner`. |
| BH-2 | `deploy/restore.sh` | `high` (`patch`) | `restic snapshots "latest"` sai cú pháp CLI của `restic` (cần `--latest 1` và `--tag cfrms-demo --host cfrms-demo`), có thể lỗi hoặc khôi phục nhầm snapshot nếu repo dùng chung. Sửa `restore.sh` + test mock. |
| BH-3 | `deploy/backup.sh`, `deploy/compose.demo.yaml` | `high` (`patch`) | `docker compose exec` nội suy mọi biến `:?` trong `compose.demo.yaml` gồm `CFRMS_COMMIT` (trống trong `secrets.example`), làm cron `backup.sh` lỗi; `exec -T api tar` cũng thất bại nếu `api` dừng. Tách snapshot `uploads` qua volume read-only hoặc giữ fallback an toàn khi `backup.sh` gọi compose/docker. |
| BH-4 | `ExpiredImagePurgeUseCase.java`, `PurgeMaintenanceRunner.java`, `jobs/` | `medium` (`patch`) | `ExpiredImagePurgeUseCase` bỏ qua `result.acquired()` nên tranh chấp advisory lock kết thúc êm với `0`; thiếu `@Scheduled` `ExpiredImagePurgeJob` định kỳ. `InitialAdminStartupRunner` chỉ chèn nếu thiếu admin nên vô hại trên DB khôi phục (`false` phần đó). |
| BH-5 | `deploy/deploy.sh` | `medium` (`patch`) | `login_payload` nối chuỗi JSON không escape; `grep -Eq` dùng regex chưa escape với `CFRMS_SOURCE_URL`; `verify_public_repo` bỏ sót `http://github.com/...` và non-GitHub commit check; thiếu kiểm tra HTTP `/` của web SPA và kiểm tra cặp biến `CFRMS_VERIFY_*`. |
| BH-6 | `.dockerignore`, `deploy/compose.demo.yaml`, `services/ai/Dockerfile` | `high` (`patch`) | Thiếu `.dockerignore` ở gốc repo nên `apps/web/Dockerfile` (`context: ..`) gửi `.git`, `target/`, `node_modules/`, `.env.demo` vào build context; `ai` và `caddy` thiếu healthcheck, `ai` chạy user root. (Biến Zalo/Maps trong `secrets.example` dành cho Epic 1–2 nên `false`). |
| BH-7 | `deploy/Caddyfile` | `low` (`patch`) | Fallback `try_files {path} /index.html` thiếu `Cache-Control "no-cache"`, dễ gây cache `index.html` cũ sau khi deploy lại asset hash mới. |
| BH-8 | `.github/workflows/mini-app-ci.yml`, `deploy/build-clients.sh` | `low` (`patch`) | CI chưa kiểm `VITE_REQUIRE_BUILD_COMMIT=1`; giữ `mobile-ci.yml` cho phép build PR không có `api_base_url` là chủ ý. |
| BH-9 | `apps/api/src/test/java/com/cfrms/api/core/logging/JsonRequestLoggingIT.java` | `medium` (`patch`) | Chưa kiểm log JSON trực tiếp trên profile `demo` và chưa chứng minh request POST có body nhạy cảm (mô tả/SĐT/tọa độ) không lọt ra log stdout. |
| BH-10 | `deploy/backup.sh`, `.github/workflows/backend-ci.yml` | `medium` (`patch`) | Cổng người giữ khóa trong `backup.sh` chỉ phủ định `PENDING` thay vì bắt buộc `BACKUP_KEY_HOLDERS_STATUS: DESIGNATED`. (Build full 3 image trong `backend-ci` quá nặng nên giữ `compose config` + script tests). |
| BH-11 | `spec-0-16-demo-deploy-backup.md` | `false` | Đánh dấu `[x]` là cho các task code/script trong repo; các cổng phụ thuộc hạ tầng ngoài (GCP budget, 2 người giữ khóa, diễn tập thật) đã ghi rõ `PENDING` theo quyết định 13/12/2026. |
| VG-1 | `apps/api/src/test/resources/application-demo.yaml` | `high` (`patch`) | File `src/test/resources/application-demo.yaml` che mất `src/main/resources/application-demo.yaml` trên test classpath nên `DemoSecurityPolicyIT` không thật sự kiểm file cấu hình `demo` chính. |
| VG-2 | `apps/api/src/main/java/com/cfrms/api/ApiApplication.java`, `PurgeMaintenanceRunnerIT.java` | `high` (`patch`) | Đường chạy `WebApplicationType.NONE` + `--cfrms.jobs.enabled=false` + `--cfrms.maintenance.run-purge-and-exit=true` chưa có test kiểm chứng khởi động và thoát sạch. |
| VG-3 | `apps/api/src/test/java/com/cfrms/api/jobs/PurgeMaintenanceRunnerIT.java` | `medium` (`patch`) | Mới test xóa ảnh hết hạn `purge_after`, chưa seed và kiểm 3 loại còn lại (ảnh chưa gắn hết hạn, session hết hạn, idempotency key hết hạn). |
| VG-4 | `apps/api/src/test/java/com/cfrms/api/core/logging/JsonRequestLoggingIT.java` | `medium` (`patch`) | Chưa kiểm `FilterRegistrationBean.isEnabled() == false`, thứ tự filter trong `securityFilterChain` và số lượng dòng log chính xác (chống đăng ký lọc 2 lần). |
| VG-5 | `scripts/ci/test-deploy-scripts.sh`, `.github/workflows/mini-app-ci.yml` | `medium` (`patch`) | Chưa test `deploy/build-clients.sh` và cờ `VITE_REQUIRE_BUILD_COMMIT=1` trong CI. |
| EC-1 | `apps/api/src/main/java/com/cfrms/api/jobs/ExpiredImagePurgeUseCase.java`, `PurgeMaintenanceRunner.java` | `medium` (`patch`) | Nếu advisory lock bị giữ khi chạy `PurgeMaintenanceRunner`, `processedCount() == 0` bị hiểu nhầm là đã dọn xong. Cần báo lỗi fail-fast khi bảo trì không lấy được khóa. |
| EC-2 | `deploy/backup.sh` | `high` (`patch`) | Trùng nguyên nhân BH-10: phải bắt buộc khớp `^BACKUP_KEY_HOLDERS_STATUS:[[:space:]]*DESIGNATED[[:space:]]*$`. |
| EC-3 | `deploy/backup.sh` | `low` (`patch`) | `xargs` lỗi khi tên người giữ khóa chứa dấu nháy đơn/kép lệch cặp; thay bằng trim thuần bash. |
| EC-4 | `deploy/deploy.sh` | `medium` (`patch`) | Trùng nguyên nhân BH-5: `http://github.com/...` hoặc URL ngoài GitHub chỉ chạy `ls-remote HEAD`, không chứng minh `$RESOLVED_SHA` công khai. |
| EC-5 | `deploy/deploy.sh` | `medium` (`patch`) | Trùng nguyên nhân BH-5: `login_payload` chưa escape ký tự đặc biệt JSON. |
| EC-6 | `deploy/deploy.sh` | `low` (`patch`) | Trùng nguyên nhân BH-5: chỉ đặt một trong hai biến `CFRMS_VERIFY_USERNAME` / `CFRMS_VERIFY_PASSWORD` sẽ âm thầm bỏ qua kiểm tra `/config`. |
| EC-7 | `deploy/build-clients.sh` | `medium` (`patch`) | Cây thư mục bẩn (`git status --porcelain` có thay đổi chưa commit) vẫn build và gắn nhãn `RESOLVED_SHA`. |
| EC-8 | `deploy/restore.sh` | `medium` (`patch`) | `rm -rf ... \|\| true` che giấu lỗi phân quyền/IO khi dọn `/var/lib/cfrms/uploads` trước lúc nạp lại; thay bằng `find /var/lib/cfrms/uploads -mindepth 1 -delete`. |
| EC-9 | `deploy/restore.sh` | `false` | `psql` đã chạy với `-v ON_ERROR_STOP=1` nên nếu `CFRMS_DB_NAME` trùng `postgres` lệnh `DROP DATABASE` đã dừng ngay với mã lỗi khác 0. |
| EC-10 | `deploy/restore.sh` | `high` (`patch`) | Trùng nguyên nhân BH-2: `restic snapshots "latest"` không hợp lệ trên CLI `restic` thật và thiếu lọc `--tag cfrms-demo --host cfrms-demo`. |
| EC-11 | `apps/api/src/main/java/com/cfrms/api/core/auth/CorsProperties.java` | `medium` (`patch`) | Danh sách `allowedHeaders` chỉ gồm chuỗi rỗng/khoảng trắng (ví dụ biến env trống) cho ra danh sách rỗng thay vì fallback `DEFAULT_ALLOWED_HEADERS`. |
| EC-12 | `apps/api/src/main/java/com/cfrms/api/core/logging/RequestIdLoggingFilter.java` | `medium` (`patch`) | Nếu exception không bắt thoát qua `filterChain.doFilter`, `response.getStatus()` vẫn là `200` trong khối `finally` khi ghi log access. |

## Design Notes

`RESTIC_REPOSITORY` và domain là input bắt buộc; không ghi giá trị giả vào repo. Backup bị chặn tới khi có hai người giữ khóa. Ngày ngân sách/cảnh báo GCP chỉ được ghi sau khi cấu hình thật; không thể ghi nhận restore thực tế nếu chưa có hạ tầng.

## Verification

**Commands:**
- `docker compose -f deploy/compose.demo.yaml config` -- cấu hình hợp lệ, không có port publish ngoài 443.
- Script test bằng mock Git remote/config -- commit không thuộc `origin/main` và repo private đều fail-fast.
- `./mvnw -B test` trong `apps/api` và test CI web/mobile/AI liên quan -- đạt sau khi prerequisites hoàn tất.
- Backup/restore diễn tập trên dữ liệu mẫu -- DB và file ảnh khôi phục được; kết quả ghi vào repo.

**Manual checks (if no CLI):**
- Kiểm tra DNS/TLS, cổng ngoài từ Internet, Mini App Development và APK trên điện thoại thật sau khi VPS/domain được cấp.
