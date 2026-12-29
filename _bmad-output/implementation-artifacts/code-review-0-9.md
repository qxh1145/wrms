---
story_key: 0-9-cấu-hình-dữ-liệu-mặc-định-lịch-làm-việc-và-file-ranh-giới
pr: '#12 (feat/0-9-settings-calendar-boundary)'
merge_commit: f7fcd564bd0fcf9c060910dee10316b29569178a
reviewed_at: 2026-12-13
review_mode: full
spec_sources:
  - _bmad-output/planning-artifacts/epics.md#L873-L924
  - _bmad-output/implementation-artifacts/epic-0-context.md
  - _bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md
status: in-progress
---

# Code Review Report — Story 0.9

- **Decision-needed đã chốt:** 4 (D1, D2, D3 → `patch`; D4 → `defer`)
- **Patch action items:** 25
- **Deferred:** 3 (đã ghi vào `_bmad-output/implementation-artifacts/deferred-work.md`)
- **Rejected:** 6

## Review Findings

### Patch (25)

#### HIGH (6)

- [ ] [Review][Patch] **[D1]** Đổi `retention_years = 5` sang khóa lưu trữ theo tháng/ngày đúng AD-15/AD-16 (`non_rejected_retention_months = 24`, `hidden_retention_days = 90`), thêm Flyway migration dọn khóa `retention_years` cũ và cập nhật OpenAPI + client sinh tự động [`SettingKey.java:25`, `config/seed/settings-default.json:72-76`, `ConfigProjectionResponse.java:30`, `ConfigController.java:93-95`]
- [ ] [Review][Patch] **[D2]** Khắc phục vi phạm AD-1 quy tắc 3–4 trên `/config` DTOs: bỏ `@JsonInclude(JsonInclude.Include.NON_NULL)` khỏi `ConfigProjectionResponse` để giá trị vắng luôn ghi là `null`, đổi `role` sang enum `Role`, `BoundaryProperties.areaCode` sang enum `AreaCode`, `BoundaryGeometry.type` sang enum schema riêng và kiểu `coordinates` chuẩn, cập nhật `contracts/openapi.json`, sinh lại TS/Dart client và bổ sung kiểm tra `ConfigProjectionResponse` vào `OpenApiFieldNameIT` [`ConfigProjectionResponse.java:15-31`, `BoundaryProperties.java:10-12`, `BoundaryGeometry.java:11-16`, `ConfigEndpointAndSourceUrlIT.java`]
- [ ] [Review][Patch] **[P1]** Chạy kiểm tra phiên bản app mobile (`MobileAppVersionFilter`) trước `SessionAuthenticationFilter` (khi nhận diện mobile qua `X-Client: mobile`) để app cũ có token hết hạn / bị khóa / `must_change_password = true` luôn nhận `426 APP_VERSION_TOO_OLD` (AC 5) và không ghi `last_active_at` trước khi bị chặn [`SecurityConfiguration.java:92-93`, `SessionAuthenticationFilter.java:189-248`, `MobileAppVersionFilter.java`]
- [ ] [Review][Patch] **[P2]** Sửa `MobileAppVersionFilter.isMobileRequest`: bỏ fallback `return rawVersionHeader != null;` (tránh chặn nhầm request non-mobile chưa đăng nhập có `X-App-Version`) và xử lý nhất quán `X-Client` không phân biệt hoa/thường hoặc không hợp lệ để không bỏ lọt `X-Client: MOBILE` trên các route bỏ qua session filter [`MobileAppVersionFilter.java:92-104`]
- [ ] [Review][Patch] **[P3]** Sửa `polys_overlap` trong `scripts/ci/check-boundary.sh` để phát hiện hai polygon trùng hệt nhau hoặc trùng biên hoàn toàn (kiểm tra điểm trong thực sự / trùng đỉnh-cạnh và tự cắt vòng), đáp ứng AC 7 [`scripts/ci/check-boundary.sh:108-133`]
- [ ] [Review][Patch] **[P4]** Không cho phép `"commit": "unknown"` ngoài profile `local`: bổ sung kiểm tra `commit` trong `DeploymentMetadataService.validateRequiredOutsideLocal()`, thêm `ARG/ENV CFRMS_COMMIT` cho `apps/api/Dockerfile`, và nâng cấp `ConfigEndpointAndSourceUrlIT:77` kiểm tra `$.commit` khớp `GitProperties` (không chấp nhận `"unknown"`/`"local-dev"`) cùng unit test `DeploymentMetadataServiceTest` [`DeploymentMetadataService.java:33-67`, `apps/api/Dockerfile:15-17`, `ConfigEndpointAndSourceUrlIT.java:77`]

#### MEDIUM (15)

- [ ] [Review][Patch] **[D3]** Xóa 2 ngày không chuẩn `2027-07-27` và `2027-11-24` khỏi mảng `holidays` năm 2027 trong cả `config/seed/settings-default.json` và `apps/api/src/main/resources/config/seed/settings-default.json` [`config/seed/settings-default.json:85`]
- [ ] [Review][Patch] **[P5]** Đảo hướng vòng ngoài của 3 polygon trong `config/boundary.geojson` và `apps/api/src/main/resources/config/boundary.geojson` từ CW sang CCW theo RFC 7946 §3.1.6, kèm kiểm tra chiều vòng trong `scripts/ci/check-boundary.sh` [`config/boundary.geojson`, `scripts/ci/check-boundary.sh`]
- [ ] [Review][Patch] **[P6]** Từ chối geometry rỗng (`geom.isEmpty() || geom.getArea() <= 0.0`) trong `BoundaryService.parseAndValidate()` [`BoundaryService.java:109-112, 143-172`]
- [ ] [Review][Patch] **[P7]** Đồng bộ xử lý khoảng trắng giữa `parsePositiveInt` và `SettingsService.getInt` / `ConfigController` (từ chối khoảng trắng đầu/cuối khi validate và parse nhất quán) để tránh `NumberFormatException` HTTP 500 [`SettingsService.java:114, 159`, `ConfigController.java:72-94`]
- [ ] [Review][Patch] **[P8]** Trong `SettingsService.synchronizeAndVerifyAtStartup()`, kiểm tra đầy đủ toàn bộ `SettingKey.values()` có mặt trong `effectiveValues` sau seeding và từ chối khóa trùng trong `settings-default.json` [`SettingsService.java:54-94`]
- [ ] [Review][Patch] **[P9]** Thay `settingRepository.saveAll(missingEntities)` bằng `INSERT INTO setting (...) VALUES (...) ON CONFLICT (key) DO NOTHING` (hoặc tương đương đếm chính xác số dòng thực sự chèn) để tránh race condition `23505` khi nhiều replica khởi động đồng thời [`SettingsService.java:87`, `SettingEntity.java:20-23`]
- [ ] [Review][Patch] **[P10]** Xác thực `valueType` và định dạng giá trị khi đọc trong `SettingsService` (`snapshot()`, `getString()`, `getInt()`) theo AD-16 quy tắc 5 [`SettingsService.java:96-115`]
- [ ] [Review][Patch] **[P11]** Trong `DeploymentMetadataService`, xác thực `sourceUrl` là URI `http`/`https` có host hợp lệ và không để profile ghép `prod,local` qua mặt kiểm tra ngoài `local` [`DeploymentMetadataService.java:33-46, 69-72`]
- [ ] [Review][Patch] **[P12]** Override `toString()` trên `DeploymentConfigProperties` để che `signingSecret` (`[REDACTED]`) [`DeploymentConfigProperties.java:10-19`]
- [ ] [Review][Patch] **[P13]** Chuyển `SettingsStartupRunner` sang `SmartInitializingSingleton` (hoặc cơ chế chạy trước khi WebServer mở cổng) để đảm bảo validate và seed hoàn tất trước khi nhận request HTTP [`SettingsStartupRunner.java:17-44`]
- [ ] [Review][Patch] **[P14]** Bổ sung test trong `MobileAppVersionGateIT` chứng minh `RESIDENT` (`X-Client: mini_app` + `X-App-Version: 0.1.0`/`0.0.0-dev`) và `WARD_OFFICER` (Web cookie có và không có `X-Client: web` + `X-App-Version`) không bị chặn 426 khi `min_mobile_app_version = 1.5.0` [`MobileAppVersionGateIT.java:63-172`]
- [ ] [Review][Patch] **[P15]** Bổ sung test phép chiếu vai trò `WARD_LEADER` (và kiểm tra `sourceUrl`/`commit` trên các vai trò) trong `ConfigEndpointAndSourceUrlIT` [`ConfigEndpointAndSourceUrlIT.java:72-141`]
- [ ] [Review][Patch] **[P16]** Bổ sung test trong `BoundaryServiceUnitTest` với GeoJSON có thứ tự feature đảo ngược (`HOA_XUAN`, `HOA_PHUOC`, `HOA_CHAU`) để đảm bảo xóa `loaded.sort(...)` sẽ làm test thất bại [`BoundaryServiceUnitTest.java:31-39`]
- [ ] [Review][Patch] **[P17]** Bổ sung test khởi động lỗi trong `SettingsStartupAndSeedIT` (hoặc unit test + IT) cho sai `value_type`, trùng ngày giữa `holidays` và `compensatory_workdays`, sai `night_window_start`/`night_window_end`, và ngày ISO không hợp lệ trong mảng JSON [`SettingsStartupAndSeedIT.java:110-176`]
- [ ] [Review][Patch] **[P18]** Bổ sung assertion trong `SettingsStartupAndSeedIT` sau lần khởi động lại không thiếu khóa nào để xác minh số dòng `CONFIG_SEEDED` trong `history_event` không tăng [`SettingsStartupAndSeedIT.java:98-100`]

#### LOW (4)

- [ ] [Review][Patch] **[P19]** Ràng buộc `SettingsService.parseTime()` theo định dạng chặt `HH:mm` (`DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT)`) thay vì `LocalTime.parse(value.trim())` [`SettingsService.java:176`]
- [ ] [Review][Patch] **[P20]** Kiểm tra `feature.properties().name()` khác rỗng trong `BoundaryService.parseAndValidate()` (và `check-boundary.sh`), và kiểm tra miền WGS84 `lat ∈ [-90, 90]`, `lng ∈ [-180, 180]` trong `BoundaryService.findArea()` [`BoundaryService.java:70-74, 96-108`]
- [ ] [Review][Patch] **[P21]** Trong `scripts/ci/check-boundary.sh`, chỉ kiểm `cmp -s "$SEED_FILE"` / `"$CATALOG_SEED_FILE"` khi dùng đường dẫn mặc định (dòng 24–32), và sửa `point_strictly_in_poly` để trả `False` cho điểm nằm trên biên của lỗ (hole) (dòng 108–114) [`scripts/ci/check-boundary.sh:24-32, 108-114`]
- [ ] [Review][Patch] **[P22]** Trong `SettingsStartupAndSeedIT.restartInsertsOnlyMissingDefaultsAndPreservesAdminModifiedValues()`, khôi phục `MAX_PHOTOS_PER_REPORT` (gọi `synchronizeAndVerifyAtStartup`) trong khối `finally` để tránh làm bẩn DB dùng chung nếu assertion fail [`SettingsStartupAndSeedIT.java:102-107`]

### Deferred (3)

- [x] [Review][Defer] **[F1]** `SettingsStartupRunner` dùng `TransactionTemplate` trong `core/settings` ngoài 2 bộ lọc ở AD-25 quy tắc 1 [`SettingsStartupRunner.java:24-43`] — deferred: pattern thống nhất với `core/storage/StorageService` và `jobs/ScanningJobExecutor` (ArchUnit pass); để đợt refactor riêng nếu cần.
- [x] [Review][Defer] **[F2]** `SemverVersion` chỉ khớp `MAJOR.MINOR.PATCH` (chưa hỗ trợ `+build`/`-prerelease`, cho phép số 0 đầu) [`SemverVersion.java:12`] — deferred: Flutter `PackageInfo.version` tự bỏ `+build` (`apps/mobile/lib/shell/app_version.dart:22`), không ảnh hưởng bản hiện tại.
- [x] [Review][Defer] **[D4]** `MobileAppVersionFilter` truy vấn PostgreSQL (`findById`) trên mọi request mobile chưa có cache [`MobileAppVersionFilter.java:74`] — deferred sang Story 1.13: quy mô 1 phường lưu lượng nhỏ, khi có đường ghi setting ở Story 1.13 sẽ thiết kế cache + invalidation đồng bộ.

### Rejected (6)

- **R1 [FALSE]** (`blind-hunter`): *"Thiếu cập nhật `contracts/openapi.json` và client sinh tự động"* — Do diff đã lọc file generated theo lựa chọn Step 1; PR #12 và `develop` đã cập nhật đầy đủ `contracts/openapi.json` và 2 client sinh tự động.
- **R2 [FALSE]** (`blind-hunter`): *"Thiếu Google Maps API key trong `/config` và khóa upload/reminder/session"* — Khóa upload/job/rate-limit đã thêm ở Story 0.10/0.11/1.3; Google Maps API key (AD-21) không nằm trong AC Story 0.9.
- **R3 [FALSE]** (`blind-hunter`): *"Thiếu `PreparedGeometry` trong `BoundaryService` và helper night-window trong `WorkingDayCalendar`"* — Chỉ có 3 polygon nên không có vấn đề hiệu năng; helper night-window không thuộc AC Story 0.9.
- **R4 [FALSE]** (`blind-hunter`): *"`application-default.yaml` che khuất kiểm tra khởi động thiếu `source-url`/`signing-secret`"* — `ConfigEndpointAndSourceUrlIT:144-198` chủ động xóa trắng 2 thuộc tính trên profile `prod` và xác nhận fail startup.
- **R5 [FALSE]** (`blind-hunter+edge-case-hunter`): *"Unchecked cast trong `BoundaryService.toLinearRing()` và `poly[0]` `IndexError` trong `check-boundary.sh`"* — Cả hai đều fail loudly (abort startup / exit non-zero trong CI) trên dữ liệu hỏng.
- **R6 [LOW — Rejected]** (`blind-hunter`): *"`BoundaryService.boundaryGeoJson()` trả `ArrayList` mutable"* — Không có caller nào mutate cấu trúc này; viết deep-copy cho `List<?>` đa tầng tăng phức tạp không cần thiết.
